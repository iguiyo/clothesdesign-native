package com.clothesdesign.app.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

/** 提供统一的协程启动入口，并把错误信息写入 uiMsg 供界面提示 */
open class BaseViewModel : ViewModel() {
    val uiMsg = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)

    protected fun launch(
        context: CoroutineContext = EmptyCoroutineContext,
        block: suspend CoroutineScope.() -> Unit
    ) {
        viewModelScope.launch(context) {
            try {
                block()
            } catch (e: Exception) {
                uiMsg.value = e.message ?: "操作失败"
            }
        }
    }

    fun clearMsg() { uiMsg.value = null }
}
