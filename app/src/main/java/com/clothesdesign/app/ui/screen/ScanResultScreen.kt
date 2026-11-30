package com.clothesdesign.app.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.clothesdesign.app.ui.components.AppScaffold
import com.clothesdesign.app.ui.components.EmptyHint
import com.clothesdesign.app.ui.nav.ScanBus
import com.clothesdesign.app.util.Money
import com.clothesdesign.app.util.StatsQr

/** 展示扫码得到的统计快照（只读，不写入本机数据库） */
@Composable
fun ScanResultScreen(nav: NavController) {
    val payload = remember { ScanBus.raw?.let { StatsQr.decode(it) } }
    AppScaffold(title = "扫码结果", onBack = { nav.popBackStack() }) { pad ->
        if (payload == null) {
            EmptyHint("未找到有效的统计数据")
        } else {
            Column(
                Modifier
                    .padding(pad)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(payload.rangeLabel, fontSize = 18.sp)
                        Text(
                            "${payload.start} ~ ${payload.end}",
                            fontSize = 13.sp, color = Color.Gray,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Text(
                            "生成时间：${payload.genAt}    共 ${payload.count} 条记录",
                            fontSize = 12.sp, color = Color.Gray,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            ResultCell("实发", "¥${Money.moneyText(payload.net)}", Color(0xFF2E7D32), 17)
                            ResultCell("工资", "¥${Money.moneyText(payload.workMoney)}")
                            ResultCell("补贴", "¥${Money.moneyText(payload.subsidy)}")
                            ResultCell("扣款", "¥${Money.moneyText(payload.deduct)}", Color(0xFFC62828))
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            ResultCell("计件合计", "${fmtNum(payload.num)} 件", Color.DarkGray)
                            ResultCell("计时合计", "${fmtNum(payload.hours)} 小时", Color.DarkGray)
                            ResultCell("记录条数", "${payload.count} 条", Color.DarkGray)
                        }
                    }
                }
                if (payload.days.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text("每日实发", fontSize = 14.sp, color = Color.Gray)
                            Spacer(Modifier.height(4.dp))
                            payload.days.forEach { d ->
                                Row(
                                    Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(d.date, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                    Text(
                                        buildString {
                                            if (d.num > 0) append("${fmtNum(d.num)}件 ")
                                            if (d.hours > 0) append("${fmtNum(d.hours)}小时")
                                        }.trim(),
                                        fontSize = 11.sp, color = Color.Gray, modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        "¥${Money.moneyText(d.net)}",
                                        fontSize = 13.sp, color = Color(0xFF2E7D32)
                                    )
                                }
                                HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFEEEEEE))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "本页仅展示二维码内的统计快照，不会改动本机数据。",
                    fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ResultCell(label: String, value: String, color: Color = Color.Unspecified, valueSize: Int = 15) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = Color.Gray)
        Text(value, fontSize = valueSize.sp, color = if (color == Color.Unspecified) Color.Unspecified else color)
    }
}

private fun fmtNum(v: Double): String = if (v == v.toLong().toDouble()) v.toLong().toString() else "%.2f".format(v)
