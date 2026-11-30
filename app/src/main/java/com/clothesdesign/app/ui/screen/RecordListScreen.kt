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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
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
import com.clothesdesign.app.ui.components.WageChart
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
    var chartDay by remember { mutableStateOf<String?>(null) }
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
            Row(Modifier.padding(horizontal = 12.dp, vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = range == DateRange.today(), onClick = { vm.setRange(DateRange.today()) }, label = { Text("今日") })
                FilterChip(selected = range == DateRange.thisWeek(), onClick = { vm.setRange(DateRange.thisWeek()) }, label = { Text("本周") })
                FilterChip(selected = range == DateRange.thisMonth(), onClick = { vm.setRange(DateRange.thisMonth()) }, label = { Text("本月") })
            }
            Row(Modifier.padding(horizontal = 12.dp, vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DateField(range.start, "起", Modifier.weight(1f)) { vm.setRange(range.copy(start = it.toString())) }
                DateField(range.end, "止", Modifier.weight(1f)) { vm.setRange(range.copy(end = it.toString())) }
            }
            Card(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceAround) {
                    SumCell("实发", "¥${Money.moneyText(summary.net)}", Color(0xFF2E7D32))
                    SumCell("工资", "¥${Money.moneyText(summary.workMoney)}")
                    SumCell("补贴", "¥${Money.moneyText(summary.subsidy)}")
                    SumCell("扣款", "¥${Money.moneyText(summary.deduct)}", Color(0xFFC62828))
                }
            }
            // 今天不画图，直接显示列表；本周/本月只要有记录就显示每日实发折线
            if (range != DateRange.today() && grouped.isNotEmpty()) {
                val chartPoints = remember(grouped) {
                    grouped.entries.sortedBy { it.key }
                        .map { e -> e.key to WorkSummary.from(e.value.map { it.record }).net }
                }
                WageChart(points = chartPoints, onClickDay = { chartDay = it })
            }
            if (tabRows.isEmpty()) EmptyHint("区间内没有报工记录")
            else LazyColumn(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                grouped.forEach { (day, dayRows) ->
                    item { Text(day, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)) }
                    items(dayRows, key = { it.record.id }) { row ->
                        RecordItem(row, onClick = { nav.navigate(Routes.recordDetail(row.record.id)) },
                            onDelete = { confirm("删除记录", "移到回收站，可在回收站恢复。", { vm.softDelete(row.record.id) }) })
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }

    // 点击折线图上的点，弹出当天详细
    chartDay?.let { day ->
        val dayRows = grouped[day].orEmpty()
        val ds = WorkSummary.from(dayRows.map { it.record })
        AlertDialog(
            onDismissRequest = { chartDay = null },
            title = { Text(day) },
            text = {
                Column {
                    Text("实发 ¥${Money.moneyText(ds.net)}", fontSize = 16.sp, color = Color(0xFF2E7D32))
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "工资 ¥${Money.moneyText(ds.workMoney)} · 补贴 ¥${Money.moneyText(ds.subsidy)} · 扣款 ¥${Money.moneyText(ds.deduct)}",
                        fontSize = 12.sp
                    )
                    Text("计件 ${fmtNum(ds.num)} 件 · 记录 ${dayRows.size} 条", fontSize = 12.sp, color = Color.Gray)
                }
            },
            confirmButton = { TextButton(onClick = { chartDay = null }) { Text("知道了") } }
        )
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
    val type = when (r.recordType) { 1 -> "计件"; 2 -> "计时"; 3 -> "调整"; else -> "其他" }
    val name = listOfNotNull(
        row.styleName?.takeIf { it.isNotBlank() },
        row.processName?.takeIf { it.isNotBlank() }
    ).joinToString("·")
    val qty = when (r.recordType) {
        1 -> "${fmtNum(r.pieceNum)}件×¥${Money.moneyText(r.unitPrice)}"
        2 -> "${fmtNum(r.workHour)}时×¥${Money.moneyText(r.unitPrice)}"
        else -> ""
    }
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(start = 4.dp, end = 0.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(r.recordTime.substring(11).take(5), fontSize = 12.sp, color = Color.Gray, modifier = Modifier.width(42.dp))
        Column(Modifier.weight(1f).padding(horizontal = 6.dp)) {
            Text(
                "$type $name".trim(),
                fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            if (qty.isNotEmpty()) Text(qty, fontSize = 11.sp, color = Color.Gray)
        }
        Text(
            "¥${Money.moneyText(r.totalMoney + r.subsidy - r.deduct)}",
            fontSize = 14.sp, color = Color(0xFF2E7D32)
        )
        IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
            Icon(Icons.Filled.Delete, "删除", Modifier.size(16.dp), tint = Color(0xFFB0B0B0))
        }
    }
    HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFEEEEEE))
}

private fun fmtNum(v: Double): String = if (v == v.toLong().toDouble()) v.toLong().toString() else "%.2f".format(v)
