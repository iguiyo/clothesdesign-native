package com.clothesdesign.app.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID

/**
 * 拍照/选图后，统一把图片保存到应用私有目录 filesDir/images/，
 * 卸载时随应用清除（离线单机型，数据不外置）。
 */
object ImageCapture {
    private fun imagesDir(ctx: Context): File {
        return File(ctx.filesDir, "images").apply { mkdirs() }
    }

    /** 新建一个拍照输出文件，并返回其 FileProvider Uri 供相机写入 */
    fun newCaptureTarget(ctx: Context): Pair<File, Uri> {
        val file = File(imagesDir(ctx), "cap_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}.jpg")
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
        return file to uri
    }

    /** 把系统返回的相册 Uri 拷贝到私有目录，返回新文件绝对路径 */
    fun copyFromUri(ctx: Context, uri: Uri): String? {
        return try {
            val file = File(imagesDir(ctx), "pick_${System.currentTimeMillis()}.jpg")
            ctx.contentResolver.openInputStream(uri).use { input ->
                file.outputStream().use { output -> input?.copyTo(output) }
            }
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }
}
