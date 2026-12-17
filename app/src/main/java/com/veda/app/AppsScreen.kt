package com.veda.app

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.veda.shared.*

@Composable
fun AppsScreen(
    protectedApps: Set<String>, disabled: Set<String>, tick: Int,
    onToggleApp: (String, Boolean) -> Unit, onAdd: () -> Unit,
) {
    val ctx = LocalContext.current
    val db = remember { StatsDb(ctx) }
    val perApp = remember(tick) { db.topApps(System.currentTimeMillis() - 7 * DAY_MS).associate { it.pkg to it.count } }
    val sorted = remember(protectedApps) { protectedApps.sortedBy { appLabel(ctx, it).lowercase() } }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.padding(start = 4.dp, top = 14.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Apps", style = MaterialTheme.typography.headlineMedium)
                    Text(plural(protectedApps.size, "app protegida", "apps protegidas"), style = MaterialTheme.typography.bodyMedium, color = Fk.TextSoft)
                }
                FkSecondaryButton("Añadir", onAdd, icon = Icons.Outlined.Add)
            }
        }
        if (sorted.isEmpty()) item {
            FkPanel {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    FkMascot(150.dp)
                    Spacer(Modifier.height(8.dp))
                    Text("Aún no proteges ninguna app", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("Empieza por las que más tiempo te quitan.", style = MaterialTheme.typography.bodyMedium, color = Fk.TextSoft)
                    Spacer(Modifier.height(20.dp))
                    FkPrimaryButton("Añadir apps", onAdd, Modifier.fillMaxWidth())
                }
            }
        } else items(sorted, key = { it }) { pkg ->
            val on = pkg !in disabled
            FkPanel(padding = 0.dp, onClick = { onToggleApp(pkg, !on) }, role = Role.Switch) {
                Row(Modifier.padding(horizontal = 18.dp)) {
                    AppRow(
                        pkg, appLabel(ctx, pkg),
                        subtitle = if (on) plural(perApp[pkg] ?: 0, "intento esta semana", "intentos esta semana") else "Bloqueo desactivado",
                    ) { FkSwitch(on, null) }
                }
            }
        }
        item { Spacer(Modifier.height(6.dp)) }
    }
}

private data class InstalledApp(val pkg: String, val label: String)

/** Pantalla completa para elegir qué apps proteger. */
@Composable
fun AppPicker(selected: Set<String>, onChange: (Set<String>) -> Unit, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val apps = remember {
        val pm = ctx.packageManager
        pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .map { InstalledApp(it.activityInfo.packageName, it.loadLabel(pm).toString()) }
            .filter { it.pkg != ctx.packageName }
            .distinctBy { it.pkg }
            .sortedBy { it.label.lowercase() }
    }
    var query by remember { mutableStateOf("") }
    val shown = remember(query) { apps.filter { it.label.contains(query.trim(), ignoreCase = true) } }

    Column(Modifier.fillMaxSize().systemBarsPadding()) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDone) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver", tint = Fk.Text) }
            Column(Modifier.weight(1f)) {
                Text("Añadir apps", style = MaterialTheme.typography.headlineSmall)
                Text(plural(selected.size, "seleccionada", "seleccionadas"), style = MaterialTheme.typography.bodyMedium, color = Fk.TextSoft)
            }
        }
        OutlinedTextField(
            value = query, onValueChange = { query = it }, singleLine = true,
            placeholder = { Text("Buscar app", color = Fk.TextSoft) },
            leadingIcon = { Icon(Icons.Outlined.Search, null, tint = Fk.TextSoft) },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Fk.Accent, unfocusedBorderColor = Fk.Border2,
                focusedTextColor = Fk.Text, unfocusedTextColor = Fk.Text, cursorColor = Fk.Accent,
                focusedContainerColor = Fk.Surface, unfocusedContainerColor = Fk.Surface,
            ),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)
        )
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 20.dp)) {
            items(shown, key = { it.pkg }) { app ->
                val on = app.pkg in selected
                AppRow(app.pkg, app.label, onClick = { onChange(if (on) selected - app.pkg else selected + app.pkg) }) { FkCheck(on) }
            }
        }
        FkDivider()
        FkPrimaryButton("Listo", onDone, Modifier.fillMaxWidth().padding(20.dp))
    }
}
