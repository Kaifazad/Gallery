import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import java.io.File

abstract class RenameApkTask : DefaultTask() {

    @get:InputDirectory
    abstract val inputDir: DirectoryProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @get:Input
    abstract val newFileName: Property<String>

    @TaskAction
    fun taskAction() {
        val outDir = outputDir.get().asFile
        if (!outDir.exists()) {
            outDir.mkdirs()
        }
        outDir.listFiles()?.forEach { it.delete() }

        val apks = inputDir.get().asFile.listFiles()?.filter { it.extension == "apk" } ?: emptyList()
        val abis = listOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86", "universal")
        apks.forEach { apk ->
            val foundAbi = abis.firstOrNull { apk.nameWithoutExtension.contains(it) }
            val finalName = if (foundAbi != null) {
                "${newFileName.get()}-$foundAbi.apk"
            } else {
                "${newFileName.get()}.apk"
            }
            apk.copyTo(File(outDir, finalName), overwrite = true)
        }
    }
}
