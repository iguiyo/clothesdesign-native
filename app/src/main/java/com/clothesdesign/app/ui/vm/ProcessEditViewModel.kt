package com.clothesdesign.app.ui.vm

import androidx.compose.runtime.mutableStateOf
import com.clothesdesign.app.data.model.Process
import com.clothesdesign.app.di.AppContainer
import com.clothesdesign.app.util.Money

class ProcessEditViewModel : BaseViewModel() {
    private val repo = AppContainer.processRepo

    var editingId: Long? = null
        private set
    val processName = mutableStateOf("")
    val timePriceYuan = mutableStateOf("0")

    fun load(id: Long?) {
        editingId = id
        if (id == null) return
        launch {
            val p = repo.getById(id) ?: return@launch
            processName.value = p.processName
            timePriceYuan.value = Money.yuanInputText(p.timePrice)
        }
    }

    fun save(onDone: () -> Unit) {
        val name = processName.value.trim()
        if (name.isEmpty()) { uiMsg.value = "请填写工序名称"; return }
        val price = Money.yuanToFen(timePriceYuan.value)
        launch {
            val id = editingId
            if (id == null) {
                repo.create(name, price)
            } else {
                val old = repo.getById(id) ?: Process(id, name, price, "")
                repo.update(old.copy(processName = name, timePrice = price))
            }
            onDone()
        }
    }
}
