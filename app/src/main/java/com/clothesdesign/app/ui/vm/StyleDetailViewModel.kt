package com.clothesdesign.app.ui.vm

import androidx.lifecycle.viewModelScope
import com.clothesdesign.app.data.model.BoundProcess
import com.clothesdesign.app.data.model.Process
import com.clothesdesign.app.data.model.Style
import com.clothesdesign.app.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class StyleDetailViewModel : BaseViewModel() {
    private val styleRepo = AppContainer.styleRepo
    private val processRepo = AppContainer.processRepo

    val style = MutableStateFlow<Style?>(null)
    val bound = MutableStateFlow<List<BoundProcess>>(emptyList())
    val allProcesses = kotlinx.coroutines.flow.MutableStateFlow<List<Process>>(emptyList())

    fun load(styleId: Long) {
        viewModelScope.launch {
            style.value = styleRepo.getById(styleId)
            refreshBound(styleId)
            allProcesses.value = processRepo.getAll()
        }
    }

    private suspend fun refreshBound(styleId: Long) {
        bound.value = styleRepo.getBoundProcesses(styleId)
    }

    fun bindProcess(styleId: Long, processId: Long, piecePrice: Long) = launch {
        styleRepo.bindProcess(styleId, processId, piecePrice)
        refreshBound(styleId)
    }

    fun updatePiecePrice(styleId: Long, linkId: Long, price: Long) = launch {
        styleRepo.updatePiecePrice(linkId, price)
        refreshBound(styleId)
    }

    fun unbindProcess(styleId: Long, linkId: Long) = launch {
        styleRepo.unbindProcess(linkId)
        refreshBound(styleId)
    }

    fun softDelete(styleId: Long) = launch { styleRepo.softDelete(styleId); uiMsg.value = "已移到回收站" }
    fun hardDelete(styleId: Long) = launch { styleRepo.hardDelete(styleId); uiMsg.value = "已永久删除" }
}
