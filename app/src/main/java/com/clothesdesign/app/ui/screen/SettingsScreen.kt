package com.clothesdesign.app.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.clothesdesign.app.ui.components.AppScaffold
import com.clothesdesign.app.ui.components.ObserveToast
import com.clothesdesign.app.ui.components.rememberConfirm
import com.clothesdesign.app.ui.nav.Routes
import com.clothesdesign.app.ui.vm.SettingsViewModel

@Composable
fun SettingsScreen(nav: NavController, vm: SettingsViewModel = viewModel()) {
    val ctx = LocalContext.current
    val (_, confirm, _) = rememberConfirm()
    ObserveToast(vm.uiMsg, vm::clearMsg)
    var sizeMb by remember { mutableStateOf(vm.exportsSizeMb()) }
    val version = runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrDefault("1.0.1")

    AppScaffold(title = "设置", onBack = { nav.popBackStack() }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                Text("应用版本", fontSize = 14.sp, modifier = Modifier.weight(1f))
                Text("v$version", fontSize = 14.sp)
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                Text("导出文件占用", fontSize = 14.sp, modifier = Modifier.weight(1f))
                Text("${"%.2f".format(sizeMb)} MB", fontSize = 14.sp)
            }
            Button(onClick = {
                confirm("清空导出文件", "将删除已导出的 Excel 等临时文件，不影响业务数据。", {
                    vm.clearExports { n -> sizeMb = vm.exportsSizeMb(); vm.uiMsg.tryEmit("已清理 $n 个文件") }
                })
            }, modifier = Modifier.fillMaxWidth()) { Text("清空导出文件") }
            OutlinedButton(onClick = { nav.navigate(Routes.BACKUP) }, modifier = Modifier.fillMaxWidth()) { Text("备份与恢复") }
            OutlinedButton(onClick = { nav.navigate(Routes.GUIDE) }, modifier = Modifier.fillMaxWidth()) { Text("使用说明") }
            Text("所有数据仅保存在本机，不上传任何云端。", fontSize = 11.sp, modifier = Modifier.padding(top = 24.dp))
        }
    }
}
