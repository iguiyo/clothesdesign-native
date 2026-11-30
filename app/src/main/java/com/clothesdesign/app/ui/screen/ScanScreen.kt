package com.clothesdesign.app.ui.screen

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.clothesdesign.app.ui.components.AppScaffold
import com.clothesdesign.app.ui.nav.Routes
import com.clothesdesign.app.ui.nav.ScanBus
import com.clothesdesign.app.util.StatsQr
import com.google.common.util.concurrent.ListenableFuture
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.LuminanceSource
import com.google.zxing.MultiFormatReader
import com.google.zxing.NotFoundException
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** 扫一扫：相机实时识别 + 相册图片识别，仅认本软件导出的统计二维码 */
@Composable
fun ScanScreen(nav: NavController) {
    val ctx = LocalContext.current
    val granted = remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted.value = it
    }
    LaunchedEffect(Unit) { if (!granted.value) permLauncher.launch(Manifest.permission.CAMERA) }

    var torch by remember { mutableStateOf(false) }
    val cameraState = remember { mutableStateOf<Camera?>(null) }
    LaunchedEffect(torch, granted.value) {
        cameraState.value?.cameraControl?.enableTorch(torch)
    }

    fun handle(raw: String) {
        if (StatsQr.decode(raw) == null) {
            Toast.makeText(ctx, "无法识别：仅支持本软件导出的统计二维码", Toast.LENGTH_LONG).show()
        } else {
            ScanBus.raw = raw
            nav.navigate(Routes.SCAN_RESULT)
        }
    }

    val scope = rememberCoroutineScope()
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = withContext(Dispatchers.IO) { decodeImage(ctx, uri) }
                if (raw == null) {
                    Toast.makeText(ctx, "未识别到本软件的统计二维码", Toast.LENGTH_LONG).show()
                } else {
                    handle(raw)
                }
            }
        }
    }

    AppScaffold(
        title = "扫一扫",
        onBack = { nav.popBackStack() },
        actions = {
            if (granted.value) {
                IconButton(onClick = { torch = !torch }) {
                    Icon(if (torch) Icons.Filled.FlashOff else Icons.Filled.FlashOn, contentDescription = "手电筒")
                }
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (granted.value) {
                    CameraScanView(
                        onResult = { raw ->
                            vibrate(ctx)
                            handle(raw)
                        },
                        onCamera = { cameraState.value = it }
                    )
                    ViewfinderOverlay()
                } else {
                    Column(
                        Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("需要相机权限才能扫码", color = Color.Gray, fontSize = 14.sp)
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(onClick = { permLauncher.launch(Manifest.permission.CAMERA) }) {
                            Text("授权相机")
                        }
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedButton(onClick = {
                    galleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, Modifier.padding(end = 6.dp))
                    Text("从相册识别")
                }
            }
        }
    }
}

/** 相机预览 + 逐帧解码，识别成功回调一次并停止 */
@Composable
private fun CameraScanView(onResult: (String) -> Unit, onCamera: (Camera?) -> Unit) {
    val ctx = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(ctx) }
    val executor = remember { Executors.newSingleThreadExecutor() }
    val reader = remember {
        MultiFormatReader().apply {
            setHints(
                mapOf(
                    DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
                    DecodeHintType.TRY_HARDER to true
                )
            )
        }
    }
    // 供 onDispose 时解绑；用可空局部变量避免在相机尚未初始化时阻塞主线程
    var providerRef: androidx.camera.lifecycle.ProcessCameraProvider? = null

    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

    LaunchedEffect(Unit) {
        try {
            val provider = ProcessCameraProvider.getInstance(ctx)
                .await(ContextCompat.getMainExecutor(ctx))
            providerRef = provider
            val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
            var flip = false
            var hit = false
            analysis.setAnalyzer(executor, ImageAnalysis.Analyzer { proxy: ImageProxy ->
                if (!hit) {
                    val raw = decodeFrame(reader, proxy, flip)
                    flip = !flip
                    if (raw != null) {
                        hit = true
                        ContextCompat.getMainExecutor(ctx).execute {
                            onResult(raw)
                        }
                    }
                }
                proxy.close()
            })
            val camera = provider.bindToLifecycle(
                lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis
            )
            onCamera(camera)
        } catch (e: Exception) {
            // 相机初始化失败（个别机型异常），界面保持留空
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try { providerRef?.unbindAll() } catch (e: Exception) { }
            onCamera(null)
            executor.shutdown()
            reader.reset()
        }
    }
}

/** 相机 YUV 帧解码；allowRotate 为真时失败后再试旋转 90°（竖持手机） */
private fun decodeFrame(reader: MultiFormatReader, proxy: ImageProxy, allowRotate: Boolean): String? {
    return try {
        val w = proxy.width
        val h = proxy.height
        val plane = proxy.planes[0]
        val buf = plane.buffer
        val rowStride = plane.rowStride
        val data = if (rowStride == w) {
            ByteArray(w * h).also { buf.get(it) }
        } else {
            ByteArray(w * h).also { d ->
                var pos = 0
                for (row in 0 until h) {
                    buf.position(row * rowStride)
                    buf.get(d, pos, w)
                    pos += w
                }
            }
        }
        fun tryDecode(src: LuminanceSource): String? = try {
            reader.decodeWithState(BinaryBitmap(HybridBinarizer(src))).text
        } catch (e: NotFoundException) {
            null
        }

        var r = tryDecode(PlanarYUVLuminanceSource(data, w, h, 0, 0, w, h, false))
        if (r == null && allowRotate) {
            val rotated = ByteArray(data.size)
            for (y in 0 until h) for (x in 0 until w) rotated[x * h + y] = data[y * w + x]
            r = tryDecode(PlanarYUVLuminanceSource(rotated, h, w, 0, 0, h, w, false))
        }
        reader.reset()
        r
    } catch (e: Exception) {
        null
    }
}

/** 从相册图片解码二维码；失败返回 null */
private fun decodeImage(ctx: Context, uri: Uri): String? {
    return try {
        val resolver = ctx.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= 512 && bounds.outHeight / (sample * 2) >= 512) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return null
        val w = bmp.width
        val h = bmp.height
        val pixels = IntArray(w * h)
        bmp.getPixels(pixels, 0, w, 0, 0, w, h)
        bmp.recycle()

        val reader = MultiFormatReader().apply {
            setHints(
                mapOf(
                    DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
                    DecodeHintType.TRY_HARDER to true
                )
            )
        }
        fun tryDecode(src: LuminanceSource): String? = try {
            reader.decodeWithState(BinaryBitmap(HybridBinarizer(src))).text
        } catch (e: NotFoundException) {
            null
        }

        var r = tryDecode(RGBLuminanceSource(w, h, pixels))
        if (r == null) {
            // 方向不对时旋转 90° 再试
            val rotated = IntArray(w * h)
            for (y in 0 until h) for (x in 0 until w) rotated[x * h + y] = pixels[y * w + x]
            r = tryDecode(RGBLuminanceSource(h, w, rotated))
        }
        reader.reset()
        r
    } catch (e: Exception) {
        null
    }
}

/** 半透明遮罩 + 中间取景框 */
@Composable
private fun ViewfinderOverlay() {
    Canvas(Modifier.fillMaxSize()) {
        val side = size.minDimension * 0.6f
        val left = (size.width - side) / 2f
        val top = (size.height - side) / 2f
        val window = Rect(left, top, left + side, top + side)
        val outer = Path().apply { addRect(Rect(0f, 0f, size.width, size.height)) }
        val inner = Path().apply { addRect(window) }
        val mask = Path()
        mask.op(outer, inner, PathOperation.Difference)
        drawPath(mask, Color.Black.copy(alpha = 0.5f))
        drawRect(
            Color.White.copy(alpha = 0.9f),
            topLeft = Offset(left, top),
            size = Size(side, side),
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

private suspend fun <T> ListenableFuture<T>.await(executor: Executor): T =
    suspendCancellableCoroutine { cont ->
        addListener({
            try { cont.resume(get()) } catch (e: Throwable) { cont.resumeWithException(e) }
        }, executor)
    }

private fun vibrate(ctx: Context) = try {
    val vib: Vibrator = if (Build.VERSION.SDK_INT >= 31) {
        (ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
    } else {
        @Suppress("DEPRECATION") ctx.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }
    vib.vibrate(VibrationEffect.createOneShot(60, VibrationEffect.DEFAULT_AMPLITUDE))
} catch (e: Exception) {
}
