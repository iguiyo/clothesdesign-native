package com.clothesdesign.app.ui.screen

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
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
import com.clothesdesign.app.util.QrCode
import com.clothesdesign.app.util.ShareUtil

@Composable
fun StatsScreen(nav: NavController, vm: StatsViewModel = viewModel()) {
    val ctx = LocalContext.current
    val rows by vm.rows.collectAsState()
    val range by vm.range.collectAsState()
    ObserveToast(vm.uiMsg, vm::clearMsg)

    // 导出统计二维码相关状态
    var showQrPick by remember { mutableStateOf(false) }
    var qrRange by remember { mutableStateOf(DateRange.today()) }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var qrGenerating by remember { mutableStateOf(false) }

    // 0=全部 1=计件 2=计时
    var tab by remember { mutableStateOf(0) }
    val tabRows = remember(rows, tab) {
        when (tab) {
            1 -> rows.filter { it.record.recordType == 1 }
            2 -> rows.filter { it.record.recordType == 2 }
            else -> rows
        }
    }
    val sum = remember(tabRows) { WorkSummary.from(tabRows.map { it.record }) }
    val totalHours = remember(tabRows) { tabRows.sumOf { it.record.workHour } }
    val grouped = remember(tabRows) {
        tabRows.groupBy { DateUtils.dayOf(it.record.recordTime) }.toSortedMap(compareByDescending { it })
    }

    AppScaffold(
        title = "统计",
        actions = {
            IconButton(onClick = { showQrPick = true }) { Icon(Icons.Filled.QrCode2, "导出二维码") }
            IconButton(onClick = {
                vm.exportExcel { f -> f?.let { ShareUtil.shareFile(ctx, it, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "导出工资明细") } }
            }) { Icon(Icons.Filled.IosShare, "导出表格") }
        }
    ) { pad ->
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
            SummaryCard(sum, tab, totalHours, tabRows.size)
            if (tabRows.isEmpty()) EmptyHint("这段时间没有记录")
            else LazyColumn(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                grouped.forEach { (day, dayRows) ->
                    val daySum = WorkSummary.from(dayRows.map { it.record })
                    item {
                        Row(
                            Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(day, fontSize = 13.sp, color = Color.Gray)
                            Text(
                                buildString {
                                    if (tab != 2 && daySum.num > 0) append("${fmtNum(daySum.num)}件  ")
                                    append("¥${Money.moneyText(daySum.net)}")
                                },
                                fontSize = 13.sp, color = Color(0xFF2E7D32)
                            )
                        }
                    }
                    items(dayRows, key = { it.record.id }) { row ->
                        val r = row.record
                        val type = when (r.recordType) { 1 -> "计件"; 2 -> "计时"; 3 -> "调整"; else -> "其他" }
                        val name = listOfNotNull(
                            row.styleName?.takeIf { it.isNotBlank() },
                            row.processName?.takeIf { it.isNotBlank() }
                        ).joinToString("·")
                        Row(
                            Modifier.fillMaxWidth().clickable { nav.navigate(Routes.recordDetail(r.id)) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(r.recordTime.substring(11).take(5), fontSize = 12.sp, color = Color.Gray, modifier = Modifier.width(42.dp))
                            Column(Modifier.weight(1f).padding(horizontal = 6.dp)) {
                                Text(
                                    "$type $name".trim(),
                                    fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    detailLine(r.recordType, r.pieceNum, r.workHour, r.unitPrice),
                                    fontSize = 11.sp, color = Color.Gray
                                )
                            }
                            Text("¥${Money.moneyText(r.totalMoney + r.subsidy - r.deduct)}", fontSize = 14.sp, color = Color(0xFF2E7D32))
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFEEEEEE))
                    }
                }
                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }

    if (showQrPick) {
        QrRangePickDialog(
            qrRange = qrRange,
            onPick = { qrRange = it },
            onConfirm = {
                showQrPick = false
                qrGenerating = true
                vm.exportQr(qrRange) { bmp ->
                    qrGenerating = false
                    qrBitmap = bmp
                }
            },
            onDismiss = { showQrPick = false }
        )
    }
    if (qrGenerating) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("生成中") },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                    Text("正在生成统计二维码...", fontSize = 13.sp, modifier = Modifier.padding(start = 12.dp))
                }
            },
            confirmButton = {},
            dismissButton = {}
        )
    }
    qrBitmap?.let { bmp ->
        QrShowDialog(
            bmp = bmp,
            range = qrRange,
            onSave = {
                val ok = QrCode.savePng(ctx, bmp, "统计二维码_${qrRange.start}_${qrRange.end}.png")
                Toast.makeText(ctx, if (ok != null) "已保存到相册" else "保存失败，可使用「分享」保存", Toast.LENGTH_SHORT).show()
            },
            onShare = {
                QrCode.saveSharePng(ctx, bmp, "统计二维码_${qrRange.start}_${qrRange.end}.png")?.let {
                    ShareUtil.shareFile(ctx, it, "image/png", "分享统计二维码")
                }
            },
            onDismiss = { qrBitmap = null }
        )
    }
}

private fun fmtNum(v: Double): String = if (v == v.toLong().toDouble()) v.toLong().toString() else "%.2f".format(v)

private fun detailLine(type: Int, num: Double, hour: Double, unit: Long): String = when (type) {
    1 -> "${fmtNum(num)}件 × ¥${Money.moneyText(unit)}"
    2 -> "${fmtNum(hour)}小时 × ¥${Money.moneyText(unit)}"
    else -> "补贴 / 扣款"
}

@Composable
private fun SummaryCard(s: WorkSummary, tab: Int, totalHours: Double, count: Int) {
    Card(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                Cell("实发", "¥${Money.moneyText(s.net)}", Color(0xFF2E7D32), 17)
                Cell("工资", "¥${Money.moneyText(s.workMoney)}")
                Cell("补贴", "¥${Money.moneyText(s.subsidy)}")
                Cell("扣款", "¥${Money.moneyText(s.deduct)}", Color(0xFFC62828))
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                if (tab != 2) Cell("计件合计", "${fmtNum(s.num)} 件", Color.DarkGray)
                if (tab != 1) Cell("计时合计", "${fmtNum(totalHours)} 小时", Color.DarkGray)
                Cell("记录条数", "$count 条", Color.DarkGray)
            }
        }
    }
}

@Composable
private fun Cell(label: String, value: String, color: Color = Color.Unspecified, valueSize: Int = 15) {
    Column {
        Text(label, fontSize = 11.sp, color = Color.Gray)
        Text(value, fontSize = valueSize.sp, color = if (color == Color.Unspecified) Color.Unspecified else color)
    }
}

/** 选择导出时间段的对话框 */
@Composable
private fun QrRangePickDialog(
    qrRange: DateRange,
    onPick: (DateRange) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("导出统计二维码") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("选择要导出的时间段，生成后可在另一台设备上扫码查看。", fontSize = 12.sp, color = Color.Gray)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(qrRange == DateRange.today(), onClick = { onPick(DateRange.today()) }, label = { Text("今日") })
                    FilterChip(qrRange == DateRange.yesterday(), onClick = { onPick(DateRange.yesterday()) }, label = { Text("昨日") })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(qrRange == DateRange.thisWeek(), onClick = { onPick(DateRange.thisWeek()) }, label = { Text("本周") })
                    FilterChip(qrRange == DateRange.thisMonth(), onClick = { onPick(DateRange.thisMonth()) }, label = { Text("本月") })
                }
                Text("范围：${qrRange.start} ~ ${qrRange.end}", fontSize = 12.sp, color = Color.Gray)
            }
        },
        confirmButton = { TextButton(onClick = onConfirm) { Text("生成二维码") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

/** 展示生成好的二维码：可保存到相册或分享 */
@Composable
private fun QrShowDialog(
    bmp: Bitmap,
    range: DateRange,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("统计二维码") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(bmp.asImageBitmap(), contentDescription = "统计二维码", Modifier.size(250.dp))
                Spacer(Modifier.height(8.dp))
                Text("${range.start} ~ ${range.end}", fontSize = 13.sp)
                Text(
                    "另一台设备打开本软件「扫一扫」即可查看",
                    fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(top = 2.dp)
                )
            }
        },
        confirmButton = { TextButton(onClick = onShare) { Text("分享") } },
        dismissButton = {
            Row {
                TextButton(onClick = onSave) { Text("保存相册") }
                TextButton(onClick = onDismiss) { Text("完成") }
            }
        }
    )
}
