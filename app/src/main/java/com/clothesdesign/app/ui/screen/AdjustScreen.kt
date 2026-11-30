package com.clothesdesign.app.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.clothesdesign.app.ui.components.AppScaffold
import com.clothesdesign.app.ui.components.DateField
import com.clothesdesign.app.ui.components.ObserveToast
import com.clothesdesign.app.ui.vm.AdjustViewModel
import com.clothesdesign.app.util.DateUtils
import com.clothesdesign.app.util.Money
import java.time.LocalTime

@Composable
fun AdjustScreen(nav: NavController, vm: AdjustViewModel = viewModel()) {
    ObserveToast(vm.uiMsg, vm::clearMsg)
    val amount = Money.yuanToFen(vm.amountYuan.value)
    val effectText = if (vm.kind.value == 0) "+¥${Money.moneyText(amount)}" else "-¥${Money.moneyText(amount)}"

    AppScaffold(title = "补贴 / 扣款录入", onBack = { nav.popBackStack() }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp)) {
            Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = vm.kind.value == 0, onClick = { vm.setKind(0) }, label = { Text("补贴") })
                FilterChip(selected = vm.kind.value == 1, onClick = { vm.setKind(1) }, label = { Text("扣款") })
            }
            Spacer(Modifier.height(12.dp))
            Text("金额（元）")
            OutlinedTextField(vm.amountYuan.value, { vm.amountYuan.value = it },
                placeholder = { Text("如 50") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Text("本次影响：$effectText", fontSize = 18.sp)
            Spacer(Modifier.height(12.dp))
            DateField(DateUtils.dayOf(vm.recordTime.value), "日期") { d ->
                vm.recordTime.value = "$d ${LocalTime.now().withSecond(0).withNano(0)}"
            }
            Spacer(Modifier.height(12.dp))
            Text("备注（选填）")
            OutlinedTextField(vm.remark.value, { vm.remark.value = it },
                modifier = Modifier.fillMaxWidth().height(80.dp))
            Spacer(Modifier.height(24.dp))
            Button(onClick = { vm.save { nav.popBackStack() } }, modifier = Modifier.fillMaxWidth()) { Text("保存") }
        }
    }
}
