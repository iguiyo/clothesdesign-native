package com.clothesdesign.app.ui.vm

import com.clothesdesign.app.App
import java.io.File

class SettingsViewModel : BaseViewModel() {

    /** 清除导出的临时文件（工资明细 CSV 等），不影响数据库与图片数据 */
    fun clearExports(onDone: (Int) -> Unit) = launch {
        val dir = File(App.instance.filesDir, "exports")
        var n = 0
        dir.listFiles()?.forEach { if (it.delete()) n++ }
        onDone(n)
    }

    fun exportsSizeMb(): Double {
        val dir = File(App.instance.filesDir, "exports")
        val bytes = dir.listFiles()?.sumOf { it.length() } ?: 0L
        return bytes / 1024.0 / 1024.0
    }
}
