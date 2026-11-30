package com.clothesdesign.app.ui.vm

import androidx.compose.runtime.mutableStateOf
import com.clothesdesign.app.data.model.WorkRecord
import com.clothesdesign.app.di.AppContainer
import com.clothesdesign.app.util.DateUtils
import com.clothesdesign.app.util.Money
import com.clothesdesign.app.util.PhotoPaths

/** 计时报工：工作内容（工序名）、时薪、工时手输，无需先建档案 */
class TimeWorkViewModel : BaseViewModel() {
    private val processRepo = AppContainer.processRepo
    private val recordRepo = AppContainer.recordRepo

    val workName = mutableStateOf("")
    val priceYuan = mutableStateOf("")   // 时薪（元/小时）
    val hours = mutableStateOf("")
    val photos = mutableStateOf<List<String>>(emptyList())
    val subsidy = mutableStateOf("")
    val deduct = mutableStateOf("")
    val remark = mutableStateOf("")
    // 记录日期，默认今天；可改为以前的日期补录
    val recordDate = mutableStateOf(DateUtils.dayOf(DateUtils.nowStr()))

    fun addPhoto(path: String) { photos.value = photos.value + path }
    fun removePhoto(path: String) { photos.value = photos.value - path }

    fun save(onDone: () -> Unit) {
        val name = workName.value.trim()
        val price = Money.yuanToFen(priceYuan.value)
        val h = hours.value.toDoubleOrNull() ?: 0.0
        if (name.isEmpty()) { uiMsg.value = "请填写工作内容"; return }
        if (price <= 0L) { uiMsg.value = "请填写时薪"; return }
        if (h <= 0.0) { uiMsg.value = "请填写工时"; return }
        val total = Money.calcHourMoney(price, h)
        val timePart = DateUtils.nowStr().substring(11)
        val day = recordDate.value
        launch {
            val pid = processRepo.findOrCreateByName(name, price)
            recordRepo.create(
                WorkRecord(
                    recordType = 2,
                    styleId = null,
                    processId = pid,
                    pieceNum = 0.0,
                    workHour = h,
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
