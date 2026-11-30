package com.clothesdesign.app.data.model

/** 款式详情页展示：绑定工序 + 工序基础信息（计件价来自关联表，计时价来自工序表） */
data class BoundProcess(
    val linkId: Long,
    val processId: Long,
    val piecePrice: Long,
    val sortNo: Int,
    val processName: String,
    val timePrice: Long
)

/** 报工汇总：产量、计件/计时工资、补贴、扣款、实发（金额单位：分） */
data class WorkSummary(
    val num: Double = 0.0,
    val workMoney: Long = 0L,
    val subsidy: Long = 0L,
    val deduct: Long = 0L,
    val net: Long = 0L
) {
    companion object {
        fun from(rows: List<WorkRecord>): WorkSummary {
            var num = 0.0
            var workMoney = 0L
            var subsidy = 0L
            var deduct = 0L
            rows.forEach { r ->
                when (r.recordType) {
                    1 -> { num += r.pieceNum; workMoney += r.totalMoney }
                    2 -> { workMoney += r.totalMoney }
                }
                subsidy += r.subsidy
                deduct += r.deduct
            }
            return WorkSummary(num, workMoney, subsidy, deduct, workMoney + subsidy - deduct)
        }
    }
}
