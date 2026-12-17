package com.veda.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.veda.shared.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen(tick: Int) {
    val ctx = LocalContext.current
    val db = remember { StatsDb(ctx) }
    var period by remember { mutableIntStateOf(0) }
    val days = if (period == 0) 7 else 30
    val since = dayStarts(days).first()

    val attempts = remember(tick, days) { db.attemptsPerDay(days) }
    val focus = remember(tick, days) { db.focusMinutesPerDay(days) }
    val perHour = remember(tick, days) { db.attemptsPerHour(since) }
    val top = remember(tick, days) { db.topApps(since).take(5) }

    val total = attempts.sum()
    val focusTotal = focus.sum()
    val average = "%.1f".format(Locale.getDefault(), total.toFloat() / days)
    val labels = remember(days) {
        val f = SimpleDateFormat(if (days == 7) "EEEEE" else "d", Locale.getDefault())
        dayStarts(days).map { f.format(Date(it)) }
    }
    val hourLabels = remember { (0..23).map { "$it" } }
    val critical = if (total == 0) null else perHour.indices.maxBy { perHour[it] }.let { "Hacia las ${fmtClock(it * 60)}" }
    val every = if (days == 7) 1 else 5
    val colW = if (days == 7) 18.dp else 6.dp

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(2.dp))
        Text("Estadísticas", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(start = 4.dp))
        FkSegmented(listOf("7 días", "30 días"), period, { period = it })

        FkPanel {
            Row(Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                StatBlock(fmtMinutes(focusTotal), "En foco", Modifier.weight(1.25f))
                Box(Modifier.padding(horizontal = 14.dp).width(1.dp).fillMaxHeight().background(Fk.Border))
                StatBlock("$total", "Intentos", Modifier.weight(1f))
                Box(Modifier.padding(horizontal = 14.dp).width(1.dp).fillMaxHeight().background(Fk.Border))
                StatBlock(average, "Por día", Modifier.weight(1f))
            }
        }

        FkDataPanel("Intentos bloqueados por día") {
            if (total == 0) EmptyNote("Sin intentos en este periodo.")
            else FkColumnChart(attempts, labels, labelEvery = every, columnWidth = colW)
        }
        FkDataPanel("Minutos en foco por día") {
            if (focusTotal == 0) EmptyNote("Aún no has hecho sesiones de foco. Empieza una desde Inicio.")
            else FkColumnChart(focus, labels, labelEvery = every, columnWidth = colW)
        }
        FkDataPanel("¿A qué hora te cuesta más?", subtitle = critical) {
            if (total == 0) EmptyNote("Aparecerá cuando haya intentos.")
            else FkColumnChart(perHour.toList(), hourLabels, labelEvery = 6, columnWidth = 10.dp, highlightLast = false)
        }
        FkDataPanel("Apps que más intentas abrir") {
            if (top.isEmpty()) EmptyNote("Sin intentos en este periodo.")
            else {
                val max = top.first().count.toFloat()
                top.forEach { RankedBarRow(it.pkg, appLabel(ctx, it.pkg), it.count, it.count / max) }
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun EmptyNote(text: String) =
    Text(text, style = MaterialTheme.typography.bodyMedium, color = Fk.TextSoft)
