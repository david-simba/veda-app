package com.veda.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.veda.shared.*
import kotlinx.coroutines.delay

class BlockActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        val pkg = intent.getStringExtra("pkg").orEmpty()
        val today = if (Prefs.showAttempts(this)) StatsDb(this).total(startOfToday()) else null
        val focusLeftMin = ((Prefs.focusUntil(this) - System.currentTimeMillis()) / 60_000).toInt()
            .takeIf { Protection.focusActive(this) }?.plus(1)
        val animate = Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = goHome()
        })
        setContent {
            VedaTheme {
                BlockScreen(
                    pkg, appLabel(this, pkg), today, focusLeftMin, animate,
                    onHome = ::goHome,
                    onOpenApp = {
                        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        finish()
                    },
                )
            }
        }
    }

    private fun goHome() {
        startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        finish()
    }
}

@Composable
private fun BlockScreen(
    pkg: String, appName: String, attemptsToday: Int?, focusLeftMin: Int?, animate: Boolean,
    onHome: () -> Unit, onOpenApp: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().background(Fk.Bg).systemBarsPadding().padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        Padlock(animate)
        Spacer(Modifier.height(36.dp))
        Text("Esto puede esperar.", style = MaterialTheme.typography.headlineMedium, color = Fk.Text, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIcon(pkg, 24)
            Spacer(Modifier.width(10.dp))
            Text("$appName está bloqueada", style = MaterialTheme.typography.bodyLarge, color = Fk.TextSoft)
        }
        if (focusLeftMin != null || attemptsToday != null) {
            Spacer(Modifier.height(24.dp))
            if (focusLeftMin != null) StatusPill("Foco activo, quedan ${fmtMinutes(focusLeftMin)}", active = true)
            if (focusLeftMin != null && attemptsToday != null) Spacer(Modifier.height(12.dp))
            if (attemptsToday != null) Text(
                "Hoy te has frenado ${plural(attemptsToday, "vez", "veces")}",
                style = MaterialTheme.typography.bodyMedium, color = Fk.TextSoft
            )
        }
        Spacer(Modifier.weight(1f))
        FkPrimaryButton("Volver al inicio", onHome, Modifier.fillMaxWidth())
        Spacer(Modifier.height(4.dp))
        FkTextButton("Abrir Veda", onOpenApp, color = Fk.TextSoft)
    }
}

/** Candado de contorno que se cierra con un rebote al aparecer. Sin animaciones del sistema, aparece cerrado. */
@Composable
private fun Padlock(animate: Boolean) {
    val progress = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (animate) {
            delay(250)
            progress.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow))
        }
    }
    Canvas(Modifier.size(96.dp, 116.dp)) {
        val w = size.width
        val sw = w * 0.07f
        val bodyTop = size.height * 0.44f
        val r = w * 0.26f
        val lift = (1f - progress.value) * size.height * 0.14f
        val cy = bodyTop - r * 0.6f - lift
        val leg = r * 0.6f
        // aro
        drawArc(Fk.Accent, 180f, 180f, false, Offset(w / 2 - r, cy - r), Size(2 * r, 2 * r), style = Stroke(sw, cap = StrokeCap.Round))
        drawLine(Fk.Accent, Offset(w / 2 - r, cy), Offset(w / 2 - r, cy + leg), sw, StrokeCap.Round)
        drawLine(Fk.Accent, Offset(w / 2 + r, cy), Offset(w / 2 + r, cy + leg), sw, StrokeCap.Round)
        // cuerpo
        drawRoundRect(
            Fk.Accent, Offset(sw / 2, bodyTop + sw / 2), Size(w - sw, size.height - bodyTop - sw),
            CornerRadius(w * 0.14f), style = Stroke(sw)
        )
        // ojo de la cerradura
        val kc = Offset(w / 2, bodyTop + (size.height - bodyTop) * 0.42f)
        drawCircle(Fk.Accent, w * 0.07f, kc)
        drawLine(Fk.Accent, Offset(kc.x, kc.y), Offset(kc.x, kc.y + w * 0.14f), sw * 0.9f, StrokeCap.Round)
    }
}
