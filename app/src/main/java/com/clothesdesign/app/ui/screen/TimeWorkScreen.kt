package com.clothesdesign.app.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.clothesdesign.app.data.model.Process
import com.clothesdesign.app.ui.components.AppScaffold
import com.clothesdesign.app.ui.components.ObserveToast
import com.clothesdesign.app.ui.components.PhotoRow
import com.clothesdesign.app.ui.components.SimplePicker
import com.clothesdesign.app.ui.vm.TimeWorkViewModel
import com.clothesdesign.app.util.Money

@Composable
fun TimeWorkScreen(nav: NavController, vm: TimeWorkViewModel = viewModel()) {
    val processes by vm.processes.collectAsState()
    ObserveToast(vm.uiMsg, vm::clearMsg)

    val selectedProcess = processes.firstOrNull { it.id == vm.selectedProcessId.value }
    val h = vm.hours.value.toDoubleOrNull() ?: 0.0
    val total = Money.calcHourMoney(vm.timePrice.value, h)

    AppScaffold(title = "计时报工", onBack = { nav.popBackStack() }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
            SimplePicker(
                label = "选择工序", options = processes, selected = selectedProcess,
                onSelect = { vm.selectProcess(it.id) },
                display = { "${it.processName}（¥${Money.moneyText(it.timePrice)}/小时）" }
            )
            Spacer(Modifier.height(12.dp))
            Text("工时（小时，可填 0.5 步进）")
            OutlinedTextField(vm.hours.value, { vm.hours.value = it },
                placeholder = { Text("如 1.5") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("本次工资", fontSize = 12.sp, color = Color.Gray)
                    Text("¥${Money.moneyText(total)}", fontSize = 22.sp, color = Color(0xFF2E7D32))
                    Text("单价 ¥${Money.moneyText(vm.timePrice.value)}/小时 × ${if (h == 0.0) 0 else h}", fontSize = 12.sp, color = Color.Gray)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("照片（选填）", fontSize = 13.sp)
            PhotoRow(vm.photos.value, vm::addPhoto, vm::removePhoto)
            Spacer(Modifier.height(12.dp))
            Text("补贴 / 扣款（选填，元）", fontSize = 13.sp)
            Row {
                OutlinedTextField(vm.subsidy.value, { vm.subsidy.value = it },
                    placeholder = { Text("补贴") }, singleLine = true, modifier = Modifier.weight(1f))
                Spacer(Modifier.padding(6.dp))
                OutlinedTextField(vm.deduct.value, { vm.deduct.value = it },
                    placeholder = { Text("扣款") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Text("备注（选填）")
            OutlinedTextField(vm.remark.value, { vm.remark.value = it },
                modifier = Modifier.fillMaxWidth().height(80.dp))
            Spacer(Modifier.height(20.dp))
            Button(onClick = { vm.save { nav.popBackStack() } }, modifier = Modifier.fillMaxWidth()) { Text("提交报工") }
            Spacer(Modifier.height(20.dp))
        }
    }
}
