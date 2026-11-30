package com.clothesdesign.app.ui.vm

import androidx.lifecycle.viewModelScope
import com.clothesdesign.app.data.model.Process
import com.clothesdesign.app.data.model.Style
import com.clothesdesign.app.data.model.WorkRecord
import com.clothesdesign.app.di.AppContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class RecycleViewModel : BaseViewModel() {
    private val recordRepo = AppContainer.recordRepo
    private val styleRepo = AppContainer.styleRepo
    private val processRepo = AppContainer.processRepo

    val deletedRecords: StateFlow<List<WorkRecord>> = recordRepo.observeDeleted()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val deletedStyles: StateFlow<List<Style>> = styleRepo.observeDeleted()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val deletedProcesses: StateFlow<List<Process>> = processRepo.observeDeleted()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun restoreRecord(id: Long) = launch { recordRepo.restore(id) }
    fun hardDeleteRecord(id: Long) = launch { recordRepo.hardDelete(id); uiMsg.value = "已永久删除" }

    fun restoreStyle(id: Long) = launch { styleRepo.restore(id) }
    fun hardDeleteStyle(id: Long) = launch { styleRepo.hardDelete(id); uiMsg.value = "已永久删除" }

    fun restoreProcess(id: Long) = launch { processRepo.restore(id) }
    fun hardDeleteProcess(id: Long) = launch { processRepo.hardDelete(id); uiMsg.value = "已永久删除" }
}
