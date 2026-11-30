package com.clothesdesign.app.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.clothesdesign.app.data.model.Process
import com.clothesdesign.app.ui.components.AddFab
import com.clothesdesign.app.ui.components.AppScaffold
import com.clothesdesign.app.ui.components.EmptyHint
import com.clothesdesign.app.ui.components.ObserveToast
import com.clothesdesign.app.ui.components.rememberConfirm
import com.clothesdesign.app.ui.nav.Routes
import com.clothesdesign.app.ui.vm.ProcessListViewModel
import com.clothesdesign.app.util.Money

@Composable
fun ProcessListScreen(nav: NavController, vm: ProcessListViewModel = viewModel()) {
    val list by vm.processes.collectAsState()
    val kw by vm.keyword.collectAsState()
    val (_, confirm, _) = rememberConfirm()
    ObserveToast(vm.uiMsg, vm::clearMsg)

    AppScaffold(title = "工序库", onBack = { nav.popBackStack() },
        fab = { AddFab { nav.navigate(Routes.processEdit()) } }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            OutlinedTextField(value = kw, onValueChange = vm::setKeyword,
                placeholder = { Text("搜索工序") }, singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(12.dp))
            if (list.isEmpty()) EmptyHint("还没有工序，点右下角 + 新增")
            else LazyColumn(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                items(list, key = { it.id }) { p ->
                    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { nav.navigate(Routes.processEdit(p.id)) }) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(p.processName, fontSize = 16.sp)
                                Text("计时单价：¥${Money.moneyText(p.timePrice)}/小时", fontSize = 12.sp)
                            }
                            IconButton(onClick = { confirm("删除工序", "移到回收站，历史记录保留。", { vm.softDelete(p.id) }) }) {
                                Icon(Icons.Filled.Delete, "删除")
                            }
                        }
                    }
                }
            }
        }
    }
}
