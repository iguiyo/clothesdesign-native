package com.clothesdesign.app.ui.vm

import androidx.lifecycle.viewModelScope
import com.clothesdesign.app.data.model.WorkSummary
import com.clothesdesign.app.di.AppContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class WorkbenchViewModel : BaseViewModel() {
    private val repo = AppContainer.recordRepo

    val today: StateFlow<WorkSummary> = repo.observeTodaySummary()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WorkSummary())

    val month: StateFlow<WorkSummary> = repo.observeMonthSummary()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WorkSummary())
}
