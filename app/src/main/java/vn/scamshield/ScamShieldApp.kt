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
import vn.scamshield.domain.ScanInput
import vn.scamshield.domain.ScanType
import vn.scamshield.feature.practice.PracticeScreen
import vn.scamshield.feature.qr.QrScreen
import vn.scamshield.feature.bill.BillScreen
import vn.scamshield.feature.auth.*
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange

@Composable
fun ScamShieldApp(
    shared: ScanInput? = null,
    onSharedHandled: () -> Unit = {},
    auth: AuthViewModel = viewModel()
) {
    val owner = auth.account?.uid?.let { "user:$it" } ?: "guest"
    val context = LocalContext.current.applicationContext
    val vm: ScanViewModel = viewModel(key = owner) {
        ScanViewModel(RoomHistory(HistoryDatabase.get(context).scans(), owner))
    }
    key(owner) { ProfileApp(auth, vm, shared, onSharedHandled) }
}

@Composable
private fun ProfileApp(auth: AuthViewModel, vm: ScanViewModel, shared: ScanInput?, onSharedHandled: () -> Unit) {
    val history by vm.history.collectAsStateWithLifecycle()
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
    LaunchedEffect(shared, auth.target) {
        if (shared != null && auth.target == null) {
            val isUrl = shared.type == ScanType.URL
            vm.edit(TextFieldValue(shared.text, TextRange(shared.text.length)), isUrl, fromQr = false)
            nav.navigate(if (isUrl) Screen.Url.name else Screen.Message.name) {
                popUpTo(Screen.Home.name)
                launchSingleTop = true
            }
            onSharedHandled()
        }
    }
    val open: (ScanResult) -> Unit = {
        vm.selected = it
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
                composable(Screen.Home.name) { HomeScreen(history.rows.firstOrNull(), go, open, auth.account != null) }
                composable(Screen.Message.name) { InputScreen(vm, false) { go(Screen.Result) } }
                composable(Screen.Url.name) { InputScreen(vm, true) { go(Screen.Result) } }
                composable(Screen.Result.name) { ResultScreen(vm.selected, go) }
                composable(Screen.History.name) {
                    HistoryScreen(history, auth.account == null, open, vm::remove, vm::reload)
                }
                composable(Screen.Community.name) {
                    Page {
                        if (auth.account?.verified == true) Hint("Đã xác minh email. Tra cứu và gửi báo cáo đang chờ tích hợp Firestore.")
                        else {
                            Hint("Cần xác minh email để tra cứu hoặc gửi báo cáo.")
                            PrimaryButton("Tài khoản") { go(Screen.Account) }
                        }
                    }
                }
                composable(Screen.Qr.name) {
                    QrScreen { text, isUrl ->
                        val draft = TextFieldValue(text, TextRange(text.length))
                        vm.edit(draft, isUrl, fromQr = true)
                        go(if (isUrl) Screen.Url else Screen.Message)
                    }
                }
                composable(Screen.Practice.name) { PracticeScreen() }
                composable(Screen.Bill.name) {
                    BillScreen(onCompare = { expected, actual ->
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
