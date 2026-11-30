package com.clothesdesign.app.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.clothesdesign.app.ui.components.AppScaffold
import com.clothesdesign.app.ui.components.EmptyHint
import com.clothesdesign.app.ui.components.ObserveToast
import com.clothesdesign.app.ui.components.rememberConfirm
import com.clothesdesign.app.ui.vm.BackupViewModel
import com.clothesdesign.app.util.ShareUtil
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BackupScreen(nav: NavController, vm: BackupViewModel = viewModel()) {
    val ctx = LocalContext.current
    val files by vm.backupFiles.collectAsState()
    val (_, confirm, _) = rememberConfirm()
    ObserveToast(vm.uiMsg, vm::clearMsg)

    val pickImport = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { confirm("恢复备份", "将覆盖当前全部数据，确定继续？", { vm.importFrom(it) { ok -> if (ok) nav.popBackStack() } }) }
    }

    AppScaffold(title = "备份与恢复", onBack = { nav.popBackStack() }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp)) {
            Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.export { f -> f?.let { ShareUtil.shareFile(ctx, it, "application/json", "备份文件") } } },
                    modifier = Modifier.weight(1f)) { Text("立即备份") }
                OutlinedButton(onClick = { pickImport.launch("application/json") },
                    modifier = Modifier.weight(1f)) { Text("导入备份") }
            }
            Text("备份保存在本机，建议导出到网盘或电脑。", fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
            Text("已有备份（${files.size}）", fontSize = 14.sp, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
            if (files.isEmpty()) EmptyHint("暂无备份文件")
            else LazyColumn {
                items(files, key = { it.name }) { f ->
                    BackupItem(f,
                        onShare = { ShareUtil.shareFile(ctx, f, "application/json", f.name) },
                        onRestore = {
                            val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", f)
                            confirm("恢复备份", "将覆盖当前全部数据，确定继续？", { vm.importFrom(uri) { ok -> if (ok) nav.popBackStack() } })
                        },
                        onDelete = { confirm("删除备份", "确定删除该备份文件？", { vm.deleteBackup(f) }) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BackupItem(f: File, onShare: () -> Unit, onRestore: () -> Unit, onDelete: () -> Unit) {
    val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).clickable { onShare() }) {
                Text(f.name, fontSize = 13.sp)
                Text("${fmt.format(Date(f.lastModified()))}  ·  ${"%.1f".format(f.length() / 1024.0)} KB", fontSize = 11.sp)
            }
            IconButton(onClick = onShare) { Icon(Icons.Filled.IosShare, "分享") }
            IconButton(onClick = onRestore) { Icon(Icons.Filled.Restore, "恢复") }
            IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, "删除") }
        }
    }
}
