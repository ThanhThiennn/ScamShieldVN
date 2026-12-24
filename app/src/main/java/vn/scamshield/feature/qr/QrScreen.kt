package vn.scamshield.feature.qr

import android.Manifest
import androidx.activity.result.PickVisualMediaRequest
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.os.Build
import android.os.PersistableBundle
import android.widget.Toast
import vn.scamshield.domain.UrlRules
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.*
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import vn.scamshield.core.components.*
import vn.scamshield.domain.ScanType

@Composable
fun QrScreen(shared: Uri?, consumed: () -> Unit, onRead: (String, Boolean) -> Unit) {
    val context = LocalContext.current
    fun allowed() = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    var permission by remember { mutableStateOf(allowed()) }
    var error by remember { mutableStateOf("") }
    val vm: QrPhotoViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val content = state.codes.singleOrNull().orEmpty()
    val input = remember(content) { runCatching { parseQrText(content, false) }.getOrNull() }
    val url = input?.type == ScanType.URL
    var picking by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) {
        picking = false
        if (it != null) vm.read(it)
    }
    LaunchedEffect(shared) {
        if (shared != null) {
            vm.read(shared)
            consumed()
        }
    }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permission = it
        if (!it) error = "Cần quyền camera. Nếu đã từ chối nhiều lần, hãy cấp quyền trong Cài đặt ứng dụng."
    }
    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) {
        permission = allowed()
        if (permission) error = ""
        onPauseOrDispose { }
    }
    Page {
        OutlinedButton({
            picking = true
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }) { Text("Chọn ảnh QR") }
        when {
            picking -> Hint("Chọn một ảnh hoặc quay lại.")
            state.loading -> {
                Hint("Đang đọc ảnh QR…")
                TextButton(vm::reset) { Text("Hủy") }
            }
            state.error != null -> {
                Hint(state.error.orEmpty())
                TextButton(vm::reset) { Text("Thử lại") }
            }
            state.codes.size > 1 -> {
                Hint("Có nhiều mã QR. Chọn một mã để xem trước.")
                state.codes.forEachIndexed { index, code ->
                    OutlinedButton({ vm.accept(listOf(code)) }) {
                        Text("Mã " + (index + 1) + " · " + code.take(100))
                    }
                }
                TextButton(vm::reset) { Text("Quét lại") }
            }
            content.isNotEmpty() -> {
                ShieldCard {
                    Text("Nội dung QR", style = MaterialTheme.typography.titleMedium)
                    if (url) Text("Máy chủ đích: " + remember(content) { UrlRules.parse(content).host })
                    Text(content)
                    OutlinedButton(onClick = {
                        val clip = ClipData.newPlainText("QR", content)
                        if (Build.VERSION.SDK_INT >= 33) {
                            clip.description.extras = PersistableBundle().apply {
                                putBoolean(android.content.ClipDescription.EXTRA_IS_SENSITIVE, true)
                            }
                        }
                        context.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(clip)
                        if (Build.VERSION.SDK_INT < 33) Toast.makeText(context, "Đã sao chép", Toast.LENGTH_SHORT).show()
                    }) { Text("Sao chép nội dung") }
                }
                if (url) Hint("Ứng dụng không tự mở trang web. Hãy kiểm tra địa chỉ trước khi dùng.")
                if (input != null) PrimaryButton(if (url) "Kiểm tra URL" else "Kiểm tra tin nhắn") { onRead(content, url) }
                TextButton(vm::reset) { Text("Quét lại") }
            }
            !permission -> {
                Hint(error.ifEmpty { "Cấp quyền camera để đọc QR trên thiết bị." })
                PrimaryButton("Cho phép dùng camera") { request.launch(Manifest.permission.CAMERA) }
                if (error.isNotEmpty()) {
                    TextButton({
                        try {
                            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)))
                        } catch (_: android.content.ActivityNotFoundException) {
                            error = "Mở Cài đặt Android, chọn Ứng dụng và cấp quyền camera cho ScamShield VN."
                        } catch (_: SecurityException) {
                            error = "Thiết bị đang hạn chế quyền truy cập Cài đặt."
                        }
                    }) { Text("Mở cài đặt ứng dụng") }
                }
            }
            error.isNotEmpty() -> {
                Hint(error)
                PrimaryButton("Thử lại") { error = "" }
            }
            else -> {
                Hint("Đưa một mã QR vào khung. Ứng dụng không tự mở liên kết.")
                CameraReader(vm::accept, { error = "Không đọc được camera. Kiểm tra thiết bị rồi thử lại." })
            }
        }
    }
}

@androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
@Composable
private fun CameraReader(found: (List<String>) -> Unit, failed: () -> Unit) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val view = remember(context) { PreviewView(context).apply { implementationMode = PreviewView.ImplementationMode.COMPATIBLE } }
    AndroidView({ view }, Modifier.fillMaxWidth().height(350.dp))
    DisposableEffect(owner, view) {
        var active = true
        var done = false
        val executor = ContextCompat.getMainExecutor(context)
        val scanner = BarcodeScanning.getClient(BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE).build())
        val future = ProcessCameraProvider.getInstance(context)
        var provider: ProcessCameraProvider? = null
        val preview = Preview.Builder().build().also { it.setSurfaceProvider(view.surfaceProvider) }
        val analysis = ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
        analysis.setAnalyzer(executor) { frame ->
            val image = frame.image
            if (!active || done || image == null) frame.close()
            else try {
                scanner.process(InputImage.fromMediaImage(image, frame.imageInfo.rotationDegrees))
                    .addOnCompleteListener(executor) { task ->
                        frame.close()
                        if (active && !done) {
                            if (!task.isSuccessful) { done = true; failed() }
                            else if (task.result.isNotEmpty()) { done = true; found(task.result.mapNotNull { it.rawValue }) }
                        }
                    }
            } catch (_: Exception) { frame.close(); done = true; failed() }
        }
        future.addListener({
            if (active) try {
                val camera = future.get()
                provider = camera
                val lenses = listOf(CameraSelector.DEFAULT_BACK_CAMERA, CameraSelector.DEFAULT_FRONT_CAMERA)
                val bound = lenses.any { lens ->
                    if (!camera.hasCamera(lens)) false else try {
                        camera.bindToLifecycle(owner, lens, preview, analysis)
                        true
                    } catch (e: Exception) {
                        android.util.Log.w("ShieldCamera", "Camera configuration unavailable: " + e.javaClass.simpleName)
                        camera.unbind(preview, analysis)
                        false
                    }
                }
                if (!bound) failed()
            } catch (e: Exception) {
                android.util.Log.w("ShieldCamera", "Camera initialization failed: " + e.javaClass.simpleName)
                failed()
            }
        }, executor)
        onDispose {
            active = false
            analysis.clearAnalyzer()
            provider?.unbind(preview, analysis)
            scanner.close()
        }
    }
}
