package com.clothesdesign.app.ui.vm

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clothesdesign.app.data.model.WorkRecord
import com.clothesdesign.app.di.AppContainer
import com.clothesdesign.app.util.DateUtils
import com.clothesdesign.app.util.Money
import com.clothesdesign.app.util.PhotoPaths
import kotlinx.coroutines.launch

class RecordDetailViewModel : ViewModel() {
    private val recordRepo = AppContainer.recordRepo
    private val styleRepo = AppContainer.styleRepo
    private val processRepo = AppContainer.processRepo

    val record = mutableStateOf<WorkRecord?>(null)
    val styleName = mutableStateOf("")
    val processName = mutableStateOf("")

    // 可编辑字段
    val pieceNum = mutableStateOf("")
    val hours = mutableStateOf("")
    val priceYuan = mutableStateOf("")   // 单价（元/件 或 元/小时）
    val subsidy = mutableStateOf("")
    val deduct = mutableStateOf("")
    val remark = mutableStateOf("")
    val photos = mutableStateOf<List<String>>(emptyList())

    fun load(id: Long) {
        viewModelScope.launch {
            val r = recordRepo.getById(id) ?: return@launch
            record.value = r
            pieceNum.value = if (r.pieceNum == r.pieceNum.toLong().toDouble()) r.pieceNum.toLong().toString() else r.pieceNum.toString()
            hours.value = if (r.workHour == r.workHour.toLong().toDouble()) r.workHour.toLong().toString() else r.workHour.toString()
            priceYuan.value = Money.yuanInputText(r.unitPrice)
            subsidy.value = Money.yuanInputText(r.subsidy)
            deduct.value = Money.yuanInputText(r.deduct)
            remark.value = r.remark ?: ""
            photos.value = PhotoPaths.parse(r.photoPaths)
            styleName.value = r.styleId?.let { id ->
                styleRepo.getById(id)?.let { s -> if (s.styleNo.isNotBlank()) "${s.styleNo} ${s.styleName}" else s.styleName }
            } ?: "（无）"
            processName.value = r.processId?.let { id -> processRepo.getById(id)?.processName } ?: "（无）"
        }
    }

    fun addPhoto(path: String) { photos.value = photos.value + path }
    fun removePhoto(path: String) { photos.value = photos.value - path }

    fun save(onDone: () -> Unit) {
        val r = record.value ?: return
        viewModelScope.launch {
            val sub = Money.yuanToFen(subsidy.value)
            val ded = Money.yuanToFen(deduct.value)
            val num = pieceNum.value.toDoubleOrNull() ?: r.pieceNum
            val h = hours.value.toDoubleOrNull() ?: r.workHour
            val price = Money.yuanToFen(priceYuan.value)
            val total = when (r.recordType) {
                1 -> Money.calcPieceMoney(price, num)
                2 -> Money.calcHourMoney(price, h)
                else -> 0L
            }
            recordRepo.update(
                r.copy(
                    pieceNum = if (r.recordType == 1) num else r.pieceNum,
                    workHour = if (r.recordType == 2) h else r.workHour,
                    unitPrice = if (r.recordType == 1 || r.recordType == 2) price else r.unitPrice,
                    totalMoney = total,
                    subsidy = sub,
                    deduct = ded,
                    remark = remark.value.trim().ifEmpty { null },
                    photoPaths = PhotoPaths.serialize(photos.value)
                )
            )
            onDone()
        }
    }

    fun softDelete(onDone: () -> Unit) {
        viewModelScope.launch { record.value?.id?.let { recordRepo.softDelete(it) }; onDone() }
    }

    fun restore(onDone: () -> Unit) {
        viewModelScope.launch { record.value?.id?.let { recordRepo.restore(it) }; onDone() }
    }

    fun hardDelete(onDone: () -> Unit) {
        viewModelScope.launch { record.value?.id?.let { recordRepo.hardDelete(it) }; onDone() }
    }
}
