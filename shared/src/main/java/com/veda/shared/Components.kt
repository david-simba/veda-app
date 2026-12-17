package com.veda.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap

private val ButtonShape = RoundedCornerShape(14.dp)

// ───────── Botones ─────────

@Composable
fun FkPrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick, enabled = enabled, shape = ButtonShape,
        modifier = modifier.heightIn(min = 52.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Fk.Accent, contentColor = Fk.Bg,
            disabledContainerColor = Fk.Surface2, disabledContentColor = Fk.TextSoft
        )
    ) { Text(text, style = MaterialTheme.typography.titleMedium) }
}

@Composable
fun FkSecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    OutlinedButton(
        onClick = onClick, shape = RoundedCornerShape(26.dp), border = BorderStroke(1.dp, Fk.Border2),
        modifier = modifier.heightIn(min = 52.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Fk.Text)
    ) {
        if (icon != null) { Icon(icon, null, tint = Fk.TextSoft, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(12.dp)) }
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun FkTextButton(text: String, onClick: () -> Unit, color: Color = Fk.Accent) {
    TextButton(onClick = onClick, modifier = Modifier.heightIn(min = 48.dp)) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = color)
    }
}

// ───────── Estructura ─────────

@Composable
fun FkDivider(modifier: Modifier = Modifier) = HorizontalDivider(modifier, thickness = 1.dp, color = Fk.Border)

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier, style = MaterialTheme.typography.labelLarge, color = Fk.TextSoft)

@Composable
fun StatusPill(text: String, active: Boolean) {
    Row(
        Modifier.clip(CircleShape).border(1.dp, if (active) Fk.AccentMuted else Fk.Border2, CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(if (active) Fk.Accent else Fk.TextSoft))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.labelSmall, color = if (active) Fk.Text else Fk.TextSoft)
    }
}

/** Aviso que pide una acción. Único contenedor con superficie en la pantalla. */
@Composable
fun Notice(title: String, body: String, actionLabel: String, onAction: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Fk.Surface)
            .border(1.dp, Fk.AccentMuted, RoundedCornerShape(16.dp)).padding(16.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = Fk.TextSoft)
        Spacer(Modifier.height(12.dp))
        FkPrimaryButton(actionLabel, onAction)
    }
}

// ───────── Filas y controles ─────────

@Composable
fun FkSwitch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?) {
    Switch(
        checked = checked, onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Fk.Text, checkedTrackColor = Fk.Accent, checkedBorderColor = Fk.Accent,
            uncheckedThumbColor = Fk.TextSoft, uncheckedTrackColor = Fk.Surface2, uncheckedBorderColor = Fk.Border2
        )
    )
}

@Composable
fun FkCheck(checked: Boolean) {
    Box(
        Modifier.size(24.dp).clip(CircleShape)
            .background(if (checked) Fk.Accent else Color.Transparent)
            .border(1.5.dp, if (checked) Fk.Accent else Fk.Border2, CircleShape),
        contentAlignment = Alignment.Center
    ) { if (checked) Icon(Icons.Outlined.Check, null, tint = Fk.Bg, modifier = Modifier.size(16.dp)) }
}

/** Fila simple, sin contenedor: ícono opcional, título, subtítulo y control al final. */
@Composable
fun FkRow(
    title: String, modifier: Modifier = Modifier, subtitle: String? = null, icon: ImageVector? = null,
    onClick: (() -> Unit)? = null, trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .heightIn(min = 64.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) { Icon(icon, null, tint = Fk.TextSoft, modifier = Modifier.size(22.dp)); Spacer(Modifier.width(16.dp)) }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Fk.TextSoft)
        }
        trailing()
    }
}

@Composable
fun FkNavRow(title: String, subtitle: String? = null, icon: ImageVector? = null, onClick: () -> Unit) =
    FkRow(title, subtitle = subtitle, icon = icon, onClick = onClick) {
        Icon(Icons.Outlined.ChevronRight, null, tint = Fk.TextSoft)
    }

@Composable
fun FkSwitchRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit, subtitle: String? = null, icon: ImageVector? = null) =
    FkRow(title, Modifier.toggleable(value = checked, role = Role.Switch, onValueChange = onChange), subtitle, icon) {
        FkSwitch(checked, null)
    }

@Composable
fun FkChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.heightIn(min = 44.dp).clip(RoundedCornerShape(12.dp))
            .background(if (selected) Fk.Accent.copy(alpha = 0.14f) else Color.Transparent)
            .border(1.dp, if (selected) Fk.Accent else Fk.Border2, RoundedCornerShape(12.dp))
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) { Text(text, style = MaterialTheme.typography.labelLarge, color = if (selected) Fk.Accent else Fk.Text, textAlign = TextAlign.Center) }
}

/** Selector segmentado (periodos). */
@Composable
fun FkSegmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().height(44.dp).clip(RoundedCornerShape(12.dp)).background(Fk.Surface).padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            Box(
                Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(9.dp))
                    .background(if (on) Fk.Surface2 else Color.Transparent)
                    .selectable(selected = on, role = Role.Tab, onClick = { onSelect(i) }),
                contentAlignment = Alignment.Center
            ) { Text(label, style = MaterialTheme.typography.labelLarge, color = if (on) Fk.Text else Fk.TextSoft) }
        }
    }
}

// ───────── Datos ─────────

@Composable
fun StatBlock(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(value, style = MaterialTheme.typography.headlineSmall)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Fk.TextSoft)
    }
}

@Composable
fun FkProgress(fraction: Float, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(Fk.Surface2)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxHeight().clip(CircleShape).background(Fk.Accent))
    }
}

@Composable
fun AppIcon(pkg: String, size: Int = 40) {
    val ctx = LocalContext.current
    val bmp = remember(pkg) {
        runCatching { ctx.packageManager.getApplicationIcon(pkg).toBitmap(128, 128).asImageBitmap() }.getOrNull()
    }
    val shape = RoundedCornerShape((size * 0.25f).dp)
    if (bmp != null) Image(bmp, contentDescription = null, modifier = Modifier.size(size.dp).clip(shape))
    else Box(Modifier.size(size.dp).clip(shape).background(Fk.Surface2))
}

/** Fila con ícono de app. */
@Composable
fun AppRow(pkg: String, title: String, subtitle: String? = null, onClick: (() -> Unit)? = null, trailing: @Composable () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .heightIn(min = 68.dp).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIcon(pkg, 42)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Fk.TextSoft)
        }
        trailing()
    }
}

/** Ranking: ícono, nombre, valor y barra proporcional. */
@Composable
fun RankedBarRow(pkg: String, label: String, value: Int, fraction: Float) {
    Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        AppIcon(pkg, 36)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row {
                Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, maxLines = 1)
                Text("$value", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(8.dp))
            FkProgress(fraction.coerceAtLeast(0.03f))
        }
    }
}

// ───────── Navegación ─────────

data class NavItem(val label: String, val icon: ImageVector, val selectedIcon: ImageVector = icon)

/** Barra de navegación flotante, con borde fino y una línea verde bajo la pestaña activa. */
@Composable
fun FkBottomBar(items: List<NavItem>, selected: Int, onSelect: (Int) -> Unit) {
    val shape = RoundedCornerShape(28.dp)
    Box(Modifier.fillMaxWidth().background(Fk.Bg).navigationBarsPadding().padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 8.dp)) {
        Row(
            Modifier.fillMaxWidth().height(72.dp).clip(shape)
                .background(Brush.verticalGradient(listOf(Fk.Surface, Fk.PanelBottom)))
                .border(1.dp, Fk.Border, shape)
        ) {
            items.forEachIndexed { i, item ->
                val on = i == selected
                val tint = if (on) Fk.Accent else Fk.TextSoft
                Box(
                    Modifier.weight(1f).fillMaxHeight().selectable(selected = on, role = Role.Tab, onClick = { onSelect(i) }),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(if (on) item.selectedIcon else item.icon, null, tint = tint, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.height(3.dp))
                        Text(item.label, style = MaterialTheme.typography.labelSmall, color = tint)
                    }
                    if (on) Box(
                        Modifier.align(Alignment.BottomCenter).width(40.dp).height(3.dp)
                            .background(Fk.Accent, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                    )
                }
            }
        }
    }
}

// ───────── Tarjetas ─────────

/** Tarjeta con degradado sutil y borde fino. */
@Composable
fun FkPanel(
    modifier: Modifier = Modifier, padding: Dp = 20.dp, onClick: (() -> Unit)? = null, role: Role? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier.fillMaxWidth().clip(shape)
            .background(Brush.verticalGradient(listOf(Fk.Surface, Fk.PanelBottom)))
            .border(1.dp, Fk.Border, shape)
            .then(if (onClick != null) Modifier.clickable(role = role, onClick = onClick) else Modifier)
            .padding(padding),
        content = content
    )
}

/** Sección: una etiqueta y una tarjeta que agrupa varias filas. */
@Composable
fun FkSection(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier) {
        SectionLabel(title, Modifier.padding(start = 6.dp, bottom = 8.dp))
        FkPanel(padding = 0.dp) { Column(Modifier.padding(horizontal = 20.dp, vertical = 6.dp), content = content) }
    }
}

/** Tarjeta con título para gráficas y listas de datos. */
@Composable
fun FkDataPanel(title: String, subtitle: String? = null, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    FkPanel(modifier) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Fk.TextSoft)
        Spacer(Modifier.height(16.dp))
        content()
    }
}

/** Fila-tarjeta: ícono grande, título, subtítulo y control al final. */
@Composable
fun FkCardRow(
    title: String, subtitle: String, icon: ImageVector, modifier: Modifier = Modifier,
    iconTint: Color = Fk.TextSoft, onClick: (() -> Unit)? = null, role: Role? = null, trailing: @Composable () -> Unit = {},
) {
    FkPanel(modifier, padding = 0.dp, onClick = onClick, role = role) {
        Row(Modifier.heightIn(min = 78.dp).padding(horizontal = 22.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(22.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Fk.TextSoft)
            }
            trailing()
        }
    }
}

@Composable
fun FkCardNavRow(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) =
    FkCardRow(title, subtitle, icon, onClick = onClick) { Icon(Icons.Outlined.ChevronRight, null, tint = Fk.TextSoft) }

@Composable
fun FkCardSwitchRow(title: String, subtitle: String, icon: ImageVector, checked: Boolean, onChange: (Boolean) -> Unit, iconTint: Color = Fk.Accent) =
    FkCardRow(title, subtitle, icon, iconTint = iconTint, onClick = { onChange(!checked) }, role = Role.Switch) { FkSwitch(checked, null) }

/** Consejo con una curva verde decorativa a la derecha. */
@Composable
fun FkTipCard(text: String) {
    FkPanel(padding = 0.dp) {
        Box(Modifier.fillMaxWidth()) {
            Canvas(Modifier.matchParentSize()) {
                val w = size.width; val h = size.height
                val curve = Path().apply {
                    moveTo(w * 0.60f, h); cubicTo(w * 0.72f, h * 0.15f, w * 0.88f, h * 0.02f, w, 0f); lineTo(w, h); close()
                }
                drawPath(curve, Brush.linearGradient(listOf(Fk.Accent.copy(alpha = 0.26f), Fk.Accent.copy(alpha = 0.02f)), Offset(w * 0.6f, h), Offset(w, 0f)))
            }
            Row(Modifier.padding(horizontal = 22.dp, vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Lightbulb, null, tint = Fk.Accent, modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(18.dp))
                Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f, fill = false).widthIn(max = 220.dp))
            }
        }
    }
}

/** Anillo de progreso con degradado verde. El contenido va en el centro. */
@Composable
fun FkRing(progress: Float, modifier: Modifier = Modifier, stroke: Dp = 12.dp, content: @Composable BoxScope.() -> Unit) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(900), label = "ring")
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = stroke.toPx()
            val topLeft = Offset(sw / 2, sw / 2)
            val arcSize = Size(size.width - sw, size.height - sw)
            drawArc(Fk.Border, 0f, 360f, false, topLeft, arcSize, style = Stroke(sw))
            if (animated > 0f) rotate(-90f) {
                drawArc(
                    Brush.sweepGradient(listOf(Fk.AccentMuted, Fk.Accent, Fk.Accent)),
                    0f, 360f * animated, false, topLeft, arcSize, style = Stroke(sw, cap = StrokeCap.Round)
                )
            }
        }
        content()
    }
}

/** Resplandor verde suave detrás de un elemento (p. ej. la mascota). */
fun Modifier.fkGlow(centerX: Float = 0.78f, centerY: Float = 0.5f, radius: Dp = 220.dp): Modifier = drawBehind {
    val c = Offset(size.width * centerX, size.height * centerY)
    drawCircle(Brush.radialGradient(listOf(Fk.Accent.copy(alpha = 0.20f), Color.Transparent), c, radius.toPx()), radius.toPx(), c)
}

/** Mascota de Veda. El PNG tiene fondo transparente, así que se integra con el fondo oscuro de la app. */
@Composable
fun FkMascot(height: Dp, modifier: Modifier = Modifier) {
    Image(
        painterResource(R.drawable.mascot), contentDescription = null,
        modifier = modifier.height(height).aspectRatio(556f / 520f),
        contentScale = ContentScale.Fit,
    )
}
