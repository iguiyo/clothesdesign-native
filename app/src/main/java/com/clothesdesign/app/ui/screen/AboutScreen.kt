package com.clothesdesign.app.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.clothesdesign.app.ui.components.AppScaffold

@Composable
fun AboutScreen(nav: NavController) {
    val ctx = LocalContext.current
    val version = runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrDefault("1.0.1")
    AppScaffold(title = "关于", onBack = { nav.popBackStack() }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(20.dp)) {
            Text("服装计件计时工资", fontSize = 22.sp)
            Text("v$version · Kotlin 原生版", fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
            Text(
                "专为个体裁缝、小型服装加工设计的计件 / 计时工资记账工具。\n\n" +
                    "· 完全离线：所有数据仅保存在本机，不上传任何云端，无需注册登录。\n" +
                    "· 计件报工：按款式 × 工序维护计件单价，录入件数自动算工资。\n" +
                    "· 计时报工：按工序维护计时单价，录入工时自动算工资。\n" +
                    "· 补贴 / 扣款：可单独录入，或在每条记录里附加。\n" +
                    "· 数据可导出为 JSON 备份，也可导出 CSV 工资明细。\n" +
                    "· 软删除机制：删除的内容进入回收站，可恢复或永久删除。",
                fontSize = 14.sp, modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}
