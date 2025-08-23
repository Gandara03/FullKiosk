package com.example.androidkiosk

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.PowerManager
import android.content.Context
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.core.app.NotificationCompat

class ScreenWakeService : Service() {
    private var wakeLock: PowerManager.WakeLock? = null
    private var cpuWakeLock: PowerManager.WakeLock? = null
    private lateinit var powerManager: PowerManager
    private var isRunning = false

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "ScreenWakeService"
    }

    override fun onCreate() {
        super.onCreate()
        powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!isRunning) {
            startForeground(NOTIFICATION_ID, createNotification())
            setupWakeLocks()
            isRunning = true
        }
        return START_STICKY
    }

    private fun setupWakeLocks() {
        try {
            // WakeLock principal para pantalla brillante
            wakeLock = powerManager.newWakeLock(
                PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP or PowerManager.ON_AFTER_RELEASE,
                "ScreenWakeService::ScreenWakeLock"
            )
            wakeLock?.acquire()

            // WakeLock para CPU
            cpuWakeLock = powerManager.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "ScreenWakeService::CPUWakeLock"
            )
            cpuWakeLock?.acquire()

            // Timer para verificar y mantener WakeLocks
            startWakeLockTimer()
        } catch (e: Exception) {
            // Ignorar errores de permisos
        }
    }

    private fun startWakeLockTimer() {
        Thread {
            while (isRunning) {
                try {
                    // Verificar si la pantalla está interactiva
                    if (!powerManager.isInteractive) {
                        // Forzar encendido de pantalla
                        forceScreenOn()
                    }

                    // Renovar WakeLocks si es necesario
                    if (wakeLock?.isHeld == false) {
                        wakeLock?.acquire()
                    }
                    if (cpuWakeLock?.isHeld == false) {
                        cpuWakeLock?.acquire()
                    }

                    Thread.sleep(3000) // Verificar cada 3 segundos
                } catch (e: Exception) {
                    // Ignorar errores
                    Thread.sleep(5000)
                }
            }
        }.start()
    }

    private fun forceScreenOn() {
        try {
            // Crear WakeLock temporal para forzar encendido
            val tempWakeLock = powerManager.newWakeLock(
                PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
                "ScreenWakeService::ForceWakeLock"
            )
            tempWakeLock.acquire(2000) // 2 segundos
            tempWakeLock.release()
        } catch (e: Exception) {
            // Ignorar errores
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Servicio de Pantalla",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Mantiene la pantalla encendida"
                setShowBadge(false)
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Pantalla Siempre Encendida")
            .setContentText("Manteniendo la pantalla activa")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        releaseWakeLocks()
    }

    private fun releaseWakeLocks() {
        try {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
            if (cpuWakeLock?.isHeld == true) {
                cpuWakeLock?.release()
            }
        } catch (e: Exception) {
            // Ignorar errores
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
