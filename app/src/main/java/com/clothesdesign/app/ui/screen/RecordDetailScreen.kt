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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.clothesdesign.app.ui.components.AppScaffold
import com.clothesdesign.app.ui.components.PhotoRow
import com.clothesdesign.app.ui.components.rememberConfirm
import com.clothesdesign.app.ui.vm.RecordDetailViewModel
import com.clothesdesign.app.util.Money

@Composable
fun RecordDetailScreen(nav: NavController, id: Long, vm: RecordDetailViewModel = viewModel()) {
    val record by vm.record
    val styleName by vm.styleName
    val processName by vm.processName
    val (_, confirm, _) = rememberConfirm()

    androidx.compose.runtime.LaunchedEffect(id) { vm.load(id) }

    val r = record
    val typeText = when (r?.recordType) { 1 -> "计件"; 2 -> "计时"; 3 -> "补贴/扣款"; else -> "其他" }
    val editPrice = Money.yuanToFen(vm.priceYuan.value)
    val recalc = if (r != null) when (r.recordType) {
        1 -> Money.calcPieceMoney(editPrice, vm.pieceNum.value.toDoubleOrNull() ?: r.pieceNum)
        2 -> Money.calcHourMoney(editPrice, vm.hours.value.toDoubleOrNull() ?: r.workHour)
        else -> 0L
    } else 0L

    AppScaffold(
        title = "$typeText 详情",
        onBack = { nav.popBackStack() },
        actions = {
            if (r?.isDeleted == 1) {
                IconButton(onClick = { confirm("恢复记录", "确定还原这条记录？", { vm.restore { nav.popBackStack() } }) }) {
                    Icon(Icons.Filled.Restore, "恢复")
                }
                IconButton(onClick = { confirm("永久删除", "不可恢复，图片也会被删除。", { vm.hardDelete { nav.popBackStack() } }) }) {
                    Icon(Icons.Filled.Delete, "永久删除")
                }
            } else {
                IconButton(onClick = { confirm("删除记录", "移到回收站，可恢复。", { vm.softDelete { nav.popBackStack() } }) }) {
                    Icon(Icons.Filled.Delete, "删除")
                }
            }
        }
    ) { pad ->
        if (r == null) {
            Text("加载中…", modifier = Modifier.padding(16.dp))
            return@AppScaffold
        }
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
            Text("款式：$styleName", fontSize = 14.sp)
            Text("工序：$processName", fontSize = 14.sp)
            Text("类型：$typeText", fontSize = 14.sp)
            Text("时间：${r.recordTime}", fontSize = 12.sp, color = Color.Gray)
            Spacer(Modifier.height(12.dp))
            if (r.recordType == 1) {
                Text("件数")
                OutlinedTextField(vm.pieceNum.value, { vm.pieceNum.value = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Text("单价（元/件）")
                OutlinedTextField(vm.priceYuan.value, { vm.priceYuan.value = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
            if (r.recordType == 2) {
                Text("工时（小时）")
                OutlinedTextField(vm.hours.value, { vm.hours.value = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Text("时薪（元/小时）")
                OutlinedTextField(vm.priceYuan.value, { vm.priceYuan.value = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(8.dp))
            Text("补贴（元） / 扣款（元）", fontSize = 13.sp)
            Row {
                OutlinedTextField(vm.subsidy.value, { vm.subsidy.value = it }, singleLine = true, modifier = Modifier.weight(1f))
                Spacer(Modifier.padding(6.dp))
                OutlinedTextField(vm.deduct.value, { vm.deduct.value = it }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Text("照片", fontSize = 13.sp)
            PhotoRow(vm.photos.value, vm::addPhoto, vm::removePhoto)
            Spacer(Modifier.height(12.dp))
            Text("备注")
            OutlinedTextField(vm.remark.value, { vm.remark.value = it }, modifier = Modifier.fillMaxWidth().height(80.dp))
            Spacer(Modifier.height(12.dp))
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("本次工资 ¥${Money.moneyText(recalc)}", fontSize = 18.sp, color = Color(0xFF2E7D32))
                    Text("实发 ¥${Money.moneyText(recalc + Money.yuanToFen(vm.subsidy.value) - Money.yuanToFen(vm.deduct.value))}", fontSize = 15.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = { vm.save { nav.popBackStack() } }, modifier = Modifier.fillMaxWidth()) { Text("保存修改") }
            Spacer(Modifier.height(20.dp))
        }
    }
}
