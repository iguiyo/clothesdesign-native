package com.clothesdesign.app.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.clothesdesign.app.ui.components.AppScaffold

@Composable
fun GuideScreen(nav: NavController) {
    AppScaffold(title = "使用说明", onBack = { nav.popBackStack() }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
            Section("一、先建基础档案")
            P("1. 「我的 → 工序库」里录入常用工序，并设置计时单价（元/小时）。")
            P("2. 「我的 → 款式管理」里新增款式，可填款号、样板图、备注。")
            P("3. 点进款式详情 → 右下角 + ，绑定该款式涉及的工序，并设置每件的计件单价。一款一价，互不影响。")

            Section("二、日常报工")
            P("· 计件：工作台 → 计件报工，选款式 → 选工序 → 填件数，自动计算本次工资。可加照片、补贴、扣款。")
            P("· 计时：工作台 → 计时报工，选工序 → 填工时，自动计算。")
            P("· 补贴/扣款：工作台或记录页可单独录入（不关联款式工序）。")

            Section("三、查看与统计")
            P("· 「记录」页按日期区间筛选，按天分组，点进可编辑件数/工时/补贴/照片。")
            P("· 「统计」页汇总实发、工资、补贴、扣款，右上角可导出 CSV（用 Excel/WPS 打开）。")

            Section("四、备份与安全")
            P("· 「我的 → 备份与恢复」可立即备份为 JSON，并分享到网盘 / 电脑；换手机时导入即可。")
            P("· 删除的记录、款式、工序进入「回收站」，30 天内可随时恢复，也可永久删除。")
            P("· 金额在数据库中以「分」为整数存储，避免小数误差。")

            Section("五、注意事项")
            P("· 本应用纯本地运行，请务必定期导出备份，防止手机丢失或损坏导致数据丢失。")
            P("· 永久删除会同时删除关联的照片文件，操作前请确认。")
        }
    }
}

@Composable
private fun Section(title: String) {
    Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
}

@Composable
private fun P(text: String) {
    Text(text, fontSize = 13.sp, modifier = Modifier.padding(vertical = 2.dp))
}
