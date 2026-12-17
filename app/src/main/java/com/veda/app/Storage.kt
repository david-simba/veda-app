package com.veda.app

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.Calendar

const val DAY_MS = 86_400_000L

/** Ajustes de la app. Todo se guarda solo en el dispositivo. */
object Prefs {
    private fun sp(c: Context) = c.getSharedPreferences("veda", Context.MODE_PRIVATE)

    // Apps protegidas y apps con el bloqueo individual desactivado
    fun protectedApps(c: Context): Set<String> = sp(c).getStringSet("blocked", emptySet()) ?: emptySet()
    fun setProtectedApps(c: Context, v: Set<String>) = sp(c).edit().putStringSet("blocked", v).apply()
    fun disabledApps(c: Context): Set<String> = sp(c).getStringSet("disabled", emptySet()) ?: emptySet()
    fun setDisabledApps(c: Context, v: Set<String>) = sp(c).edit().putStringSet("disabled", v).apply()

    fun enabled(c: Context) = sp(c).getBoolean("enabled", true)
    fun setEnabled(c: Context, v: Boolean) = sp(c).edit().putBoolean("enabled", v).apply()

    // Sesión de foco
    fun focusUntil(c: Context) = sp(c).getLong("focusUntil", 0L)
    fun focusStart(c: Context) = sp(c).getLong("focusStart", 0L)
    fun setFocus(c: Context, start: Long, until: Long) = sp(c).edit().putLong("focusStart", start).putLong("focusUntil", until).apply()

    // Horario (minutos desde medianoche; días como máscara de bits: bit0 = domingo ... bit6 = sábado)
    fun scheduleEnabled(c: Context) = sp(c).getBoolean("schedOn", false)
    fun setScheduleEnabled(c: Context, v: Boolean) = sp(c).edit().putBoolean("schedOn", v).apply()
    fun scheduleStart(c: Context) = sp(c).getInt("schedStart", 22 * 60)
    fun scheduleEnd(c: Context) = sp(c).getInt("schedEnd", 7 * 60)
    fun setSchedule(c: Context, start: Int, end: Int) = sp(c).edit().putInt("schedStart", start).putInt("schedEnd", end).apply()
    fun scheduleDays(c: Context) = sp(c).getInt("schedDays", 127)
    fun setScheduleDays(c: Context, mask: Int) = sp(c).edit().putInt("schedDays", mask).apply()

    // Preferencias
    fun goHomeOnBlock(c: Context) = sp(c).getBoolean("goHome", true)
    fun setGoHomeOnBlock(c: Context, v: Boolean) = sp(c).edit().putBoolean("goHome", v).apply()
    fun showAttempts(c: Context) = sp(c).getBoolean("showAttempts", true)
    fun setShowAttempts(c: Context, v: Boolean) = sp(c).edit().putBoolean("showAttempts", v).apply()
}

/** Decide si una app debe bloquearse ahora mismo. */
object Protection {
    fun focusActive(c: Context) = System.currentTimeMillis() < Prefs.focusUntil(c)

    fun scheduleAllows(c: Context, now: Calendar = Calendar.getInstance()): Boolean {
        if (!Prefs.scheduleEnabled(c)) return true
        val s = Prefs.scheduleStart(c); val e = Prefs.scheduleEnd(c)
        val m = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val dow = now.get(Calendar.DAY_OF_WEEK) // 1 = domingo
        val days = Prefs.scheduleDays(c)
        fun on(d: Int) = days and (1 shl (d - 1)) != 0
        val prev = if (dow == 1) 7 else dow - 1
        return when {
            s == e -> on(dow)
            s < e -> on(dow) && m in s until e
            else -> (m >= s && on(dow)) || (m < e && on(prev)) // horario nocturno
        }
    }

    /** Protección activa: sesión de foco en curso, o interruptor general + horario. */
    fun active(c: Context) = focusActive(c) || (Prefs.enabled(c) && scheduleAllows(c))

    fun shouldBlock(c: Context, pkg: String) =
        pkg in Prefs.protectedApps(c) && pkg !in Prefs.disabledApps(c) && active(c)
}

fun startOfDay(ts: Long): Long = Calendar.getInstance().apply {
    timeInMillis = ts
    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis

fun startOfToday() = startOfDay(System.currentTimeMillis())

/** Inicio de cada uno de los últimos [days] días, del más antiguo al de hoy. */
fun dayStarts(days: Int): List<Long> = (days - 1 downTo 0).map { k ->
    Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -k) }.timeInMillis.let(::startOfDay)
}

data class AppCount(val pkg: String, val count: Int)

/** Analíticas 100 % locales. Nada sale del dispositivo. */
class StatsDb(context: Context) : SQLiteOpenHelper(context.applicationContext, "stats.db", null, 2) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE attempts (id INTEGER PRIMARY KEY AUTOINCREMENT, pkg TEXT NOT NULL, ts INTEGER NOT NULL)")
        db.execSQL("CREATE INDEX idx_attempts_ts ON attempts(ts)")
        createSessions(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, old: Int, new: Int) {
        if (old < 2) createSessions(db)
    }

    private fun createSessions(db: SQLiteDatabase) =
        db.execSQL("CREATE TABLE sessions (id INTEGER PRIMARY KEY AUTOINCREMENT, start_ts INTEGER NOT NULL, end_ts INTEGER NOT NULL)")

    // ── Intentos ──
    fun record(pkg: String, ts: Long = System.currentTimeMillis()) {
        writableDatabase.insert("attempts", null, ContentValues().apply { put("pkg", pkg); put("ts", ts) })
    }

    fun total(since: Long, until: Long = Long.MAX_VALUE): Int =
        readableDatabase.rawQuery("SELECT COUNT(*) FROM attempts WHERE ts >= ? AND ts < ?", arrayOf("$since", "$until"))
            .use { if (it.moveToFirst()) it.getInt(0) else 0 }

    fun topApps(since: Long): List<AppCount> =
        readableDatabase.rawQuery("SELECT pkg, COUNT(*) c FROM attempts WHERE ts >= ? GROUP BY pkg ORDER BY c DESC", arrayOf("$since"))
            .use { c -> buildList { while (c.moveToNext()) add(AppCount(c.getString(0), c.getInt(1))) } }

    /** Intentos por día de los últimos [days] días (incluye días en 0). */
    fun attemptsPerDay(days: Int): List<Int> {
        val starts = dayStarts(days)
        val out = IntArray(days)
        readableDatabase.rawQuery("SELECT ts FROM attempts WHERE ts >= ?", arrayOf("${starts.first()}")).use { c ->
            while (c.moveToNext()) {
                val d = startOfDay(c.getLong(0))
                val i = starts.indexOf(d)
                if (i >= 0) out[i]++
            }
        }
        return out.toList()
    }

    /** Intentos por hora del día (0..23) desde [since]. */
    fun attemptsPerHour(since: Long): IntArray {
        val out = IntArray(24)
        val cal = Calendar.getInstance()
        readableDatabase.rawQuery("SELECT ts FROM attempts WHERE ts >= ?", arrayOf("$since")).use { c ->
            while (c.moveToNext()) { cal.timeInMillis = c.getLong(0); out[cal.get(Calendar.HOUR_OF_DAY)]++ }
        }
        return out
    }

    // ── Sesiones de foco ──
    fun startSession(start: Long, plannedEnd: Long) {
        writableDatabase.insert("sessions", null, ContentValues().apply { put("start_ts", start); put("end_ts", plannedEnd) })
    }

    /** Cierra la sesión en curso en este instante (si la hay). */
    fun endSession(now: Long = System.currentTimeMillis()) {
        writableDatabase.execSQL("UPDATE sessions SET end_ts = ? WHERE end_ts > ? AND start_ts <= ?", arrayOf(now, now, now))
    }

    /** Minutos de foco por día de los últimos [days] días. */
    fun focusMinutesPerDay(days: Int): List<Int> {
        val starts = dayStarts(days)
        val out = IntArray(days)
        val now = System.currentTimeMillis()
        readableDatabase.rawQuery("SELECT start_ts, end_ts FROM sessions WHERE start_ts >= ?", arrayOf("${starts.first()}")).use { c ->
            while (c.moveToNext()) {
                val s = c.getLong(0); val e = minOf(c.getLong(1), now)
                val i = starts.indexOf(startOfDay(s))
                if (i >= 0) out[i] += ((e - s) / 60_000).toInt().coerceAtLeast(0)
            }
        }
        return out.toList()
    }

    fun clearAll() {
        writableDatabase.execSQL("DELETE FROM attempts")
        writableDatabase.execSQL("DELETE FROM sessions")
    }
}
