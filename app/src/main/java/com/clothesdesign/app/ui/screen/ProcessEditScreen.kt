package com.clothesdesign.app.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.clothesdesign.app.ui.components.AppScaffold
import com.clothesdesign.app.ui.components.ObserveToast
import com.clothesdesign.app.ui.vm.ProcessEditViewModel

@Composable
fun ProcessEditScreen(nav: NavController, id: Long, vm: ProcessEditViewModel = viewModel()) {
    LaunchedEffect(id) { vm.load(if (id < 0) null else id) }
    ObserveToast(vm.uiMsg, vm::clearMsg)

    AppScaffold(title = if (id < 0) "新增工序" else "编辑工序", onBack = { nav.popBackStack() }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp)) {
            Text("工序名称")
            OutlinedTextField(vm.processName.value, { vm.processName.value = it },
                placeholder = { Text("如：裁剪 / 缝制") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            Text("计时单价（元/小时）")
            OutlinedTextField(vm.timePriceYuan.value, { vm.timePriceYuan.value = it },
                placeholder = { Text("0.00") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(24.dp))
            Button(onClick = { vm.save { nav.popBackStack() } }, modifier = Modifier.fillMaxWidth()) { Text("保存") }
        }
    }
}
