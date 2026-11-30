package com.clothesdesign.app.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.clothesdesign.app.ui.components.AppScaffold
import com.clothesdesign.app.ui.components.ObserveToast
import com.clothesdesign.app.ui.vm.StyleEditViewModel
import com.clothesdesign.app.util.ImageCapture

@Composable
fun StyleEditScreen(nav: NavController, id: Long, vm: StyleEditViewModel = viewModel()) {
    val ctx = LocalContext.current
    var menu by remember { mutableStateOf(false) }
    var pendingTarget by remember { mutableStateOf<Pair<java.io.File, android.net.Uri>?>(null) }

    val takePic = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) pendingTarget?.first?.absolutePath?.let { vm.setSampleImg(it) }
        pendingTarget = null
    }
    val pickPic = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { ImageCapture.copyFromUri(ctx, it)?.let { p -> vm.setSampleImg(p) } }
    }

    val doCapture: () -> Unit = {
        val (f, u) = ImageCapture.newCaptureTarget(ctx)
        pendingTarget = f to u
        takePic.launch(u)
    }
    val requestCamera = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) doCapture()
        else Toast.makeText(ctx, "需要相机权限才能拍照，请在系统设置中开启", Toast.LENGTH_LONG).show()
    }
    // 声明了 CAMERA 权限但未授予时直接调相机 intent 会闪退，故先检查再请求
    val startCamera: () -> Unit = {
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            doCapture()
        } else {
            requestCamera.launch(Manifest.permission.CAMERA)
        }
    }

    androidx.compose.runtime.LaunchedEffect(id) { vm.load(if (id < 0) null else id) }
    ObserveToast(vm.uiMsg, vm::clearMsg)

    val img = vm.sampleImg.value
    AppScaffold(title = if (id < 0) "新增款式" else "编辑款式", onBack = { nav.popBackStack() }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp)) {
            Text("款式名称")
            OutlinedTextField(vm.styleName.value, { vm.styleName.value = it },
                placeholder = { Text("如：连衣裙") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            androidx.compose.foundation.layout.Spacer(Modifier.height(12.dp))
            Text("款号（选填）")
            OutlinedTextField(vm.styleNo.value, { vm.styleNo.value = it },
                placeholder = { Text("如：A-001") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            androidx.compose.foundation.layout.Spacer(Modifier.height(12.dp))
            Text("样板图（选填）")
            Box(
                Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(8.dp))
                    .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                    .clickable { menu = true },
                contentAlignment = Alignment.Center
            ) {
                if (img.isNullOrBlank()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Add, "添加", tint = Color.Gray)
                        Text("拍照 / 相册", fontSize = 12.sp, color = Color.Gray)
                    }
                } else {
                    AsyncImage(
                        model = ImageRequest.Builder(ctx).data(java.io.File(img)).size(480).crossfade(false).build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text("拍照") }, onClick = {
                        menu = false
                        startCamera()
                    })
                    DropdownMenuItem(text = { Text("从相册选择") }, onClick = { menu = false; pickPic.launch("image/*") })
                    if (!img.isNullOrBlank()) DropdownMenuItem(text = { Text("移除图片") }, onClick = { menu = false; vm.setSampleImg(null) })
                }
            }
            androidx.compose.foundation.layout.Spacer(Modifier.height(12.dp))
            Text("备注（选填）")
            OutlinedTextField(vm.remark.value, { vm.remark.value = it },
                placeholder = { Text("备注信息") }, modifier = Modifier.fillMaxWidth().height(100.dp))
            androidx.compose.foundation.layout.Spacer(Modifier.height(24.dp))
            Button(onClick = { vm.save { nav.popBackStack() } }, modifier = Modifier.fillMaxWidth()) { Text("保存") }
        }
    }
}
