package com.clothesdesign.app.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 通用下拉选择器：点击后弹出列表对话框选择 */
@Composable
fun <T> SimplePicker(
    label: String,
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    display: (T) -> String,
    placeholder: String = "请选择"
) {
    var open by remember { mutableStateOf(false) }
    Column {
        if (label.isNotEmpty()) Text(label, fontSize = 13.sp)
        Box(
            Modifier.fillMaxWidth().padding(vertical = 4.dp)
                .border(1.dp, Color.LightGray, RoundedCornerShape(6.dp))
                .clickable { open = true }
                .padding(12.dp)
        ) {
            Text(
                if (selected != null) display(selected) else placeholder,
                color = if (selected == null) Color.Gray else Color.Unspecified
            )
        }
    }
    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text(label.ifEmpty { placeholder }) },
            text = {
                if (options.isEmpty()) {
                    Text("暂无可选项", color = Color.Gray)
                } else {
                    LazyColumn(Modifier.heightIn(max = 360.dp)) {
                        items(options) { opt ->
                            Text(
                                display(opt),
                                fontSize = 15.sp,
                                color = if (opt == selected) MaterialTheme.colorScheme.primary else Color.Unspecified,
                                modifier = Modifier.fillMaxWidth()
                                    .clickable { onSelect(opt); open = false }
                                    .padding(vertical = 14.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { open = false }) { Text("取消") } }
        )
    }
}
