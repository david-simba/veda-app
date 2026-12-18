package com.veda.app

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Accessibility
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.veda.shared.*

@Composable
fun SettingsScreen(serviceOn: Boolean, onStatsCleared: () -> Unit) {
    val ctx = LocalContext.current
    var goHome by remember { mutableStateOf(Prefs.goHomeOnBlock(ctx)) }
    var showAttempts by remember { mutableStateOf(Prefs.showAttempts(ctx)) }
    var confirmClear by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Spacer(Modifier.height(2.dp))
        Text("Ajustes", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(start = 4.dp))

        FkSection("Permisos") {
            FkNavRow(
                "Accesibilidad", if (serviceOn) "Activado" else if (isServiceEnabled(ctx)) "Detenido. Apágalo y vuelve a encenderlo"
                else "Desactivado. Necesario para bloquear apps",
                Icons.Outlined.Accessibility,
            ) { ctx.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
            FkDivider()
            FkNavRow("Notificaciones", "Gestionar en los ajustes del sistema", Icons.Outlined.Notifications) {
                ctx.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName))
            }
        }

        FkSection("Horario") { ScheduleEditor() }

        FkSection("Preferencias") {
            FkSwitchRow("Volver al inicio al bloquear", goHome, { goHome = it; Prefs.setGoHomeOnBlock(ctx, it) },
                subtitle = "Te lleva a la pantalla de inicio del celular")
            FkDivider()
            FkSwitchRow("Mostrar intentos de hoy", showAttempts, { showAttempts = it; Prefs.setShowAttempts(ctx, it) },
                subtitle = "En la pantalla de bloqueo")
        }

        FkSection("Datos") {
            FkRow("Borrar estadísticas", subtitle = "Elimina intentos y sesiones de foco", icon = Icons.Outlined.Delete, onClick = { confirmClear = true })
        }

        Column(Modifier.padding(horizontal = 6.dp)) {
            Text(
                "Todo se guarda solo en este dispositivo. Veda no usa cuentas, anuncios ni servidores.",
                style = MaterialTheme.typography.bodyMedium, color = Fk.TextSoft
            )
            Spacer(Modifier.height(8.dp))
            Text("Versión 0.1.0", style = MaterialTheme.typography.labelSmall, color = Fk.TextSoft)
        }
        Spacer(Modifier.height(6.dp))
    }

    if (confirmClear) AlertDialog(
        onDismissRequest = { confirmClear = false },
        containerColor = Fk.Surface2, titleContentColor = Fk.Text, textContentColor = Fk.TextSoft,
        title = { Text("¿Borrar estadísticas?") },
        text = { Text("Se eliminarán todos los intentos y sesiones de foco. No se puede deshacer.") },
        confirmButton = { FkTextButton("Borrar", { StatsDb(ctx).clearAll(); confirmClear = false; onStatsCleared() }, color = Fk.Danger) },
        dismissButton = { FkTextButton("Cancelar", { confirmClear = false }, color = Fk.TextSoft) },
    )
}
