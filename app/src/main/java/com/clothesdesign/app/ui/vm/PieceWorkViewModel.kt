package com.clothesdesign.app.ui.vm

import androidx.compose.runtime.mutableStateOf
import com.clothesdesign.app.data.model.WorkRecord
import com.clothesdesign.app.di.AppContainer
import com.clothesdesign.app.util.DateUtils
import com.clothesdesign.app.util.Money
import com.clothesdesign.app.util.PhotoPaths

/** 计件报工：款式名、工序名、单价、件数全部手输，无需先建档案 */
class PieceWorkViewModel : BaseViewModel() {
    private val styleRepo = AppContainer.styleRepo
    private val processRepo = AppContainer.processRepo
    private val recordRepo = AppContainer.recordRepo

    val styleName = mutableStateOf("")
    val processName = mutableStateOf("")
    val priceYuan = mutableStateOf("")     // 单价（元/件）
    val pieceNum = mutableStateOf("")
    val photos = mutableStateOf<List<String>>(emptyList())
    val subsidy = mutableStateOf("")
    val deduct = mutableStateOf("")
    val remark = mutableStateOf("")
    // 记录日期，默认今天；可改为以前的日期补录
    val recordDate = mutableStateOf(DateUtils.dayOf(DateUtils.nowStr()))

    fun addPhoto(path: String) { photos.value = photos.value + path }
    fun removePhoto(path: String) { photos.value = photos.value - path }

    fun save(onDone: () -> Unit) {
        val style = styleName.value.trim()
        val process = processName.value.trim()
        val price = Money.yuanToFen(priceYuan.value)
        val num = pieceNum.value.toDoubleOrNull() ?: 0.0
        if (style.isEmpty()) { uiMsg.value = "请填写款式名称"; return }
        if (price <= 0L) { uiMsg.value = "请填写单价"; return }
        if (num <= 0.0) { uiMsg.value = "请填写件数"; return }
        val total = Money.calcPieceMoney(price, num)
        val timePart = DateUtils.nowStr().substring(11)
        val day = recordDate.value
        launch {
            val styleId = styleRepo.findOrCreateByName(style)
            val pid = processRepo.findOrCreateByName(process.ifEmpty { "计件" })
            recordRepo.create(
                WorkRecord(
                    recordType = 1,
                    styleId = styleId,
                    processId = pid,
                    pieceNum = num,
                    workHour = 0.0,
                    unitPrice = price,
                    photoPaths = PhotoPaths.serialize(photos.value),
                    totalMoney = total,
                    subsidy = Money.yuanToFen(subsidy.value),
                    deduct = Money.yuanToFen(deduct.value),
                    recordTime = "$day $timePart",
                    remark = remark.value.trim().ifEmpty { null }
                )
            )
            onDone()
        }
    }
}
