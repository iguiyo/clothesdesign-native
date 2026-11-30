package com.clothesdesign.app.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Card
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.clothesdesign.app.ui.components.AppScaffold
import com.clothesdesign.app.ui.components.EmptyHint
import com.clothesdesign.app.ui.components.ObserveToast
import com.clothesdesign.app.ui.components.rememberConfirm
import com.clothesdesign.app.ui.nav.Routes
import com.clothesdesign.app.ui.vm.RecycleViewModel
import com.clothesdesign.app.util.Money

@Composable
fun RecycleScreen(nav: NavController, vm: RecycleViewModel = viewModel()) {
    val records by vm.deletedRecords.collectAsState()
    val styles by vm.deletedStyles.collectAsState()
    val processes by vm.deletedProcesses.collectAsState()
    val (_, confirm, _) = rememberConfirm()
    ObserveToast(vm.uiMsg, vm::clearMsg)

    var tab by remember { mutableStateOf(0) }
    AppScaffold(title = "回收站", onBack = { nav.popBackStack() }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("记录(${records.size})") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("款式(${styles.size})") })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("工序(${processes.size})") })
            }
            when (tab) {
                0 -> {
                    if (records.isEmpty()) EmptyHint("没有已删除的记录")
                    else LazyColumn(Modifier.padding(12.dp)) {
                        items(records, key = { it.id }) { r ->
                            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Row(Modifier.padding(12.dp)) {
                                    Column(Modifier.weight(1f)) {
                                        Text("记录 #${r.id}", fontSize = 14.sp)
                                        Text("实发 ¥${Money.moneyText(r.totalMoney + r.subsidy - r.deduct)} · ${r.deleteTime}", fontSize = 11.sp)
                                    }
                                    IconButton(onClick = { vm.restoreRecord(r.id) }) { Icon(Icons.Filled.Restore, "恢复") }
                                    IconButton(onClick = { confirm("永久删除", "不可恢复，图片也会删除。", { vm.hardDeleteRecord(r.id) }) }) {
                                        Icon(Icons.Filled.DeleteForever, "永久删除")
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (styles.isEmpty()) EmptyHint("没有已删除的款式")
                    else LazyColumn(Modifier.padding(12.dp)) {
                        items(styles, key = { it.id }) { s ->
                            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Row(Modifier.padding(12.dp)) {
                                    Column(Modifier.weight(1f)) {
                                        Text(s.styleName, fontSize = 14.sp)
                                        Text(s.styleNo.ifBlank { "无款号" }, fontSize = 11.sp)
                                    }
                                    IconButton(onClick = { vm.restoreStyle(s.id) }) { Icon(Icons.Filled.Restore, "恢复") }
                                    IconButton(onClick = { confirm("永久删除", "不可恢复。", { vm.hardDeleteStyle(s.id) }) }) {
                                        Icon(Icons.Filled.DeleteForever, "永久删除")
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (processes.isEmpty()) EmptyHint("没有已删除的工序")
                    else LazyColumn(Modifier.padding(12.dp)) {
                        items(processes, key = { it.id }) { p ->
                            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Row(Modifier.padding(12.dp)) {
                                    Column(Modifier.weight(1f)) {
                                        Text(p.processName, fontSize = 14.sp)
                                        Text("¥${Money.moneyText(p.timePrice)}/小时", fontSize = 11.sp)
                                    }
                                    IconButton(onClick = { vm.restoreProcess(p.id) }) { Icon(Icons.Filled.Restore, "恢复") }
                                    IconButton(onClick = { confirm("永久删除", "不可恢复。", { vm.hardDeleteProcess(p.id) }) }) {
                                        Icon(Icons.Filled.DeleteForever, "永久删除")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
