package com.clothesdesign.app.ui.vm

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.viewModelScope
import com.clothesdesign.app.data.model.Process
import com.clothesdesign.app.data.model.WorkRecord
import com.clothesdesign.app.di.AppContainer
import com.clothesdesign.app.util.DateUtils
import com.clothesdesign.app.util.Money
import com.clothesdesign.app.util.PhotoPaths
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class TimeWorkViewModel : BaseViewModel() {
    private val processRepo = AppContainer.processRepo
    private val recordRepo = AppContainer.recordRepo

    val processes: StateFlow<List<Process>> = processRepo.observeList()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedProcessId = mutableStateOf<Long?>(null)
    val timePrice = mutableStateOf(0L)   // 分/小时（快照）
    val hours = mutableStateOf("")
    val photos = mutableStateOf<List<String>>(emptyList())
    val subsidy = mutableStateOf("")
    val deduct = mutableStateOf("")
    val remark = mutableStateOf("")

    fun selectProcess(id: Long?) {
        selectedProcessId.value = id
        timePrice.value = processes.value.firstOrNull { it.id == id }?.timePrice ?: 0L
    }

    fun addPhoto(path: String) { photos.value = photos.value + path }
    fun removePhoto(path: String) { photos.value = photos.value - path }

    fun save(onDone: () -> Unit) {
        val pid = selectedProcessId.value
        if (pid == null) { uiMsg.value = "请选择工序"; return }
        val h = hours.value.toDoubleOrNull() ?: 0.0
        if (h <= 0) { uiMsg.value = "请输入工时"; return }
        val total = Money.calcHourMoney(timePrice.value, h)
        launch {
            recordRepo.create(
                WorkRecord(
                    recordType = 2,
                    styleId = null,
                    processId = pid,
                    pieceNum = 0.0,
                    workHour = h,
                    unitPrice = timePrice.value,
                    photoPaths = PhotoPaths.serialize(photos.value),
                    totalMoney = total,
                    subsidy = Money.yuanToFen(subsidy.value),
                    deduct = Money.yuanToFen(deduct.value),
                    recordTime = DateUtils.nowStr(),
                    remark = remark.value.trim().ifEmpty { null }
                )
            )
            onDone()
        }
    }
}
