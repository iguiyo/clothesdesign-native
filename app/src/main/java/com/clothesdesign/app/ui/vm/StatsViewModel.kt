package com.clothesdesign.app.ui.vm

import androidx.lifecycle.viewModelScope
import android.graphics.Bitmap
import com.clothesdesign.app.App
import com.clothesdesign.app.data.model.RecordRow
import com.clothesdesign.app.data.model.WorkSummary
import com.clothesdesign.app.di.AppContainer
import com.clothesdesign.app.util.DateRange
import com.clothesdesign.app.util.DateUtils
import com.clothesdesign.app.util.QrCode
import com.clothesdesign.app.util.QrDayStat
import com.clothesdesign.app.util.StatsQr
import com.clothesdesign.app.util.StatsQrPayload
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

    /** 生成区间统计二维码，返回 Bitmap（含汇总与每日实发） */
    fun exportQr(range: DateRange, onResult: (Bitmap?) -> Unit) = launch {
        try {
            val records = recordRepo.getRange(range.start, range.end)
            val s = WorkSummary.from(records)
            val days = records.groupBy { DateUtils.dayOf(it.recordTime) }.toSortedMap()
                .map { (day, list) ->
                    val ds = WorkSummary.from(list)
                    QrDayStat(day, ds.num, list.sumOf { it.workHour }, ds.net)
                }
            val label = when {
                range == DateRange.today() -> "今日"
                range == DateRange.yesterday() -> "昨日"
                range == DateRange.thisWeek() -> "本周"
                range == DateRange.thisMonth() -> "本月"
                else -> "自定义"
            }
            val payload = StatsQrPayload(
                rangeLabel = label,
                start = range.start,
                end = range.end,
                genAt = DateUtils.nowStr(),
                num = s.num,
                hours = records.sumOf { it.workHour },
                workMoney = s.workMoney,
                subsidy = s.subsidy,
                deduct = s.deduct,
                net = s.net,
                count = records.size,
                days = days
            )
            onResult(QrCode.bitmap(StatsQr.encode(payload)))
        } catch (e: Exception) {
            uiMsg.value = "生成二维码失败：${e.message}"
            onResult(null)
        }
    }
}
