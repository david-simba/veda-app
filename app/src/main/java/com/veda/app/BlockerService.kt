package com.veda.app

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

/**
 * Detecta la app en primer plano (solo el nombre del paquete, sin leer contenido).
 * Si debe bloquearse, registra el intento y muestra la pantalla de bloqueo.
 */
class BlockerService : AccessibilityService() {
    private var lastPkg = ""
    private var lastAt = 0L
    private val db by lazy { StatsDb(this) }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName || !Protection.shouldBlock(this, pkg)) return

        val now = System.currentTimeMillis()
        if (pkg == lastPkg && now - lastAt < 1500) return // antirrebote
        lastPkg = pkg; lastAt = now

        db.record(pkg)
        val show = {
            startActivity(
                Intent(this, BlockActivity::class.java)
                    .putExtra("pkg", pkg)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            )
        }
        if (Prefs.goHomeOnBlock(this)) {
            // «Ir al inicio» se procesa de forma asíncrona: si abrimos la pantalla de bloqueo
            // al mismo tiempo, el inicio la tapa. Esperamos a que termine.
            performGlobalAction(GLOBAL_ACTION_HOME)
            handler.postDelayed(show, 250)
        } else show()
    }

    private val handler = android.os.Handler(android.os.Looper.getMainLooper())

    override fun onInterrupt() {}
}
