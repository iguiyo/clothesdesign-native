package com.clothesdesign.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clothesdesign.app.util.Money
import kotlin.math.roundToInt

/**
 * 简易工资折线图：只有高低不同的点和金额，无坐标轴。
 * points 需按日期升序排列（day -> 实发金额，单位分）。
 * 点击某个点回调对应日期。
 */
@Composable
fun WageChart(
    points: List<Pair<String, Long>>,
    modifier: Modifier = Modifier,
    onClickDay: (String) -> Unit
) {
    if (points.isEmpty()) return
    val measurer = rememberTextMeasurer()
    val lineColor = Color(0xFF7E57C2)
    val textColor = Color(0xFF555555)

    Card(modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
        Text("每日实发（元）", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(start = 12.dp, top = 8.dp))
        Canvas(
            Modifier.fillMaxWidth().height(150.dp).padding(horizontal = 8.dp)
                .pointerInput(points) {
                    detectTapGestures { pos ->
                        val n = points.size
                        val step = if (n > 1) size.width.toFloat() / (n - 1) else 0f
                        val idx = if (n > 1) (pos.x / step).roundToInt().coerceIn(0, n - 1) else 0
                        onClickDay(points[idx].first)
                    }
                }
        ) {
            val n = points.size
            val maxV = points.maxOf { it.second }.coerceAtLeast(1L)
            val topPad = 26.dp.toPx()
            val bottomPad = 10.dp.toPx()
            val usable = size.height - topPad - bottomPad
            val stepX = if (n > 1) size.width / (n - 1) else 0f

            val pts = points.mapIndexed { i, (_, v) ->
                val x = if (n > 1) i * stepX else size.width / 2f
                val y = topPad + usable * (1f - v.toFloat() / maxV.toFloat())
                Offset(x, y)
            }

            for (i in 0 until pts.size - 1) {
                drawLine(lineColor, pts[i], pts[i + 1], strokeWidth = 2.dp.toPx())
            }
            pts.forEachIndexed { i, p ->
                drawCircle(lineColor, radius = 4.5.dp.toPx(), center = p)
                drawCircle(Color.White, radius = 2.dp.toPx(), center = p)
                val label = Money.moneyText(points[i].second).removeSuffix(".00")
                val layout = measurer.measure(
                    AnnotatedString(label),
                    style = TextStyle(fontSize = 9.sp, color = textColor)
                )
                val tx = (p.x - layout.size.width / 2f).coerceIn(0f, size.width - layout.size.width)
                drawText(layout, topLeft = Offset(tx, p.y - layout.size.height - 4.dp.toPx()))
            }
        }
        androidx.compose.foundation.layout.Spacer(Modifier.height(8.dp))
    }
}
