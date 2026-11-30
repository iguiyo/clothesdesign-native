package com.clothesdesign.app.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.clothesdesign.app.data.model.RecordRow
import com.clothesdesign.app.data.model.WorkSummary
import com.clothesdesign.app.ui.components.AppScaffold
import com.clothesdesign.app.ui.components.DateField
import com.clothesdesign.app.ui.components.EmptyHint
import com.clothesdesign.app.ui.components.ObserveToast
import com.clothesdesign.app.ui.components.rememberConfirm
import com.clothesdesign.app.ui.nav.Routes
import com.clothesdesign.app.ui.vm.RecordListViewModel
import com.clothesdesign.app.util.DateRange
import com.clothesdesign.app.util.DateUtils
import com.clothesdesign.app.util.Money

@Composable
fun RecordListScreen(nav: NavController, vm: RecordListViewModel = viewModel()) {
    val rows by vm.rows.collectAsState()
    val range by vm.range.collectAsState()
    val (_, confirm, _) = rememberConfirm()
    ObserveToast(vm.uiMsg, vm::clearMsg)

    // 按类型分开看：0=全部 1=计件 2=计时
    var tab by remember { mutableStateOf(0) }
    val tabRows = remember(rows, tab) {
        when (tab) {
            1 -> rows.filter { it.record.recordType == 1 }
            2 -> rows.filter { it.record.recordType == 2 }
            else -> rows
        }
    }
    // 仅在数据变化时重新分组，避免每次重组都计算（低配机减少主线程开销）
    val summary = remember(tabRows) { WorkSummary.from(tabRows.map { it.record }) }
    val grouped = remember(tabRows) {
        tabRows.groupBy { DateUtils.dayOf(it.record.recordTime) }.toSortedMap(compareByDescending { it })
    }

    AppScaffold(title = "报工记录") { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("全部") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("计件") })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("计时") })
            }
            Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = range == DateRange.today(), onClick = { vm.setRange(DateRange.today()) }, label = { Text("今日") })
                FilterChip(selected = range == DateRange.thisWeek(), onClick = { vm.setRange(DateRange.thisWeek()) }, label = { Text("本周") })
                FilterChip(selected = range == DateRange.thisMonth(), onClick = { vm.setRange(DateRange.thisMonth()) }, label = { Text("本月") })
            }
            Row(Modifier.padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DateField(range.start, "起") { vm.setRange(range.copy(start = it.toString())) }
                DateField(range.end, "止") { vm.setRange(range.copy(end = it.toString())) }
            }
            Card(Modifier.fillMaxWidth().padding(12.dp)) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceAround) {
                    SumCell("实发", "¥${Money.moneyText(summary.net)}", Color(0xFF2E7D32))
                    SumCell("工资", "¥${Money.moneyText(summary.workMoney)}")
                    SumCell("补贴", "¥${Money.moneyText(summary.subsidy)}")
                    SumCell("扣款", "¥${Money.moneyText(summary.deduct)}", Color(0xFFC62828))
                }
            }
            if (tabRows.isEmpty()) EmptyHint("区间内没有报工记录")
            else LazyColumn(Modifier.padding(horizontal = 12.dp)) {
                grouped.forEach { (day, dayRows) ->
                    item { Text(day, fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)) }
                    items(dayRows, key = { it.record.id }) { row ->
                        RecordItem(row, onClick = { nav.navigate(Routes.recordDetail(row.record.id)) },
                            onDelete = { confirm("删除记录", "移到回收站，可在回收站恢复。", { vm.softDelete(row.record.id) }) })
                    }
                }
                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
private fun SumCell(label: String, value: String, color: Color = Color.Unspecified) {
    Column {
        Text(label, fontSize = 11.sp, color = Color.Gray)
        Text(value, fontSize = 15.sp, color = if (color == Color.Unspecified) Color.Unspecified else color)
    }
}

@Composable
private fun RecordItem(row: RecordRow, onClick: () -> Unit, onDelete: () -> Unit) {
    val r = row.record
    val typeText = when (r.recordType) { 1 -> "计件"; 2 -> "计时"; 3 -> "补贴/扣款"; else -> "其他" }
    val mainInfo = when (r.recordType) {
        1 -> "${row.styleName} · ${row.processName}  ${if (r.pieceNum == r.pieceNum.toLong().toDouble()) r.pieceNum.toLong() else r.pieceNum}件"
        2 -> "${row.processName}  ${if (r.workHour == r.workHour.toLong().toDouble()) r.workHour.toLong() else r.workHour}小时"
        else -> row.processName
    }
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onClick() }) {
        Row(Modifier.padding(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text("$typeText  $mainInfo", fontSize = 14.sp)
                Text(DateUtils.dayOf(r.recordTime) + " " + r.recordTime.substring(11).take(5), fontSize = 11.sp, color = Color.Gray)
            }
            Text("¥${Money.moneyText(r.totalMoney + r.subsidy - r.deduct)}", fontSize = 15.sp, color = Color(0xFF2E7D32), modifier = Modifier.padding(end = 4.dp))
            IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, "删除") }
        }
    }
}
