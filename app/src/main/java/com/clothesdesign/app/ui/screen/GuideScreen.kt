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
            Section("一、第一次用，先做这几步")
            P("1. 打开就能用，不用注册，也不用联网。")
            P("2. 最快的办法：直接点「工作台 → 计件报工」，当场填款式名、工序名、单价和件数。")
            P("3. 想以后少打字：去「我的 → 款式管理」「工序库」把常用款和工序存好；这只是整理工具，不建也能报工。")
            P("4. 先去「我的 → 备份与恢复」点一次「立即备份」，心里有个底。")

            Section("二、怎么记计件工资（按件算）")
            P("1. 工作台 → 计件报工。")
            P("2. 填款式名（如“圆领T恤”）、工序名（如“车领”）、每件多少钱。")
            P("3. 填这次做了多少件，下面会自动算出这次工资。")
            P("4. 补贴、扣款可填可不填；想留个证据就加张照片。")
            P("5. 点「提交报工」，这条记录就存下了。")

            Section("三、怎么记计时工资（按小时算）")
            P("1. 工作台 → 计时报工。")
            P("2. 填工作内容（如“整烫”）、每小时多少钱。")
            P("3. 填做了几小时，可以写 0.5、1.5 这样的半个钟头或一个半钟头。")
            P("4. 补贴、扣款、照片、备注都可不填，点「提交报工」保存。")

            Section("四、记错了怎么改、怎么删")
            P("1. 在底部「记录」页按日期找到那条，点进去就能改件数、工时、补贴、扣款、照片和备注。")
            P("2. 改完点「保存修改」，统计里的数字会跟着变。")
            P("3. 点记录右边的垃圾桶，记录会先进「回收站」，不是马上没。")
            P("4. 删错了：「我的 → 回收站」里点一下就能恢复。")
            P("5. 在回收站点「永久删除」才真的没了，照片也会一起删。")

            Section("五、怎么看统计、导出表格")
            P("1. 底部「统计」页能看今天、本周、本月，也能自己选起止日期。")
            P("2. 最上面四个数：实发（真正到手的）、工资、补贴、扣款。")
            P("3. 想要一份表格，点右上角的分享按钮，导出 Excel（.xlsx），用 WPS 或 Excel 打开。")

            Section("六、怎么备份（换手机前一定先看）")
            P("1. 数据只存在这部手机里，不上网；手机丢了、坏了，就找不回来。")
            P("2. 「我的 → 备份与恢复」→「立即备份」，会生成一个备份文件。")
            P("3. 点备份文件旁的分享按钮，发到微信文件传输助手、网盘或电脑存好。")
            P("4. 换手机、恢复出厂设置、卸载重装之前，必须先做上面两步。")
            P("5. 新手机装好后，进「备份与恢复」→「导入备份」，选原来的文件就能找回数据。")
            P("6. 导入会覆盖手机上现有的全部数据，导入前先想清楚。")

            Section("七、常见问题")
            P("· 拍不了照：第一次拍照要允许相机权限；点过“禁止”的，去手机「设置 → 应用 → 服装统计 → 权限」里打开相机。")
            P("· 工资算错了：先看单价、件数或工时有没有填错；点进记录改好保存，统计会跟着更新。")
            P("· 数据不见了：先去「回收站」看看，大多数是误删，能恢复。")
            P("· 换手机后没数据：多半是还没导入备份，找到之前存的备份文件，按第六步导入。")
            P("· 数字没更新：返回再进一次页面，或重新选一下日期。")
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
