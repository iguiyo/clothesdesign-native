package com.clothesdesign.app.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.time.LocalDate

/** 点击弹出系统日期选择器，返回 yyyy-MM-dd */
@Composable
fun DateField(value: String, label: String, modifier: Modifier = Modifier, onSelect: (LocalDate) -> Unit) {
    val ctx = LocalContext.current
    val initial = runCatching { LocalDate.parse(value) }.getOrDefault(LocalDate.now())
    Box(
        modifier.padding(vertical = 4.dp)
            .border(1.dp, Color.LightGray, RoundedCornerShape(6.dp))
            .clickable {
                DatePickerDialog(
                    ctx,
                    { _, y, m, d -> onSelect(LocalDate.of(y, m + 1, d)) },
                    initial.year, initial.monthValue - 1, initial.dayOfMonth
                ).show()
            }
            .padding(horizontal = 10.dp, vertical = 10.dp)
    ) { Text("$label：$value", maxLines = 1) }
}
