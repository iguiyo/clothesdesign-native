package com.clothesdesign.app.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.clothesdesign.app.data.model.BoundProcess
import com.clothesdesign.app.data.model.Process
import com.clothesdesign.app.ui.components.AppScaffold
import com.clothesdesign.app.ui.components.EmptyHint
import com.clothesdesign.app.ui.components.ObserveToast
import com.clothesdesign.app.ui.components.rememberConfirm
import com.clothesdesign.app.ui.nav.Routes
import com.clothesdesign.app.ui.vm.StyleDetailViewModel
import com.clothesdesign.app.util.Money

@Composable
fun StyleDetailScreen(nav: NavController, id: Long, vm: StyleDetailViewModel = viewModel()) {
    val style by vm.style.collectAsState()
    val bound by vm.bound.collectAsState()
    val allProcesses by vm.allProcesses.collectAsState()
    val (_, confirm, _) = rememberConfirm()
    ObserveToast(vm.uiMsg, vm::clearMsg)

    LaunchedEffect(id) { vm.load(id) }

    var pickOpen by remember { mutableStateOf(false) }
    var priceOpen by remember { mutableStateOf(false) }
    var editingLink by remember { mutableStateOf<BoundProcess?>(null) }
    var priceText by remember { mutableStateOf("") }

    AppScaffold(
        title = style?.styleName ?: "款式详情",
        onBack = { nav.popBackStack() },
        fab = { com.clothesdesign.app.ui.components.AddFab { pickOpen = true } },
        actions = {
            IconButton(onClick = { nav.navigate(Routes.styleEdit(id)) }) { Icon(Icons.Filled.Edit, "编辑") }
            IconButton(onClick = { confirm("删除款式", "移到回收站，历史记录保留。", { vm.softDelete(id); nav.popBackStack() }) }) {
                Icon(Icons.Filled.Delete, "删除")
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            style?.let { s ->
                if (s.styleNo.isNotBlank()) Text("款号：${s.styleNo}", modifier = Modifier.padding(16.dp), fontSize = 14.sp)
                Text("绑定工序（点击修改计件单价）", modifier = Modifier.padding(start = 16.dp, top = 4.dp), fontSize = 13.sp)
            }
            if (bound.isEmpty()) EmptyHint("还没有绑定工序，点右下角 + 添加")
            else LazyColumn(Modifier.padding(horizontal = 12.dp)) {
                items(bound, key = { it.linkId }) { b ->
                    Card(Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable {
                        editingLink = b; priceText = Money.yuanInputText(b.piecePrice); priceOpen = true
                    }) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(b.processName, fontSize = 15.sp)
                                Text("计件单价：¥${Money.moneyText(b.piecePrice)}/件", fontSize = 12.sp)
                            }
                            IconButton(onClick = { vm.unbindProcess(id, b.linkId) }) { Icon(Icons.Filled.Delete, "解绑") }
                        }
                    }
                }
                item { androidx.compose.foundation.layout.Spacer(Modifier.padding(40.dp)) }
            }
        }
    }

    // 添加绑定：选工序 + 输入单价
    if (pickOpen) {
        val boundIds = bound.map { it.processId }.toSet()
        val candidates = allProcesses.filter { it.isDeleted == 0 && !boundIds.contains(it.id) }
        AlertDialog(
            onDismissRequest = { pickOpen = false },
            title = { Text("选择工序") },
            text = {
                Column {
                    if (candidates.isEmpty()) Text("暂无可绑定的工序，请先在工序库新增。")
                    else candidates.forEach { p ->
                        Row(Modifier.fillMaxWidth().clickable {
                            pickOpen = false
                            editingLink = BoundProcess(0, p.id, 0, 0, p.processName, p.timePrice)
                            priceText = "0"; priceOpen = true
                        }.padding(vertical = 10.dp)) { Text(p.processName) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { pickOpen = false }) { Text("取消") } }
        )
    }

    if (priceOpen && editingLink != null) {
        AlertDialog(
            onDismissRequest = { priceOpen = false; editingLink = null },
            title = { Text("设置计件单价（元/件）") },
            text = { OutlinedTextField(priceText, { priceText = it }, singleLine = true, modifier = Modifier.fillMaxWidth()) },
            confirmButton = {
                TextButton(onClick = {
                    val price = Money.yuanToFen(priceText)
                    if (editingLink!!.linkId == 0L) vm.bindProcess(id, editingLink!!.processId, price)
                    else vm.updatePiecePrice(id, editingLink!!.linkId, price)
                    priceOpen = false; editingLink = null
                }) { Text("确定") }
            },
            dismissButton = { TextButton(onClick = { priceOpen = false; editingLink = null }) { Text("取消") } }
        )
    }

    // 右下角 + 入口：用一个悬浮按钮（在 Scaffold 外部不便，改用顶部不显示 FAB；这里用一个简单方式：在列表为空时提示，可通过顶部菜单添加）
}
