package com.clothesdesign.app.ui.vm

import androidx.lifecycle.viewModelScope
import com.clothesdesign.app.App
import com.clothesdesign.app.data.model.RecordRow
import com.clothesdesign.app.data.model.WorkSummary
import com.clothesdesign.app.di.AppContainer
import com.clothesdesign.app.util.DateRange
import com.clothesdesign.app.util.DateUtils
import com.clothesdesign.app.util.Money
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel : BaseViewModel() {
    private val recordRepo = AppContainer.recordRepo
    private val styleRepo = AppContainer.styleRepo
    private val processRepo = AppContainer.processRepo

    val range = MutableStateFlow(DateRange.thisMonth())
    private val styleNames = MutableStateFlow<Map<Long, String>>(emptyMap())
    private val processNames = MutableStateFlow<Map<Long, String>>(emptyMap())

    private val records = range.flatMapLatest { recordRepo.observeRange(it.start, it.end) }

    val rows: StateFlow<List<RecordRow>> = combine(records, styleNames, processNames) { rs, sn, pn ->
        rs.map { RecordRow(it, sn[it.styleId] ?: "（款式已删除）", pn[it.processId] ?: "（工序已删除）") }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val summary: StateFlow<WorkSummary> = records
        .map { WorkSummary.from(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WorkSummary())

    init { loadNames() }
    fun loadNames() = launch {
        styleNames.value = styleRepo.nameMap()
        processNames.value = processRepo.nameMap()
    }

    fun setRange(r: DateRange) { range.value = r }

    /** 导出当前区间明细为 CSV（含 BOM，Excel 可直接打开），返回导出文件 */
    fun exportCsv(onResult: (File?) -> Unit) = launch {
        try {
            val ctx = App.instance
            val dir = File(ctx.filesDir, "exports").apply { mkdirs() }
            val file = File(dir, "工资明细_${range.value.start}_${range.value.end}.csv")
            val lines = mutableListOf<String>()
            lines.add("日期,类型,款式,工序,数量,工时,单价(元),工资(元),补贴(元),扣款(元),实发(元),备注")
            rows.value.forEach { row ->
                val r = row.record
                val type = when (r.recordType) { 1 -> "计件"; 2 -> "计时"; 3 -> "补贴/扣款"; else -> "其他" }
                val unit = Money.moneyText(r.unitPrice)
                val money = Money.moneyText(r.totalMoney)
                val sub = Money.moneyText(r.subsidy)
                val ded = Money.moneyText(r.deduct)
                val net = Money.moneyText(r.totalMoney + r.subsidy - r.deduct)
                val qty = if (r.recordType == 1) r.pieceNum.toString() else ""
                val hr = if (r.recordType == 2) r.workHour.toString() else ""
                lines.add("${DateUtils.dayOf(r.recordTime)},$type,${row.styleName},${row.processName},$qty,$hr,$unit,$money,$sub,$ded,$net,${r.remark ?: ""}")
            }
            file.writeText("\ufeff" + lines.joinToString("\n"), Charsets.UTF_8)
            onResult(file)
        } catch (e: Exception) {
            uiMsg.value = "导出失败：${e.message}"
            onResult(null)
        }
    }
}
