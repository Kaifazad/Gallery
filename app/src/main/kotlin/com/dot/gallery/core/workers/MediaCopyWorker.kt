package com.dot.gallery.core.workers

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.net.toUri
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf

import com.dot.gallery.core.util.ProgressThrottler
import com.dot.gallery.feature_node.domain.model.Media
import com.dot.gallery.feature_node.domain.util.getUri
import com.dot.gallery.feature_node.domain.util.resolveMediaStoreVolume
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

import java.io.IOException
import java.io.InputStream
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

fun <T : Media> WorkManager.copyMedia(vararg sets: Pair<T, String>) {
    if (sets.isEmpty()) return
    sets.toList().chunked(32).forEachIndexed { index, chunk ->
        val uris = chunk.map { it.first.getUri().toString() }.toTypedArray()
        val paths = chunk.map { it.second }.toTypedArray()
        val mimeTypes = chunk.map { it.first.mimeType }.toTypedArray()
        val labels = chunk.map { it.first.label }.toTypedArray()

        val request = OneTimeWorkRequestBuilder<MediaCopyWorker>()
            .addTag("MediaCopyWorker")
            .addTag("MediaCopyWorker_${index + 1}_${chunk.size}")
            .setInputData(
                workDataOf(
                    "uris" to uris,
                    "paths" to paths,
                    "mimeTypes" to mimeTypes,
                    "labels" to labels
                )
            )
            .build()

        enqueue(request)
    }
}


fun WorkManager.copyMedia(
    from: Media.UriMedia,
    path: String,
) = copyMedia(from to path)

@HiltWorker
class MediaCopyWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted private val params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    companion object {
        private const val MAX_CONCURRENT_COPIES = 4
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val uris = params.inputData.getStringArray("uris") ?: return@withContext Result.failure()
        val paths = params.inputData.getStringArray("paths") ?: return@withContext Result.failure()
        val mimeTypes = params.inputData.getStringArray("mimeTypes")
        val labels = params.inputData.getStringArray("labels")
        if (uris.size != paths.size) return@withContext Result.failure()

        val total = uris.size
        val completed = AtomicInteger(0)
        val throttler = ProgressThrottler()
        // Track byte-level progress
        val bytesTotal = AtomicLong(0)
        val bytesCopied = AtomicLong(0)

        // First, compute approximate total bytes (best-effort) to enable smoother progress.
        uris.forEach { uriStr ->
            val uri = uriStr.toUri()
            try {
                appContext.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                    val length = afd.length
                    if (length > 0) bytesTotal.addAndGet(length)
                }
            } catch (_: Throwable) { /* ignore, fallback to per-file progress */ }
        }

        val semaphore = Semaphore(MAX_CONCURRENT_COPIES)
        val copyJobs = uris.zip(paths).mapIndexed { idx, (uriStr, relPath) ->
            async {
                semaphore.withPermit {
                    if (!currentCoroutineContext().isActive || isStopped) return@withPermit false
                    val uri = uriStr.toUri()
                    val mime = mimeTypes?.getOrNull(idx)
                    val label = labels?.getOrNull(idx)
                    val result = copyOne(uri, relPath, mime, label) { delta ->
                        if (bytesTotal.get() > 0L) {
                            val newTotal = bytesCopied.addAndGet(delta.toLong())
                            val pctBytes = ((newTotal.toFloat() / bytesTotal.get().toFloat()) * 100f).toInt().coerceIn(0, 100)
                            throttler.emit(pctBytes) { value -> setProgress(workDataOf("progress" to value)) }
                        }
                    }
                    val done = completed.incrementAndGet()
                    if (bytesTotal.get() == 0L) {
                        val pct = ((done.toFloat() / total.toFloat()) * 100f).toInt().coerceIn(0, 100)
                        throttler.emit(pct) { value -> setProgress(workDataOf("progress" to value)) }
                    }
                    result
                }
            }
        }

        val results = copyJobs.map { it.await() }
        // Notify the Files URI so ContentObservers re-query and copied
        // items appear, including copies to external volumes (SD cards).
        appContext.contentResolver.notifyChange(
            MediaStore.Files.getContentUri("external"), null
        )
        when {
            results.all { it } -> {
                if (isActive) {
                    setProgress(workDataOf("progress" to 100))
                }
                Result.success()
            }

            results.any { !it } -> Result.failure()
            else -> Result.failure()
        }
    }

    private suspend fun copyOne(src: Uri, destPath: String, mimeTypeHint: String? = null, labelHint: String? = null, onBytesCopied: suspend (Int) -> Unit = {}): Boolean =
        withContext(Dispatchers.IO) {
            val cr: ContentResolver = appContext.contentResolver
            try {
                val (volumeName, rawRelPath) = resolveMediaStoreVolume(destPath)
                val relPath = if (rawRelPath.endsWith("/")) rawRelPath else "$rawRelPath/"
                val mediaType = mimeTypeHint?.takeIf { it.isNotBlank() } ?: cr.getType(src) ?: "image/jpeg"
                val displayName = labelHint?.takeIf { it.isNotBlank() } ?: src.lastPathSegment ?: "media.jpg"
                val isVideo = mediaType.startsWith("video")
                val insertUri = if (relPath.startsWith("Download", ignoreCase = true)) {
                    MediaStore.Downloads.getContentUri(volumeName)
                } else if (isVideo) {
                    MediaStore.Video.Media.getContentUri(volumeName)
                } else {
                    MediaStore.Images.Media.getContentUri(volumeName)
                }
                val targetUri = cr.insert(
                    insertUri,
                    ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                        put(MediaStore.MediaColumns.MIME_TYPE, mediaType)
                        put(MediaStore.MediaColumns.RELATIVE_PATH, relPath)
                        put(MediaStore.MediaColumns.IS_PENDING, 1)
                    }
                ) ?: return@withContext false

                val inputStream: InputStream? = cr.openInputStream(src)

                inputStream?.use { input ->
                    cr.openOutputStream(targetUri)?.use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            onBytesCopied(read)
                        }
                    }
                } ?: run {
                    cr.delete(targetUri, null, null)
                    return@withContext false
                }

                val updateValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.IS_PENDING, 0)
                    put(
                        MediaStore.MediaColumns.DATE_MODIFIED,
                        System.currentTimeMillis() / 1000
                    )
                }
                val updated = cr.update(targetUri, updateValues, null, null) > 0
                if (updated) {
                    val fullFilePath = destPath.trimEnd('/') + "/" + displayName
                    android.media.MediaScannerConnection.scanFile(
                        appContext,
                        arrayOf(fullFilePath),
                        arrayOf(mediaType),
                        null
                    )
                }
                return@withContext updated
            } catch (e: Exception) {
                android.util.Log.w("MediaCopyWorker", "copyOne failed: ${e.message}")
                return@withContext false
            }
        }


}

