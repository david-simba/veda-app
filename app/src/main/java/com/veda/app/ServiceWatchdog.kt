package com.veda.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

/** Revisa cada 15 min (el mínimo de WorkManager) que el servicio siga vivo y, si cayó, avisa. */
class ServiceWatchdog(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val c = applicationContext
        val nm = c.getSystemService(NotificationManager::class.java)
        // Solo si el usuario ya dio el permiso: si nunca lo activó no hay nada que avisar.
        if (!isServiceEnabled(c) || isServiceRunning(c)) {
            nm.cancel(ID)
            return Result.success()
        }
        nm.createNotificationChannel(NotificationChannel("avisos", "Avisos", NotificationManager.IMPORTANCE_DEFAULT))
        val open = PendingIntent.getActivity(
            c, 0, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS), PendingIntent.FLAG_IMMUTABLE
        )
        nm.notify(
            ID,
            Notification.Builder(c, "avisos")
                .setSmallIcon(R.drawable.ic_launcher_monochrome)
                .setContentTitle("Veda dejó de funcionar")
                .setContentText("Apaga y vuelve a encender Veda en Accesibilidad.")
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
        )
        return Result.success()
    }

    companion object {
        private const val ID = 2

        fun schedule(c: Context) {
            WorkManager.getInstance(c).enqueueUniquePeriodicWork(
                "vigilar-servicio", ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<ServiceWatchdog>(15, TimeUnit.MINUTES).build()
            )
        }
    }
}
