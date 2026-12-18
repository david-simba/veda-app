package com.veda.app

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veda.shared.*
import kotlinx.coroutines.delay
import java.util.Calendar

private val FocusOptions = listOf(15, 25, 45, 60)

private val Tips = listOf(
    "Pequeños hábitos, grandes cambios.",
    "Cada intento que frenas es una decisión a tu favor.",
    "Empieza con 15 minutos. Lo difícil es arrancar.",
    "Si te cuesta a cierta hora, prográmala en tu horario.",
)

@Composable
fun HomeScreen(
    protectedCount: Int, enabled: Boolean, serviceOn: Boolean, focusUntil: Long, tick: Int,
    onToggleEnabled: (Boolean) -> Unit, onStartFocus: (Int) -> Unit, onEndFocus: () -> Unit,
    onOpenApps: () -> Unit, onOpenSettings: () -> Unit,
) {
    val ctx = LocalContext.current
    val db = remember { StatsDb(ctx) }
    val today = remember(tick, focusUntil) { db.total(startOfToday()) }
    val yesterday = remember(tick) { db.total(startOfToday() - DAY_MS, startOfToday()) }

    // Reloj de la sesión de foco
    var now by remember(focusUntil) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(focusUntil) {
        while (focusUntil > 0) {
            now = System.currentTimeMillis()
            if (now >= focusUntil) { onEndFocus(); break }
            delay(1000)
        }
    }
    val focusActive = focusUntil > now
    var minutes by remember { mutableIntStateOf(25) }

    var schedTick by remember { mutableIntStateOf(0) }
    var showSchedule by remember { mutableStateOf(false) }
    val schedule = remember(schedTick) { if (Prefs.scheduleEnabled(ctx)) scheduleSummary(ctx) else "Sin horario definido" }
    val protectionOn = serviceOn && Protection.active(ctx)
    val statusLabel = when {
        !serviceOn -> if (isServiceEnabled(ctx)) "Servicio detenido" else "Sin permiso"
        focusActive -> "En foco"
        protectionOn -> "Protección activa"
        else -> "Protección en pausa"
    }
    val tip = remember { Tips[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % Tips.size] }

    // El anillo muestra cuánto del total de ayer llevas hoy (lleno = igualaste o superaste ayer).
    val ring = when {
        yesterday == 0 -> if (today > 0) 1f else 0f
        else -> (today.toFloat() / yesterday).coerceAtMost(1f)
    }
    val delta = when {
        today == 0 && yesterday == 0 -> "Sin intentos desde ayer"
        today < yesterday -> "${yesterday - today} menos que ayer"
        today > yesterday -> "${today - yesterday} más que ayer"
        else -> "Igual que ayer"
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        // Cabecera: marca, lema, estado y mascota con resplandor
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(start = 4.dp)) {
                Text("Veda", style = MaterialTheme.typography.displayMedium.copy(fontSize = 46.sp, lineHeight = 52.sp))
                Text("Enfócate. Sin distracciones.", style = MaterialTheme.typography.bodyMedium, color = Fk.TextSoft)
                Spacer(Modifier.height(16.dp))
                StatusPill(statusLabel, active = protectionOn)
            }
            FkMascot(150.dp)
        }

        if (!serviceOn) {
            Spacer(Modifier.height(16.dp))
            val stopped = isServiceEnabled(ctx)
            Notice(
                if (stopped) "Veda dejó de funcionar" else "Activa el permiso de accesibilidad",
                if (stopped) "El sistema detuvo el servicio. Apaga y vuelve a encender Veda en Accesibilidad."
                else "Veda lo usa solo para saber qué app abres. No lee tu pantalla ni envía nada fuera del celular.",
                "Abrir ajustes",
            ) { ctx.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }

        Spacer(Modifier.height(20.dp))
        FkPanel {
            Row(Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                FkRing(ring, Modifier.size(146.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$today", style = MaterialTheme.typography.displayMedium.copy(fontSize = 46.sp, lineHeight = 48.sp))
                        Text("intentos\nbloqueados", style = MaterialTheme.typography.labelSmall, color = Fk.TextSoft, textAlign = TextAlign.Center)
                    }
                }
                Box(Modifier.padding(horizontal = 16.dp).width(1.dp).fillMaxHeight().background(Fk.Border))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CalendarToday, null, tint = Fk.TextSoft, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(delta, style = MaterialTheme.typography.labelSmall, color = Fk.TextSoft, modifier = Modifier.weight(1f, fill = false))
                        if (today != yesterday) {
                            Icon(
                                if (today > yesterday) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown, null,
                                tint = if (today > yesterday) Fk.TextSoft else Fk.Accent, modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Text("Sesión de foco", style = MaterialTheme.typography.bodyMedium, color = Fk.TextSoft)
                    if (focusActive) {
                        val left = (focusUntil - now).coerceAtLeast(0)
                        Text(
                            "%02d:%02d".format(left / 60_000, (left / 1000) % 60),
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 38.sp, lineHeight = 44.sp)
                        )
                    } else {
                        Text("Inactiva", style = MaterialTheme.typography.headlineSmall)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            if (focusActive) {
                val left = (focusUntil - now).coerceAtLeast(0)
                val total = (focusUntil - Prefs.focusStart(ctx)).coerceAtLeast(1)
                FkProgress(1f - left.toFloat() / total)
                Spacer(Modifier.height(18.dp))
                FkSecondaryButton("Terminar sesión", onEndFocus, Modifier.fillMaxWidth(), icon = Icons.Filled.Stop)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FocusOptions.forEach { m -> FkChip("$m min", minutes == m, { minutes = m }, Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(14.dp))
                if (protectedCount == 0) FkPrimaryButton("Elegir apps para empezar", onOpenApps, Modifier.fillMaxWidth())
                else FkPrimaryButton("Iniciar foco de $minutes min", { onStartFocus(minutes) }, Modifier.fillMaxWidth())
            }
        }

        Spacer(Modifier.height(14.dp))
        FkCardSwitchRow(
            "Protección", when {
                !enabled -> "En pausa"
                Prefs.scheduleEnabled(ctx) && schedTick >= 0 -> "Bloqueando según tu horario"
                else -> "Bloqueando tus apps protegidas"
            },
            Icons.Filled.Security, enabled, onToggleEnabled,
        )
        Spacer(Modifier.height(12.dp))
        FkCardNavRow("Horario", schedule, Icons.Outlined.Schedule) { showSchedule = true }
        Spacer(Modifier.height(12.dp))
        FkCardNavRow("Apps protegidas", plural(protectedCount, "app", "apps"), Icons.Outlined.GridView, onOpenApps)
        Spacer(Modifier.height(16.dp))
        FkTipCard(tip)
        Spacer(Modifier.height(12.dp))
    }

    if (showSchedule) ScheduleSheet(onDismiss = { showSchedule = false }, onChanged = { schedTick++ })
}
