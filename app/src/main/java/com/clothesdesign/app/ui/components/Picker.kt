package com.clothesdesign.app.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 通用下拉选择器 */
@Composable
fun <T> SimplePicker(
    label: String,
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    display: (T) -> String,
    placeholder: String = "请选择"
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        if (label.isNotEmpty()) Text(label, fontSize = 13.sp)
        Box(
            Modifier.fillMaxWidth().padding(vertical = 4.dp)
                .border(1.dp, Color.LightGray, RoundedCornerShape(6.dp))
                .clickable { expanded = true }
                .padding(12.dp)
        ) {
            Text(
                if (selected != null) display(selected) else placeholder,
                color = if (selected == null) Color.Gray else Color.Unspecified
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(display(opt)) },
                    onClick = { onSelect(opt); expanded = false }
                )
            }
        }
    }
}
