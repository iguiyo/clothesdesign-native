package com.clothesdesign.app.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clothesdesign.app.data.model.Style
import com.clothesdesign.app.di.AppContainer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class StyleListViewModel : BaseViewModel() {
    private val repo = AppContainer.styleRepo
    val keyword = MutableStateFlow("")

    val styles: StateFlow<List<Style>> = keyword
        .flatMapLatest { repo.observeList(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setKeyword(kw: String) { keyword.value = kw }

    fun softDelete(id: Long) = launch { repo.softDelete(id); uiMsg.value = "已移到回收站" }
    fun restore(id: Long) = launch { repo.restore(id) }
    fun hardDelete(id: Long) = launch { repo.hardDelete(id); uiMsg.value = "已永久删除" }
}
