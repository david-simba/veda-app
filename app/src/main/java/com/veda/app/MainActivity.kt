package com.veda.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.veda.shared.*

private val Tabs = listOf(
    NavItem("Inicio", Icons.Outlined.Home, Icons.Filled.Home),
    NavItem("Estadísticas", Icons.Outlined.BarChart, Icons.Filled.BarChart),
    NavItem("Apps", Icons.Outlined.Apps, Icons.Filled.Apps),
    NavItem("Ajustes", Icons.Outlined.Settings, Icons.Filled.Settings),
)

class MainActivity : ComponentActivity() {
    private var resumeTick by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent { VedaTheme { AppRoot(resumeTick) } }
        ServiceWatchdog.schedule(this)
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 0)
    }

    override fun onResume() { super.onResume(); resumeTick++; FocusNotification.sync(this) }
}

@Composable
private fun AppRoot(tick: Int) {
    val ctx = LocalContext.current
    val db = remember { StatsDb(ctx) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var picking by remember { mutableStateOf(false) }
    var protectedApps by remember { mutableStateOf(Prefs.protectedApps(ctx)) }
    var disabled by remember { mutableStateOf(Prefs.disabledApps(ctx)) }
    var enabled by remember { mutableStateOf(Prefs.enabled(ctx)) }
    var focusUntil by remember { mutableLongStateOf(Prefs.focusUntil(ctx)) }
    var dataVersion by remember { mutableIntStateOf(0) } // fuerza recarga tras borrar datos
    val serviceOn = remember(tick) { isServiceRunning(ctx) }

    BackHandler(picking) { picking = false }
    BackHandler(!picking && tab != 0) { tab = 0 }

    if (picking) {
        AppPicker(protectedApps, onChange = { protectedApps = it; Prefs.setProtectedApps(ctx, it) }, onDone = { picking = false })
        return
    }

    val t = tick + dataVersion
    // El resplandor de la mascota cubre toda la pantalla (también tras la barra de estado) para que no se corte.
    Column(Modifier.fillMaxSize().background(Fk.Bg).then(if (tab == 0) Modifier.fkGlow(0.85f, 0.11f, 330.dp) else Modifier).statusBarsPadding()) {
        Box(Modifier.weight(1f)) {
            when (tab) {
                0 -> HomeScreen(
                    protectedCount = protectedApps.size, enabled = enabled, serviceOn = serviceOn, focusUntil = focusUntil, tick = t,
                    onToggleEnabled = { enabled = it; Prefs.setEnabled(ctx, it) },
                    onStartFocus = { min ->
                        val now = System.currentTimeMillis()
                        val until = now + min * 60_000L
                        Prefs.setFocus(ctx, now, until); db.startSession(now, until); focusUntil = until
                        FocusNotification.sync(ctx)
                    },
                    onEndFocus = { db.endSession(); Prefs.setFocus(ctx, 0, 0); focusUntil = 0; FocusNotification.sync(ctx) },
                    onOpenApps = { tab = 2 }, onOpenSettings = { tab = 3 },
                )
                1 -> StatsScreen(t)
                2 -> AppsScreen(
                    protectedApps, disabled, t,
                    onToggleApp = { pkg, on ->
                        disabled = if (on) disabled - pkg else disabled + pkg
                        Prefs.setDisabledApps(ctx, disabled)
                    },
                    onAdd = { picking = true },
                )
                else -> SettingsScreen(serviceOn, onStatsCleared = { dataVersion++ })
            }
        }
        FkBottomBar(Tabs, tab, { tab = it })
    }
}
