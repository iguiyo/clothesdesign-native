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
import com.clothesdesign.app.data.model.Style
import com.clothesdesign.app.ui.components.AddFab
import com.clothesdesign.app.ui.components.AppScaffold
import com.clothesdesign.app.ui.components.EmptyHint
import com.clothesdesign.app.ui.components.ObserveToast
import com.clothesdesign.app.ui.components.rememberConfirm
import com.clothesdesign.app.ui.nav.Routes
import com.clothesdesign.app.ui.vm.StyleListViewModel

@Composable
fun StyleListScreen(nav: NavController, vm: StyleListViewModel = viewModel()) {
    val styles by vm.styles.collectAsState()
    val kw by vm.keyword.collectAsState()
    val (_, confirm, _) = rememberConfirm()
    ObserveToast(vm.uiMsg, vm::clearMsg)

    AppScaffold(title = "款式管理", onBack = { nav.popBackStack() },
        fab = { AddFab { nav.navigate(Routes.styleEdit()) } }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            OutlinedTextField(
                value = kw, onValueChange = vm::setKeyword,
                placeholder = { Text("搜索款号 / 名称") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(12.dp)
            )
            if (styles.isEmpty()) EmptyHint("还没有款式，点右下角 + 新增")
            else LazyColumn(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                items(styles, key = { it.id }) { s ->
                    StyleCard(
                        s,
                        onClick = { nav.navigate(Routes.styleDetail(s.id)) },
                        onDelete = { confirm("删除款式", "将移到回收站，历史记录保留。", { vm.softDelete(s.id) }) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StyleCard(s: Style, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onClick() }) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
            Column(Modifier.weight(1f)) {
                Text(s.styleName, fontSize = 16.sp)
                if (s.styleNo.isNotBlank()) Text("款号：${s.styleNo}", fontSize = 12.sp)
            }
            IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "删除") }
        }
    }
}
