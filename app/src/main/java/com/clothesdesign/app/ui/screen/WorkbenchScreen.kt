package com.clothesdesign.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.clothesdesign.app.ui.components.MoneyTag
import com.clothesdesign.app.ui.nav.Routes
import com.clothesdesign.app.ui.vm.WorkbenchViewModel
import com.clothesdesign.app.util.Money

@Composable
fun WorkbenchScreen(nav: NavController, vm: WorkbenchViewModel = viewModel()) {
    val today by vm.today.collectAsState()
    val month by vm.month.collectAsState()

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("工作台", fontSize = 24.sp)

        // 今日卡片
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("今日", fontSize = 13.sp, color = Color.Gray)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    MoneyTag("产量(件)", if (today.num == today.num.toLong().toDouble()) today.num.toLong().toString() else today.num.toString())
                    MoneyTag("工资(元)", "¥${Money.moneyText(today.workMoney)}")
                }
            }
        }

        // 本月卡片
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("本月", fontSize = 13.sp, color = Color.Gray)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    MoneyTag("产量(件)", if (month.num == month.num.toLong().toDouble()) month.num.toLong().toString() else month.num.toString())
                    MoneyTag("工资(元)", "¥${Money.moneyText(month.workMoney)}", Color(0xFF2E7D32))
                    MoneyTag("实发(元)", "¥${Money.moneyText(month.net)}", MaterialTheme.colorScheme.primary)
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            EntryCard(Icons.Filled.Work, "计件报工", Color(0xFF1976D2), modifier = Modifier.weight(1f)) { nav.navigate(Routes.PIECE_WORK) }
            EntryCard(Icons.Filled.Timer, "计时报工", Color(0xFF388E3C), modifier = Modifier.weight(1f)) { nav.navigate(Routes.TIME_WORK) }
        }
    }
}

@Composable
private fun EntryCard(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier.fillMaxWidth().clickable { onClick() }) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, label, tint = color, modifier = Modifier.padding(8.dp))
            Text(label, fontSize = 16.sp)
        }
    }
}
