package com.clothesdesign.app.ui.vm

import androidx.lifecycle.viewModelScope
import com.clothesdesign.app.data.model.RecordRow
import com.clothesdesign.app.di.AppContainer
import com.clothesdesign.app.util.DateRange
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class RecordListViewModel : BaseViewModel() {
    private val recordRepo = AppContainer.recordRepo
    private val styleRepo = AppContainer.styleRepo
    private val processRepo = AppContainer.processRepo

    val range = MutableStateFlow(DateRange.today())
    private val styleNames = MutableStateFlow<Map<Long, String>>(emptyMap())
    private val processNames = MutableStateFlow<Map<Long, String>>(emptyMap())

    private val records = range.flatMapLatest { recordRepo.observeRange(it.start, it.end) }

    val rows: StateFlow<List<RecordRow>> = combine(records, styleNames, processNames) { rs, sn, pn ->
        rs.map { RecordRow(it, sn[it.styleId] ?: "（款式已删除）", pn[it.processId] ?: "（工序已删除）") }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init { loadNames() }

    fun loadNames() = launch {
        styleNames.value = styleRepo.nameMap()
        processNames.value = processRepo.nameMap()
    }

    fun setRange(r: DateRange) { range.value = r }

    fun softDelete(id: Long) = launch { recordRepo.softDelete(id); uiMsg.value = "已移到回收站" }
}
