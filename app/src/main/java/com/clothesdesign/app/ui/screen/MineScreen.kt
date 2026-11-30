package com.clothesdesign.app.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.clothesdesign.app.ui.nav.Routes

@Composable
fun MineScreen(nav: NavController) {
    Column(Modifier.fillMaxSize()) {
        Text("我的", fontSize = 24.sp, modifier = Modifier.padding(16.dp))
        MenuItem(Icons.Filled.Checkroom, "款式管理") { nav.navigate(Routes.STYLE_LIST) }
        MenuItem(Icons.Filled.List, "工序库") { nav.navigate(Routes.PROCESS_LIST) }
        MenuItem(Icons.Filled.DeleteOutline, "回收站") { nav.navigate(Routes.RECYCLE) }
        MenuItem(Icons.Filled.SwapHoriz, "备份与恢复") { nav.navigate(Routes.BACKUP) }
        MenuItem(Icons.Filled.QrCodeScanner, "扫一扫识别统计码") { nav.navigate(Routes.SCAN) }
        MenuItem(Icons.Filled.Settings, "设置") { nav.navigate(Routes.SETTINGS) }
        MenuItem(Icons.Filled.Info, "关于") { nav.navigate(Routes.ABOUT) }
        MenuItem(Icons.AutoMirrored.Filled.Help, "使用说明") { nav.navigate(Routes.GUIDE) }
    }
}

@Composable
private fun MenuItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, label, modifier = Modifier.padding(end = 16.dp))
        Text(label, fontSize = 16.sp, modifier = Modifier.weight(1f))
    }
    Divider()
}
