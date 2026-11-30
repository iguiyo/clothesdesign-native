package com.clothesdesign.app.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.clothesdesign.app.util.ImageCapture

/** 照片选择/预览行：拍照 + 相册，显示缩略图，可删除 */
@Composable
fun PhotoRow(photos: List<String>, onAdd: (String) -> Unit, onRemove: (String) -> Unit) {
    val ctx = LocalContext.current
    var menu by remember { mutableStateOf(false) }
    var pendingTarget by remember { mutableStateOf<Pair<java.io.File, android.net.Uri>?>(null) }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) pendingTarget?.first?.absolutePath?.let { onAdd(it) }
        pendingTarget = null
    }
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { ImageCapture.copyFromUri(ctx, it)?.let { p -> onAdd(p) } }
    }

    val doCapture: () -> Unit = {
        val (file, uri) = ImageCapture.newCaptureTarget(ctx)
        pendingTarget = file to uri
        takePicture.launch(uri)
    }
    val requestCamera = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) doCapture()
        else Toast.makeText(ctx, "需要相机权限才能拍照，请在系统设置中开启", Toast.LENGTH_LONG).show()
    }
    // 拍照前先检查相机权限，未授权则发起请求（声明了 CAMERA 权限但未授予时，直接调相机 intent 会闪退）
    val startCamera: () -> Unit = {
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            doCapture()
        } else {
            requestCamera.launch(Manifest.permission.CAMERA)
        }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 80.dp),
            modifier = Modifier.fillMaxWidth().height(if (photos.isEmpty()) 90.dp else 180.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(photos) { path ->
                Box {
                    AsyncImage(
                        // 按显示尺寸解码，避免整张原图进内存（低配机防卡顿）
                        model = ImageRequest.Builder(ctx).data(java.io.File(path)).size(320).crossfade(false).build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp))
                    )
                    Box(
                        Modifier.align(Alignment.TopEnd).size(20.dp).clip(RoundedCornerShape(50))
                            .background(Color(0xAA000000)).clickable { onRemove(path) },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.Close, null, tint = Color.White, modifier = Modifier.size(14.dp)) }
                }
            }
            item {
                Box(
                    Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp))
                        .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                        .clickable { menu = true },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Add, contentDescription = "添加图片", tint = Color.Gray)
                        Text("拍照/相册", fontSize = 10.sp, color = Color.Gray)
                    }
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text("拍照") }, onClick = {
                        menu = false
                        startCamera()
                    })
                    DropdownMenuItem(text = { Text("从相册选择") }, onClick = {
                        menu = false
                        pickImage.launch("image/*")
                    })
                }
            }
        }
    }
}
