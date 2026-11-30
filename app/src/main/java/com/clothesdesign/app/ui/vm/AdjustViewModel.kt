package com.clothesdesign.app.ui.vm

import androidx.compose.runtime.mutableStateOf
import com.clothesdesign.app.data.model.WorkRecord
import com.clothesdesign.app.di.AppContainer
import com.clothesdesign.app.util.DateUtils
import com.clothesdesign.app.util.Money

/** 补贴/扣款录入（recordType=3），不关联款式工序 */
class AdjustViewModel : BaseViewModel() {
    private val recordRepo = AppContainer.recordRepo

    // 0=补贴 1=扣款
    val kind = mutableStateOf(0)
    val amountYuan = mutableStateOf("")
    val remark = mutableStateOf("")
    val recordTime = mutableStateOf(DateUtils.nowStr())

    fun setKind(k: Int) { kind.value = k }

    fun save(onDone: () -> Unit) {
        val amount = Money.yuanToFen(amountYuan.value)
        if (amount <= 0L) { uiMsg.value = "请输入金额"; return }
        val subsidy = if (kind.value == 0) amount else 0L
        val deduct = if (kind.value == 1) amount else 0L
        launch {
            recordRepo.create(
                WorkRecord(
                    recordType = 3,
                    styleId = null,
                    processId = null,
                    unitPrice = 0L,
                    totalMoney = 0L,
                    subsidy = subsidy,
                    deduct = deduct,
                    recordTime = recordTime.value,
                    remark = remark.value.trim().ifEmpty { if (kind.value == 0) "补贴" else "扣款" }
                )
            )
            onDone()
        }
    }
}
