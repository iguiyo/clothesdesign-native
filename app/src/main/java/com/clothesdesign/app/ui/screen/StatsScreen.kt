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
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.clothesdesign.app.data.model.WorkSummary
import com.clothesdesign.app.ui.components.AppScaffold
import com.clothesdesign.app.ui.components.DateField
import com.clothesdesign.app.ui.components.EmptyHint
import com.clothesdesign.app.ui.components.ObserveToast
import com.clothesdesign.app.ui.nav.Routes
import com.clothesdesign.app.ui.vm.StatsViewModel
import com.clothesdesign.app.util.DateRange
import com.clothesdesign.app.util.DateUtils
import com.clothesdesign.app.util.Money
import com.clothesdesign.app.util.ShareUtil

@Composable
fun StatsScreen(nav: NavController, vm: StatsViewModel = viewModel()) {
    val ctx = LocalContext.current
    val rows by vm.rows.collectAsState()
    val range by vm.range.collectAsState()
    val summary by vm.summary.collectAsState()
    ObserveToast(vm.uiMsg, vm::clearMsg)

    val grouped = remember(rows) {
        rows.groupBy { DateUtils.dayOf(it.record.recordTime) }.toSortedMap(compareByDescending { it })
    }

    AppScaffold(
        title = "统计",
        actions = {
            IconButton(onClick = {
                vm.exportCsv { f -> f?.let { ShareUtil.shareFile(ctx, it, "text/csv", "导出工资明细") } }
            }) { Icon(Icons.Filled.IosShare, "导出CSV") }
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = range == DateRange.today(), onClick = { vm.setRange(DateRange.today()) }, label = { Text("今日") })
                FilterChip(selected = range == DateRange.thisWeek(), onClick = { vm.setRange(DateRange.thisWeek()) }, label = { Text("本周") })
                FilterChip(selected = range == DateRange.thisMonth(), onClick = { vm.setRange(DateRange.thisMonth()) }, label = { Text("本月") })
            }
            Row(Modifier.padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DateField(range.start, "起") { vm.setRange(range.copy(start = it.toString())) }
                DateField(range.end, "止") { vm.setRange(range.copy(end = it.toString())) }
            }
            SummaryCards(summary)
            if (rows.isEmpty()) EmptyHint("区间内没有数据")
            else LazyColumn(Modifier.padding(horizontal = 12.dp)) {
                grouped.forEach { (day, dayRows) ->
                    val dayNet = WorkSummary.from(dayRows.map { it.record }).net
                    item {
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(day, fontSize = 13.sp, color = Color.Gray)
                            Text("¥${Money.moneyText(dayNet)}", fontSize = 13.sp, color = Color(0xFF2E7D32))
                        }
                    }
                    items(dayRows, key = { it.record.id }) { row ->
                        val r = row.record
                        val type = when (r.recordType) { 1 -> "计件"; 2 -> "计时"; 3 -> "调整"; else -> "其他" }
                        Card(Modifier.fillMaxWidth().padding(vertical = 3.dp).clickable { nav.navigate(Routes.recordDetail(r.id)) }) {
                            Row(Modifier.padding(10.dp)) {
                                Column(Modifier.weight(1f)) {
                                    Text("$type ${row.styleName} ${row.processName}".trim(), fontSize = 13.sp)
                                    Text(r.recordTime.substring(11).take(5), fontSize = 11.sp, color = Color.Gray)
                                }
                                Text("¥${Money.moneyText(r.totalMoney + r.subsidy - r.deduct)}", fontSize = 14.sp, color = Color(0xFF2E7D32))
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
private fun SummaryCards(s: WorkSummary) {
    Card(Modifier.fillMaxWidth().padding(12.dp)) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceAround) {
            Cell("实发", "¥${Money.moneyText(s.net)}", Color(0xFF2E7D32))
            Cell("工资", "¥${Money.moneyText(s.workMoney)}")
            Cell("补贴", "¥${Money.moneyText(s.subsidy)}")
            Cell("扣款", "¥${Money.moneyText(s.deduct)}", Color(0xFFC62828))
        }
    }
}

@Composable
private fun Cell(label: String, value: String, color: Color = Color.Unspecified) {
    Column {
        Text(label, fontSize = 11.sp, color = Color.Gray)
        Text(value, fontSize = 15.sp, color = if (color == Color.Unspecified) Color.Unspecified else color)
    }
}
