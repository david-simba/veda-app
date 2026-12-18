package com.veda.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

/**
 * Aviso de «foco activo» con cuenta atrás. No usa ningún servicio: el sistema pinta el cronómetro
 * y lo retira solo al terminar, así que no gasta batería.
 */
object FocusNotification {
    private const val ID = 1

    /** Muestra o quita el aviso según haya o no una sesión de foco en curso. */
    fun sync(c: Context) {
        val nm = c.getSystemService(NotificationManager::class.java)
        val until = Prefs.focusUntil(c)
        val left = until - System.currentTimeMillis()
        if (left <= 0) return nm.cancel(ID)

        nm.createNotificationChannel(NotificationChannel("foco", "Sesión de foco", NotificationManager.IMPORTANCE_LOW))
        val open = PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        nm.notify(
            ID,
            Notification.Builder(c, "foco")
                .setSmallIcon(R.drawable.ic_launcher_monochrome)
                .setContentTitle("Foco activo")
                .setContentText("Tus apps protegidas están bloqueadas")
                .setContentIntent(open)
                .setWhen(until)
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
                .setTimeoutAfter(left)
                .setOnlyAlertOnce(true)
                .setOngoing(true)
                .build()
        )
    }
}
