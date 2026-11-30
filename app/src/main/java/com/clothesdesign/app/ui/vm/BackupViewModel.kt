package com.clothesdesign.app.ui.vm

import android.net.Uri
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.clothesdesign.app.App
import com.clothesdesign.app.data.db.AppDatabase
import com.clothesdesign.app.data.model.StyleProcess
import com.clothesdesign.app.di.AppContainer
import com.clothesdesign.app.util.Json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class BackupViewModel : BaseViewModel() {
    private val db = AppDatabase.get()
    private val styleRepo = AppContainer.styleRepo

    private val _backupFiles = MutableStateFlow<List<File>>(emptyList())
    val backupFiles: StateFlow<List<File>> = _backupFiles.asStateFlow()

    init { refreshFiles() }

    fun refreshFiles() {
        val dir = File(App.instance.filesDir, "backup").apply { mkdirs() }
        _backupFiles.value = dir.listFiles { f -> f.isFile && f.name.endsWith(".json") }
            ?.sortedByDescending { it.lastModified() }?.toList() ?: emptyList()
    }

    /** 导出全量数据为 JSON 备份文件，返回备份文件 */
    fun export(onResult: (File?) -> Unit) = launch {
        try {
            val ctx = App.instance
            val dir = File(ctx.filesDir, "backup").apply { mkdirs() }
            val ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
            val file = File(dir, "clothes_backup_$ts.json")

            val styles = db.styleDao().getAll()
            val processes = db.processDao().getAll()
            // 全量 active 记录
            val recList = db.workRecordDao().observeByRange("0000-01-01", "9999-12-31").first()
            // 所有款式的工序绑定
            val links = mutableListOf<StyleProcess>()
            styles.forEach { s ->
                styleRepo.getBoundProcesses(s.id).forEach { b ->
                    links.add(StyleProcess(0, s.id, b.processId, b.piecePrice, b.sortNo, null))
                }
            }

            val obj = JSONObject().apply {
                put("exportTime", ts)
                put("styles", JSONArray().apply { styles.forEach { put(Json.run { it.toJson() }) } })
                put("processes", JSONArray().apply { processes.forEach { put(Json.run { it.toJson() }) } })
                put("styleProcesses", JSONArray().apply { links.forEach { put(Json.run { it.toJson() }) } })
                put("records", JSONArray().apply { recList.forEach { put(Json.run { it.toJson() }) } })
            }
            file.writeText(obj.toString(2), Charsets.UTF_8)
            refreshFiles()
            onResult(file)
        } catch (e: Exception) {
            uiMsg.value = "导出失败：${e.message}"
            onResult(null)
        }
    }

    /** 从备份文件恢复（覆盖当前全部数据） */
    fun importFrom(uri: Uri, onDone: (Boolean) -> Unit) = launch {
        try {
            val ctx = App.instance
            val text = ctx.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
            if (text.isNullOrBlank()) { uiMsg.value = "文件为空"; onDone(false); return@launch }
            val obj = JSONObject(text)

            db.withTransaction {
                db.workRecordDao().deleteAll()
                db.styleProcessDao().clearAll()
                db.styleDao().clearAll()
                db.processDao().clearAll()

                obj.optJSONArray("processes")?.let { arr ->
                    for (i in 0 until arr.length()) db.processDao().insert(Json.processFromJson(arr.getJSONObject(i)))
                }
                obj.optJSONArray("styles")?.let { arr ->
                    for (i in 0 until arr.length()) db.styleDao().insert(Json.styleFromJson(arr.getJSONObject(i)))
                }
                obj.optJSONArray("styleProcesses")?.let { arr ->
                    for (i in 0 until arr.length()) db.styleProcessDao().insert(Json.linkFromJson(arr.getJSONObject(i)))
                }
                obj.optJSONArray("records")?.let { arr ->
                    for (i in 0 until arr.length()) db.workRecordDao().insert(Json.recordFromJson(arr.getJSONObject(i)))
                }
            }
            uiMsg.value = "恢复成功"
            onDone(true)
        } catch (e: Exception) {
            uiMsg.value = "恢复失败：${e.message}"
            onDone(false)
        }
    }

    fun deleteBackup(file: File) { file.delete(); refreshFiles() }
}
