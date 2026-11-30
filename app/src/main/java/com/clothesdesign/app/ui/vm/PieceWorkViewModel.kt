package com.clothesdesign.app.ui.vm

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.viewModelScope
import com.clothesdesign.app.data.model.BoundProcess
import com.clothesdesign.app.data.model.Style
import com.clothesdesign.app.data.model.WorkRecord
import com.clothesdesign.app.di.AppContainer
import com.clothesdesign.app.util.DateUtils
import com.clothesdesign.app.util.Money
import com.clothesdesign.app.util.PhotoPaths
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PieceWorkViewModel : BaseViewModel() {
    private val styleRepo = AppContainer.styleRepo
    private val recordRepo = AppContainer.recordRepo

    val styles: StateFlow<List<Style>> = styleRepo.observeList()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedStyleId = mutableStateOf<Long?>(null)
    val processes = mutableStateOf<List<BoundProcess>>(emptyList())
    val selectedProcessId = mutableStateOf<Long?>(null)
    val piecePrice = mutableStateOf(0L)     // 分/件（快照）
    val pieceNum = mutableStateOf("")
    val photos = mutableStateOf<List<String>>(emptyList())
    val subsidy = mutableStateOf("")
    val deduct = mutableStateOf("")
    val remark = mutableStateOf("")

    fun selectStyle(id: Long?) {
        selectedStyleId.value = id
        selectedProcessId.value = null
        piecePrice.value = 0L
        processes.value = emptyList()
        if (id == null) return
        viewModelScope.launch {
            processes.value = styleRepo.getBoundProcesses(id)
        }
    }

    fun selectProcess(id: Long?) {
        selectedProcessId.value = id
        piecePrice.value = processes.value.firstOrNull { it.processId == id }?.piecePrice ?: 0L
    }

    fun addPhoto(path: String) { photos.value = photos.value + path }
    fun removePhoto(path: String) { photos.value = photos.value - path }

    fun save(onDone: () -> Unit) {
        val styleId = selectedStyleId.value
        val pid = selectedProcessId.value
        if (styleId == null) { uiMsg.value = "请选择款式"; return }
        if (pid == null) { uiMsg.value = "请选择工序"; return }
        val num = pieceNum.value.toDoubleOrNull() ?: 0.0
        if (num <= 0) { uiMsg.value = "请输入件数"; return }
        val total = Money.calcPieceMoney(piecePrice.value, num)
        launch {
            recordRepo.create(
                WorkRecord(
                    recordType = 1,
                    styleId = styleId,
                    processId = pid,
                    pieceNum = num,
                    workHour = 0.0,
                    unitPrice = piecePrice.value,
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
