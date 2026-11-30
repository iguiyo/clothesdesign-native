package com.clothesdesign.app.util

import java.io.File

/** 永久删除记录时，同步清理关联的图片文件 */
object ImageFiles {
    fun delete(paths: List<String>) {
        paths.forEach { p ->
            try {
                if (p.isNotBlank()) File(p).takeIf { it.exists() }?.delete()
            } catch (_: Exception) {
            }
        }
    }
}
