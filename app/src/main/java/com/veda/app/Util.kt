package com.veda.app

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityManager

/** El servicio está conectado de verdad: el sistema puede dejar el permiso activado con el servicio caído. */
fun isServiceRunning(c: Context): Boolean =
    c.getSystemService(AccessibilityManager::class.java)
        .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        .any { it.resolveInfo.serviceInfo.packageName == c.packageName }

/** El permiso está activado en ajustes (aunque el servicio no esté corriendo). */
fun isServiceEnabled(c: Context): Boolean {
    val enabled = Settings.Secure.getString(c.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
    return enabled.contains("${c.packageName}/${BlockerService::class.java.name}")
}

fun appLabel(c: Context, pkg: String) =
    runCatching { c.packageManager.getApplicationLabel(c.packageManager.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg)

fun plural(n: Int, one: String, many: String) = "$n ${if (n == 1) one else many}"

fun fmtMinutes(min: Int): String = when {
    min < 60 -> "$min min"
    min % 60 == 0 -> "${min / 60} h"
    else -> "${min / 60} h ${min % 60} min"
}

fun fmtClock(minutes: Int) = "%02d:%02d".format(minutes / 60, minutes % 60)

/** Resumen legible del horario, p. ej. «22:00 a 07:00, todos los días». */
fun scheduleSummary(c: Context): String {
    if (!Prefs.scheduleEnabled(c)) return "Sin horario: bloquea a todas horas"
    val mask = Prefs.scheduleDays(c)
    val names = listOf(2 to "L", 3 to "M", 4 to "X", 5 to "J", 6 to "V", 7 to "S", 1 to "D")
    val days = if (mask == 127) "todos los días" else names.filter { mask and (1 shl (it.first - 1)) != 0 }.joinToString(" ") { it.second }
    return "${fmtClock(Prefs.scheduleStart(c))} a ${fmtClock(Prefs.scheduleEnd(c))}, $days"
}
