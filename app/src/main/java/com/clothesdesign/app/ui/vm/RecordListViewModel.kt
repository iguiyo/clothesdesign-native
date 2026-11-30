package com.clothesdesign.app.ui.vm

import androidx.lifecycle.viewModelScope
import com.clothesdesign.app.data.model.RecordRow
import com.clothesdesign.app.di.AppContainer
import com.clothesdesign.app.util.DateRange
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class RecordListViewModel : BaseViewModel() {
    private val recordRepo = AppContainer.recordRepo

    val range = MutableStateFlow(DateRange.today())

    // 名字由数据库 JOIN 提供，数据一变就自动刷新
    val rows: StateFlow<List<RecordRow>> = range
        .flatMapLatest { recordRepo.observeRowsRange(it.start, it.end) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setRange(r: DateRange) { range.value = r }

    fun softDelete(id: Long) = launch { recordRepo.softDelete(id); uiMsg.value = "已移到回收站" }
}
