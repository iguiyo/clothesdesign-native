package com.clothesdesign.app.ui.vm

import androidx.lifecycle.viewModelScope
import com.clothesdesign.app.App
import com.clothesdesign.app.data.model.RecordRow
import com.clothesdesign.app.data.model.WorkSummary
import com.clothesdesign.app.di.AppContainer
import com.clothesdesign.app.util.DateRange
import com.clothesdesign.app.util.DateUtils
import com.clothesdesign.app.util.Xlsx
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel : BaseViewModel() {
    private val recordRepo = AppContainer.recordRepo

    val range = MutableStateFlow(DateRange.thisMonth())

    // 名字由数据库 JOIN 提供，数据一变就自动刷新
    val rows: StateFlow<List<RecordRow>> = range
        .flatMapLatest { recordRepo.observeRowsRange(it.start, it.end) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val summary: StateFlow<WorkSummary> = rows
        .map { list -> WorkSummary.from(list.map { it.record }) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WorkSummary())

    fun setRange(r: DateRange) { range.value = r }

    /** 导出当前区间明细为 Excel（.xlsx），返回导出文件 */
    fun exportExcel(onResult: (File?) -> Unit) = launch {
        try {
            val ctx = App.instance
            val dir = File(ctx.filesDir, "exports").apply { mkdirs() }
            val file = File(dir, "工资明细_${range.value.start}_${range.value.end}.xlsx")
            val header = listOf(
                "日期", "类型", "款式", "工序", "数量", "工时",
                "单价(元)", "工资(元)", "补贴(元)", "扣款(元)", "实发(元)", "备注"
            )
            val data = rows.value.map { row ->
                val r = row.record
                val type = when (r.recordType) { 1 -> "计件"; 2 -> "计时"; 3 -> "补贴/扣款"; else -> "其他" }
                listOf(
                    DateUtils.dayOf(r.recordTime),
                    type,
                    row.styleName ?: "",
                    row.processName ?: "",
                    if (r.recordType == 1) r.pieceNum else "",
                    if (r.recordType == 2) r.workHour else "",
                    r.unitPrice / 100.0,
                    r.totalMoney / 100.0,
                    r.subsidy / 100.0,
                    r.deduct / 100.0,
                    (r.totalMoney + r.subsidy - r.deduct) / 100.0,
                    r.remark ?: ""
                )
            }
            Xlsx.write(file, "工资明细", header, data)
            onResult(file)
        } catch (e: Exception) {
            uiMsg.value = "导出失败：${e.message}"
            onResult(null)
        }
    }
}
