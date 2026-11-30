package com.clothesdesign.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.flow.StateFlow

/** 订阅 ViewModel 的 uiMsg，弹出 Toast 后清空 */
@Composable
fun ObserveToast(msgFlow: StateFlow<String?>, onClear: () -> Unit) {
    val ctx = LocalContext.current
    LaunchedEffect(Unit) {
        msgFlow.collect { m ->
            if (m != null) {
                android.widget.Toast.makeText(ctx, m, android.widget.Toast.LENGTH_SHORT).show()
                onClear()
            }
        }
    }
}
