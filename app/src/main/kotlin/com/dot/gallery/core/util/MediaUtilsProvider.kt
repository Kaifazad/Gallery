package com.dot.gallery.core.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.dot.gallery.core.LocalEventHandler
import com.dot.gallery.core.LocalMediaDistributor
import com.dot.gallery.core.LocalMediaHandler
import com.dot.gallery.core.LocalMediaSelector
import com.dot.gallery.core.MediaDistributor
import com.dot.gallery.core.MediaHandler
import com.dot.gallery.core.MediaSelector
import com.dot.gallery.core.Settings
import com.dot.gallery.core.presentation.components.LocalMediaImageRenderer
import com.dot.gallery.core.presentation.components.MediaImageRenderer
import com.dot.gallery.feature_node.domain.model.Media
import com.dot.gallery.feature_node.domain.util.EventHandler
import com.dot.gallery.feature_node.domain.util.isEncrypted
import com.github.panpf.sketch.AsyncImage
import com.github.panpf.sketch.request.ComposableImageRequest
import com.github.panpf.sketch.request.disallowAnimatedImage
import com.github.panpf.sketch.resize.Precision
import com.github.panpf.sketch.resize.Scale

val LocalAllowGifAnimation = compositionLocalOf { true }
val LocalSharedElementsEnabled = compositionLocalOf { true }

/**
 * Default [MediaImageRenderer] using Sketch 4 with high-performance caching,
 * downsampling, animation control, and encrypted vault support.
 */
val SketchMediaImageRenderer = object : MediaImageRenderer {
    @Composable
    override fun RenderImage(
        modifier: Modifier,
        model: Any?,
        contentScale: ContentScale,
        contentDescription: String?,
        signature: Any?
    ) {
        val allowGifAnimation = LocalAllowGifAnimation.current
        val modelStr = model?.toString() ?: ""
        val mimeType = (signature as? Media)?.mimeType
        val isEncrypted = (signature as? Media)?.isEncrypted == true
        val idLessKey = (signature as? Media)?.idLessKey

        AsyncImage(
            request = ComposableImageRequest(modelStr) {
                resize(width = 512, height = 512, precision = Precision.LESS_PIXELS)
                scale(Scale.CENTER_CROP)
                crossfade(false)
                disallowAnimatedImage(!allowGifAnimation)
                if (mimeType != null) {
                    setExtra("realMimeType", mimeType)
                }
                if (isEncrypted && idLessKey != null) {
                    setExtra("mediaKeyPreviewEnc", idLessKey)
                }
            },
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

@Composable
fun SetupMediaProviders(
    eventHandler: EventHandler,
    mediaDistributor: MediaDistributor,
    mediaHandler: MediaHandler,
    mediaSelector: MediaSelector,
    mediaImageRenderer: MediaImageRenderer = SketchMediaImageRenderer,
    content: @Composable () -> Unit
) {
    val allowGifAnimation by Settings.Misc.rememberAllowGifAnimation()
    val sharedElementsEnabled by Settings.Misc.rememberSharedElements()

    CompositionLocalProvider(
        LocalEventHandler provides eventHandler,
        LocalMediaDistributor provides mediaDistributor,
        LocalMediaHandler provides mediaHandler,
        LocalMediaSelector provides mediaSelector,
        LocalMediaImageRenderer provides mediaImageRenderer,
        LocalAllowGifAnimation provides allowGifAnimation,
        LocalSharedElementsEnabled provides sharedElementsEnabled,
        content = content
    )
}
