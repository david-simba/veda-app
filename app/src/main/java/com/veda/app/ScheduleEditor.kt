@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.veda.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.veda.shared.*

// Calendar.DAY_OF_WEEK: 1 = domingo … 7 = sábado. Se muestran de lunes a domingo.
private val Days = listOf(2 to "L", 3 to "M", 4 to "X", 5 to "J", 6 to "V", 7 to "S", 1 to "D")

/** Editor del horario de bloqueo. Se usa en Inicio (hoja inferior) y en Ajustes. */
@Composable
fun ScheduleEditor(onChanged: () -> Unit = {}) {
    val ctx = LocalContext.current
    var schedOn by remember { mutableStateOf(Prefs.scheduleEnabled(ctx)) }
    var start by remember { mutableIntStateOf(Prefs.scheduleStart(ctx)) }
    var end by remember { mutableIntStateOf(Prefs.scheduleEnd(ctx)) }
    var days by remember { mutableIntStateOf(Prefs.scheduleDays(ctx)) }
    var picking by remember { mutableStateOf<String?>(null) } // "start" | "end"

    FkSwitchRow(
        "Bloquear solo en horario", schedOn,
        { schedOn = it; Prefs.setScheduleEnabled(ctx, it); onChanged() },
        subtitle = if (schedOn) "Fuera del horario no se bloquea nada" else "Ahora bloquea a todas horas",
    )
    if (schedOn) {
        FkDivider()
        FkRow("Desde", onClick = { picking = "start" }) { Text(fmtClock(start), style = MaterialTheme.typography.titleMedium, color = Fk.Accent) }
        FkDivider()
        FkRow("Hasta", onClick = { picking = "end" }) { Text(fmtClock(end), style = MaterialTheme.typography.titleMedium, color = Fk.Accent) }
        FkDivider()
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Days.forEach { (dow, label) ->
                val bit = 1 shl (dow - 1)
                FkChip(label, days and bit != 0, {
                    val next = days xor bit
                    if (next != 0) { days = next; Prefs.setScheduleDays(ctx, next); onChanged() } // al menos un día
                }, Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    picking?.let { which ->
        val initial = if (which == "start") start else end
        val st = rememberTimePickerState(initial / 60, initial % 60, is24Hour = true)
        AlertDialog(
            onDismissRequest = { picking = null },
            containerColor = Fk.Surface2,
            text = {
                TimePicker(
                    st,
                    colors = TimePickerDefaults.colors(
                        selectorColor = Fk.Accent, clockDialSelectedContentColor = Fk.Bg,
                        timeSelectorSelectedContainerColor = Fk.Accent.copy(alpha = 0.16f),
                        timeSelectorSelectedContentColor = Fk.Accent,
                        timeSelectorUnselectedContainerColor = Fk.Surface,
                    )
                )
            },
            confirmButton = {
                FkTextButton("Aceptar", {
                    val m = st.hour * 60 + st.minute
                    if (which == "start") start = m else end = m
                    Prefs.setSchedule(ctx, start, end)
                    picking = null
                    onChanged()
                })
            },
            dismissButton = { FkTextButton("Cancelar", { picking = null }, color = Fk.TextSoft) },
        )
    }
}

/** Hoja inferior con el editor de horario, para abrirla desde Inicio. */
@Composable
fun ScheduleSheet(onDismiss: () -> Unit, onChanged: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), // evita que el contenido quede cortado
        containerColor = Fk.Surface,
        contentColor = Fk.Text,
        dragHandle = { BottomSheetDefaults.DragHandle(color = Fk.Border2) },
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).navigationBarsPadding()) {
            Text("Horario de bloqueo", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                "Elige cuándo se bloquean tus apps. Las sesiones de foco ignoran el horario.",
                style = MaterialTheme.typography.bodyMedium, color = Fk.TextSoft
            )
            Spacer(Modifier.height(12.dp))
            ScheduleEditor(onChanged)
            Spacer(Modifier.height(12.dp))
            FkPrimaryButton("Listo", onDismiss, Modifier.fillMaxWidth())
            Spacer(Modifier.height(20.dp))
        }
    }
}
