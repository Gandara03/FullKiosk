package com.example.androidkiosk

import android.app.ActivityManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.widget.Toast
import androidx.core.app.NotificationCompat
import java.util.*

class KioskService : Service() {
    
    private lateinit var activityManager: ActivityManager
    private lateinit var appRedirectManager: AppRedirectManager
    private var timer: Timer? = null
    private var lastCheckTime = 0L
    private var lastTopPackage = ""
    private var consecutiveViolations = 0
    
    companion object {
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "KioskServiceChannel"
        private const val MAX_VIOLATIONS = 3
    }
    
    override fun onCreate() {
        super.onCreate()
        activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        appRedirectManager = AppRedirectManager(this)
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())
        startMonitoring()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Asegurar que el servicio se reinicie si se mata
        return START_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Kiosk Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Servicio de monitoreo kiosco"
                setShowBadge(false)
            }
            
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Web View Kiosk")
            .setContentText("Monitoreando aplicación...")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setAutoCancel(false)
            .build()
    }
    
    private fun startMonitoring() {
        // Iniciar monitoreo de redirección de aplicaciones
        appRedirectManager.startMonitoring()
        
        timer = Timer()
        timer?.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                checkAndForceForeground()
            }
        }, 200, 200) // Verificar cada 200ms (más frecuente)
    }
    
    private fun checkAndForceForeground() {
        try {
            val currentTime = System.currentTimeMillis()
            // Evitar verificaciones muy frecuentes
            if (currentTime - lastCheckTime < 100) {
                return
            }
            lastCheckTime = currentTime
            
            // Obtener la aplicación en primer plano usando múltiples métodos
            val topPackage = getTopPackageName()
            
            if (topPackage.isNotEmpty() && topPackage != packageName && topPackage != lastTopPackage) {
                lastTopPackage = topPackage
                consecutiveViolations++
                
                // Mostrar mensaje de bloqueo
                runOnUiThread {
                    Toast.makeText(
                        this@KioskService,
                        "Acceso bloqueado - Solo se permite esta aplicación (${consecutiveViolations})",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                
                // Forzar regreso inmediatamente
                forceReturnToKiosk()
                
                // Si hay muchas violaciones consecutivas, ser más agresivo
                if (consecutiveViolations >= MAX_VIOLATIONS) {
                    forceAggressiveReturn()
                }
            } else if (topPackage == packageName) {
                // Resetear contador si estamos en la app correcta
                consecutiveViolations = 0
            }
        } catch (e: Exception) {
            // Ignorar excepciones de seguridad
        }
    }
    
    private fun forceReturnToKiosk() {
        try {
            // Forzar el regreso a nuestra aplicación con flags más agresivos
            val intent = Intent(this@KioskService, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
            startActivity(intent)
        } catch (e: Exception) {
            // Si falla, intentar de nuevo
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                try {
                    val intent = Intent(this@KioskService, MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    startActivity(intent)
                } catch (e2: Exception) {
                    // Ignorar errores
                }
            }, 100)
        }
    }
    
    private fun forceAggressiveReturn() {
        try {
            // Método más agresivo para forzar el regreso
            val intent = Intent(this@KioskService, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
            intent.addFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)
            startActivity(intent)
            
            // Intentar también cerrar otras aplicaciones
            try {
                val runningTasks = activityManager.getRunningTasks(10)
                for (task in runningTasks) {
                    if (task.topActivity?.packageName != packageName) {
                        // Intentar cerrar la tarea de otra manera
                        try {
                            // Usar killBackgroundProcesses como alternativa
                            activityManager.killBackgroundProcesses(task.topActivity?.packageName ?: "")
                        } catch (e: Exception) {
                            // Ignorar errores
                        }
                    }
                }
            } catch (e: Exception) {
                // Ignorar errores de permisos
            }
        } catch (e: Exception) {
            // Ignorar errores
        }
    }
    
    private fun getTopPackageName(): String {
        return try {
            // Método 1: Usar getRunningTasks (más confiable)
            val runningTasks = activityManager.getRunningTasks(1)
            if (runningTasks.isNotEmpty()) {
                val topActivity = runningTasks[0].topActivity
                topActivity?.packageName ?: ""
            } else {
                ""
            }
        } catch (e: Exception) {
            try {
                // Método 2: Usar getRunningAppProcesses como fallback
                val runningProcesses = activityManager.runningAppProcesses
                if (runningProcesses != null && runningProcesses.isNotEmpty()) {
                    // Buscar el proceso con mayor importancia
                    val topProcess = runningProcesses.maxByOrNull { it.importance }
                    topProcess?.processName ?: ""
                } else {
                    ""
                }
            } catch (e2: Exception) {
                ""
            }
        }
    }
    
    private fun runOnUiThread(runnable: Runnable) {
        try {
            val handler = android.os.Handler(android.os.Looper.getMainLooper())
            handler.post(runnable)
        } catch (e: Exception) {
            // Fallback si no hay main looper
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
        timer = null
        
        // Detener monitoreo de redirección
        appRedirectManager.stopMonitoring()
    }
} 