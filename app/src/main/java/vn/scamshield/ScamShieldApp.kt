package vn.scamshield

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import vn.scamshield.core.navigation.*
import vn.scamshield.core.theme.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import vn.scamshield.core.components.*
import vn.scamshield.feature.ScanViewModel
import vn.scamshield.feature.home.*
import vn.scamshield.feature.history.HistoryScreen
import vn.scamshield.data.local.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import vn.scamshield.feature.scan.*
import vn.scamshield.domain.ScanResult
import vn.scamshield.platform.SharedContent
import vn.scamshield.feature.bill.BillOcrViewModel
import vn.scamshield.domain.ScanType
import vn.scamshield.feature.practice.PracticeScreen
import vn.scamshield.feature.qr.QrScreen
import vn.scamshield.feature.bill.BillScreen
import vn.scamshield.feature.auth.*
import vn.scamshield.feature.community.CommunityScreen
import vn.scamshield.feature.family.*
import vn.scamshield.data.remote.FirestoreCommunity
import vn.scamshield.data.remote.FirestoreFamily

@Composable
internal fun ScamShieldApp(
    auth: AuthViewModel = viewModel(),
    openFamily: Boolean = false,
    consumed: () -> Unit = {},
    shared: SharedContent? = null,
    onSharedHandled: () -> Unit = {}
) {
    LaunchedEffect(openFamily) {
        if (openFamily) {
            auth.target = Screen.Family
            consumed()
        }
    }
    val owner = auth.account?.uid?.let { "user:$it" } ?: "guest"
    val context = LocalContext.current.applicationContext
    val vm: ScanViewModel = viewModel(viewModelStoreOwner = auth.profile, key = owner) {
        ScanViewModel(RoomHistory(HistoryDatabase.get(context).scans(), owner))
    }
    DisposableEffect(owner) {
        onDispose {
            val current = auth.account?.uid?.let { "user:$it" } ?: "guest"
            if (owner != current) vm.clearPrivateState()
        }
    }
    key(owner) { ProfileApp(auth, vm, shared, onSharedHandled) }
}

@Composable
private fun ProfileApp(
    auth: AuthViewModel, vm: ScanViewModel, shared: SharedContent?, onSharedHandled: () -> Unit
) {
    val account = auth.account
    val family = if (account?.verified == true && BuildConfig.FIRESTORE_ENABLED) {
        viewModel<FamilyViewModel>(viewModelStoreOwner = auth.profile, key = "family:" + account.uid) {
            FamilyViewModel(account.uid, FirestoreFamily(account.uid))
        }
    } else null
    LaunchedEffect(family) {
        if (family != null) vn.scamshield.data.push.FamilyPush.refresh(family.uid)
    }
    val unread = family?.alerts?.collectAsStateWithLifecycle()?.value?.rows?.count { !it.read } ?: 0
    if (family != null && !BuildConfig.PUSH_ENABLED) ForegroundFamilyNotifications(family)
    LaunchedEffect(vm, family) {
        if (family != null) vm.highRiskEvents.collect {
            family.highRisk()?.let { vm.warning = it }
        }
    }
    val notices = remember { SnackbarHostState() }
    LaunchedEffect(vm.warning) {
        vm.warning?.let {
            notices.showSnackbar(it)
            vm.warning = null
        }
    }
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val current = Screen.entries.find { it.name == entry?.destination?.route } ?: Screen.Home
    val go: (Screen) -> Unit = { target ->
        if (target != current) {
            nav.navigate(target.name) {
                if (target in tabs) popUpTo(Screen.Home.name) { inclusive = false }
                launchSingleTop = true
            }
        }
    }
    LaunchedEffect(auth.target) {
        auth.target?.let { target ->
            nav.navigate(target.name) {
                popUpTo(Screen.Home.name)
                launchSingleTop = true
            }
            auth.target = null
        }
    }
    val incomingImage by rememberUpdatedState(if (auth.target == null) shared as? SharedContent.Image else null)
    val routeState by rememberUpdatedState(remember(shared) { mutableStateOf<Screen?>(null) })
    if (incomingImage != null && routeState.value == null) {
        fun choose(route: Screen) {
            routeState.value = route
            if (nav.currentDestination?.route != route.name) nav.navigate(route.name) {
                popUpTo(Screen.Home.name)
                launchSingleTop = true
            }
        }
        AlertDialog(onDismissRequest = onSharedHandled,
            title = { Text("Bạn muốn làm gì với ảnh này?") },
            text = {
                Column {
                    TextButton({ choose(Screen.Bill) }) { Text("Đối chiếu biên lai") }
                    TextButton({ choose(Screen.Qr) }) { Text("Quét mã QR") }
                }
            },
            confirmButton = { TextButton(onSharedHandled) { Text("Hủy") } })
    }
    LaunchedEffect(shared, auth.target) {
        if (auth.target != null) return@LaunchedEffect
        when (val item = shared) {
            is SharedContent.Text -> {
                val isUrl = item.input.type == ScanType.URL
                if (vm.prepareDraft(item.input.text, isUrl)) {
                    nav.navigate(if (isUrl) Screen.Url.name else Screen.Message.name) {
                        popUpTo(Screen.Home.name)
                        launchSingleTop = true
                    }
                } else vm.warning = "Nội dung chia sẻ không hợp lệ."
                onSharedHandled()
            }
            is SharedContent.Image -> Unit
            null -> Unit
        }
    }
    val open: (ScanResult) -> Unit = {
        vm.openHistory(it)
        go(Screen.Result)
    }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Scaffold(
            snackbarHost = { SnackbarHost(notices) },
            modifier = Modifier.safeDrawingPadding(),
            contentWindowInsets = WindowInsets(0),
            topBar = {
                if (current != Screen.Home) AppTopBar(current) { nav.popBackStack() }
            },
            bottomBar = {
                if (current in tabs) BottomNavBar(current, go)
            }
        ) { padding ->
            NavHost(nav, startDestination = Screen.Home.name, modifier = Modifier.padding(padding)) {
                composable(Screen.Home.name) {
                    val recent by vm.recent.collectAsStateWithLifecycle()
                    HomeScreen(recent, go, open, account != null, unread)
                }
                composable(Screen.Family.name) {
                    if (family != null) FamilyScreen(family)
                    else if (!auth.configured || !BuildConfig.FIRESTORE_ENABLED) OfflineFeature(go, "Liên kết người thân")
                    else Page {
                        Hint(if (account?.verified == true) "Dịch vụ gia đình chưa được bật trên bản này." else "Đăng nhập và xác minh email để liên kết. Chỉ khi cả hai đồng ý mới gửi cảnh báo chung trong ứng dụng.")
                        PrimaryButton("Tài khoản") { go(Screen.Account) }
                    }
                }
                composable(Screen.Message.name) { InputScreen(vm, false) { go(Screen.Result) } }
                composable(Screen.Url.name) { InputScreen(vm, true) { go(Screen.Result) } }
                composable(Screen.Result.name) {
                    val result = vm.selected
                    ResultScreen(result, go, account?.takeIf { it.verified }?.uid) {
                        if (result != null) key(result.id) {
                            vm.qrDestination(result.id)?.let { uri ->
                                QrWebAction(uri) { open -> vm.openQrLink(result.id, uri, open) }
                            }
                            UrlCommunityCard(
                                vm.reportTargets, account, BuildConfig.FIRESTORE_ENABLED,
                                vm.checkedVotes, vm.checkingCommunity
                            ) {
                                if (account?.verified == true) {
                                    vm.checkCommunity(result.id, FirestoreCommunity(account.uid)::lookupTargets)
                                } else null
                            }
                            if (family != null && vm.familyAlertConfirmationId == result.id) {
                                FamilyAlertConfirmation(vm.familyAlertRetry) { vm.confirmFamilyAlert(result.id) }
                            }
                        }
                    }
                }
                composable(Screen.History.name) {
                    val history by vm.history.collectAsStateWithLifecycle()
                    HistoryScreen(history, auth.account == null, open, vm::remove, vm::reload, vm::selectPage)
                }
                composable(Screen.Community.name) {
                    if (account?.verified == true && BuildConfig.FIRESTORE_ENABLED) CommunityScreen(account.uid)
                    else if (!auth.configured || !BuildConfig.FIRESTORE_ENABLED) OfflineFeature(go, "Tra cứu và báo cáo cộng đồng")
                    else Page {
                        Hint(if (account?.verified == true) "Dịch vụ cộng đồng chưa được bật trên bản này." else "Cần xác minh email để tra cứu hoặc gửi báo cáo.")
                        PrimaryButton("Tài khoản") { go(Screen.Account) }
                    }
                }
                composable(Screen.Qr.name) {
                    QrScreen(incomingImage?.uri.takeIf { routeState.value == Screen.Qr }, onSharedHandled) { text, isUrl ->
                        if (vm.prepareDraft(text, isUrl, fromQr = true)) {
                            go(if (isUrl) Screen.Url else Screen.Message)
                        } else vm.warning = "Nội dung QR không hợp lệ."
                    }
                }
                composable(Screen.Practice.name) { PracticeScreen() }
                composable(Screen.Bill.name) { entry ->
                    val ocr: BillOcrViewModel = viewModel(viewModelStoreOwner = entry)
                    val image = incomingImage.takeIf { routeState.value == Screen.Bill }
                    LaunchedEffect(image) {
                        if (image != null) {
                            ocr.expected = ""
                            ocr.read(image.uri)
                            onSharedHandled()
                        }
                    }
                    BillScreen(ocr = ocr, onCompare = { expected, actual ->
                        vm.checkBill(expected, actual)
                        go(Screen.Result)
                    })
                }
                listOf(Screen.Account, Screen.Login, Screen.Register, Screen.Verify, Screen.Reset).forEach { screen ->
                    composable(screen.name) { AuthScreen(screen, auth, go) }
                }
            }
        }
    }
}

@Composable
private fun OfflineFeature(go: (Screen) -> Unit, title: String) {
    Page {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Hint(if (BuildConfig.GUEST_ONLY)
            "Tính năng này cần bản có kết nối và tài khoản đã xác minh. Bản Khách chỉ xử lý dữ liệu trên thiết bị."
        else "Dịch vụ hiện không khả dụng. Bạn vẫn có thể kiểm tra nội dung trên thiết bị.")
        PrimaryButton("Kiểm tra tin nhắn") { go(Screen.Message) }
        OutlinedButton({ go(Screen.Url) }, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text("Kiểm tra URL")
        }
    }
}
