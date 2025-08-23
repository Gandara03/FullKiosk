package com.example.androidkiosk

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import java.util.*

class AppRedirectManager(private val context: Context) {
    
    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    private var redirectTimer: Timer? = null
    private var lastRedirectTime = 0L
    private val REDIRECT_COOLDOWN = 100L // 100ms entre redirecciones (más agresivo)
    
    companion object {
        private const val TAG = "AppRedirectManager"
        private const val PACKAGE_NAME = "com.example.androidkiosk"
        
        // Lista de aplicaciones del sistema que pueden ser problemáticas
        private val SYSTEM_APPS_TO_BLOCK = setOf(
            "com.android.settings",           // Ajustes
            "com.android.systemui",           // Interfaz del sistema
            "com.android.launcher",           // Launcher por defecto
            "com.google.android.apps.nexuslauncher", // Launcher de Google
            "com.sec.android.app.launcher",   // Launcher de Samsung
            "com.miui.home",                  // Launcher de Xiaomi
            "com.oneplus.launcher",           // Launcher de OnePlus
            "com.huawei.android.launcher",    // Launcher de Huawei
            "com.android.quickstep",          // Navegación por gestos
            "com.android.systemui.recents",   // Aplicaciones recientes
            "com.android.systemui.overlay",   // Overlays del sistema
            "com.android.systemui.statusbar", // Barra de estado
            "com.android.systemui.notification", // Notificaciones
            "com.android.systemui.qs",        // Configuraciones rápidas
            "com.android.systemui.volume",    // Control de volumen
            "com.android.systemui.powerui",   // Interfaz de energía
            "com.android.systemui.usb",       // Interfaz USB
            "com.android.systemui.media",     // Controles multimedia
            "com.android.systemui.screenshot", // Captura de pantalla
            "com.android.systemui.assist",    // Asistente
            "com.android.systemui.edge",      // Edge panel
            "com.android.systemui.bubbles",   // Burbujas de chat
            "com.android.systemui.pip",       // Picture in Picture
            "com.android.systemui.split",     // Pantalla dividida
            "com.android.systemui.recents",   // Aplicaciones recientes
            "com.android.systemui.overview",  // Vista general
            "com.android.systemui.taskview",  // Vista de tareas
            "com.android.systemui.stack",     // Stack de aplicaciones
            "com.android.systemui.dock",      // Dock
            "com.android.systemui.shelf",     // Estante
            "com.android.systemui.navbar",    // Barra de navegación
            "com.android.systemui.statusbar.phone", // Teléfono en barra de estado
            "com.android.systemui.statusbar.tablet", // Tablet en barra de estado
            "com.android.systemui.statusbar.notification", // Notificaciones en barra
            "com.android.systemui.statusbar.notification.row", // Filas de notificaciones
            "com.android.systemui.statusbar.notification.stack", // Stack de notificaciones
            "com.android.systemui.statusbar.notification.collection", // Colección de notificaciones
            "com.android.systemui.statusbar.notification.media", // Notificaciones de medios
            "com.android.systemui.statusbar.notification.interruption", // Interrupciones
            "com.android.systemui.statusbar.notification.people", // Notificaciones de personas
            "com.android.systemui.statusbar.notification.remote", // Notificaciones remotas
            "com.android.systemui.statusbar.notification.remoteinput", // Entrada remota
            "com.android.systemui.statusbar.notification.remoteinput.quickreply", // Respuesta rápida
            "com.android.systemui.statusbar.notification.remoteinput.voice", // Voz
            "com.android.systemui.statusbar.notification.remoteinput.text", // Texto
            "com.android.systemui.statusbar.notification.remoteinput.media", // Medios
            "com.android.systemui.statusbar.notification.remoteinput.emoji", // Emoji
            "com.android.systemui.statusbar.notification.remoteinput.smart", // Inteligente
            "com.android.systemui.statusbar.notification.remoteinput.quickreply", // Respuesta rápida
            "com.android.systemui.statusbar.notification.remoteinput.voice", // Voz
            "com.android.systemui.statusbar.notification.remoteinput.text", // Texto
            "com.android.systemui.statusbar.notification.remoteinput.media", // Medios
            "com.android.systemui.statusbar.notification.remoteinput.emoji", // Emoji
            "com.android.systemui.statusbar.notification.remoteinput.smart" // Inteligente
        )
    }
    
    fun startMonitoring() {
        stopMonitoring() // Detener monitoreo anterior si existe
        
        redirectTimer = Timer()
        redirectTimer?.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                checkAndRedirect()
            }
        }, 25, 25) // Verificar cada 25ms (ultra frecuente)
        
        Log.d(TAG, "Monitoreo de redirección iniciado")
    }
    
    fun stopMonitoring() {
        redirectTimer?.cancel()
        redirectTimer = null
        Log.d(TAG, "Monitoreo de redirección detenido")
    }
    
    private fun checkAndRedirect() {
        try {
            val currentTime = System.currentTimeMillis()
            val topPackage = getTopPackageName()
            
            if (topPackage.isNotEmpty() && topPackage != PACKAGE_NAME) {
                Log.d(TAG, "Aplicación no autorizada detectada: $topPackage")
                
                // Verificar si es una aplicación del sistema que debemos bloquear
                if (shouldBlockApp(topPackage)) {
                    Log.d(TAG, "Bloqueando aplicación del sistema: $topPackage")
                    forceRedirectToKiosk()
                    blockSettingsApp() // Bloquear específicamente ajustes
                    lastRedirectTime = currentTime
                } else {
                    // Para otras aplicaciones, aplicar cooldown
                    if (currentTime - lastRedirectTime >= REDIRECT_COOLDOWN) {
                        Log.d(TAG, "Redirigiendo aplicación: $topPackage")
                        forceRedirectToKiosk()
                        lastRedirectTime = currentTime
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error en checkAndRedirect", e)
        }
    }
    
    private fun shouldBlockApp(packageName: String): Boolean {
        return SYSTEM_APPS_TO_BLOCK.contains(packageName) || 
               packageName.startsWith("com.android.settings") ||
               packageName.startsWith("com.android.systemui") ||
               packageName.startsWith("com.google.android.apps") ||
               packageName.startsWith("com.samsung") ||
               packageName.startsWith("com.sec.android") ||
               packageName.startsWith("com.miui") ||
               packageName.startsWith("com.oneplus") ||
               packageName.startsWith("com.huawei") ||
               packageName.startsWith("com.oppo") ||
               packageName.startsWith("com.vivo") ||
               packageName.startsWith("com.xiaomi") ||
               packageName.startsWith("com.meizu") ||
               packageName.startsWith("com.lenovo") ||
               packageName.startsWith("com.zte") ||
               packageName.startsWith("com.asus") ||
               packageName.startsWith("com.lge") ||
               packageName.startsWith("com.htc") ||
               packageName.startsWith("com.sony") ||
               packageName.startsWith("com.motorola") ||
               packageName.startsWith("com.nokia") ||
               packageName.startsWith("com.blackberry") ||
               packageName.startsWith("com.htc") ||
               packageName.startsWith("com.acer") ||
               packageName.startsWith("com.dell") ||
               packageName.startsWith("com.hp") ||
               packageName.startsWith("com.toshiba") ||
               packageName.startsWith("com.fujitsu") ||
               packageName.startsWith("com.panasonic") ||
               packageName.startsWith("com.sharp") ||
               packageName.startsWith("com.tcl") ||
               packageName.startsWith("com.alcatel") ||
               packageName.startsWith("com.kyocera") ||
               packageName.startsWith("com.casio") ||
               packageName.startsWith("com.nec") ||
               packageName.startsWith("com.sanyo") ||
               packageName.startsWith("com.mitsubishi") ||
               packageName.startsWith("com.hitachi") ||
               packageName.startsWith("com.toshiba") ||
               packageName.startsWith("com.fujitsu") ||
               packageName.startsWith("com.panasonic") ||
               packageName.startsWith("com.sharp") ||
               packageName.startsWith("com.tcl") ||
               packageName.startsWith("com.alcatel") ||
               packageName.startsWith("com.kyocera") ||
               packageName.startsWith("com.casio") ||
               packageName.startsWith("com.nec") ||
               packageName.startsWith("com.sanyo") ||
               packageName.startsWith("com.mitsubishi") ||
               packageName.startsWith("com.hitachi")
    }
    
    private fun forceRedirectToKiosk() {
        try {
            // Método ultra agresivo para forzar el regreso
            val intent = Intent(context, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
            intent.addFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET)
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_USER_ACTION)
            intent.addFlags(Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY)
            intent.addFlags(Intent.FLAG_ACTIVITY_TASK_ON_HOME)
            intent.addFlags(Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
            context.startActivity(intent)
            
            // Mostrar mensaje de bloqueo
            showBlockMessage()
            
            // Intentar cerrar otras aplicaciones inmediatamente
            killOtherApps()
            
            // Forzar redirección múltiple con delays escalonados
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                try {
                    val intent2 = Intent(context, MainActivity::class.java)
                    intent2.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    intent2.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    intent2.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
                    context.startActivity(intent2)
                } catch (e: Exception) {
                    Log.e(TAG, "Error en redirección adicional", e)
                }
            }, 50)
            
            // Segunda redirección después de 150ms
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                try {
                    val intent3 = Intent(context, MainActivity::class.java)
                    intent3.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    intent3.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    intent3.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
                    context.startActivity(intent3)
                } catch (e: Exception) {
                    Log.e(TAG, "Error en segunda redirección", e)
                }
            }, 150)
            
            // Tercera redirección después de 300ms
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                try {
                    val intent4 = Intent(context, MainActivity::class.java)
                    intent4.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    intent4.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    intent4.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
                    context.startActivity(intent4)
                } catch (e: Exception) {
                    Log.e(TAG, "Error en tercera redirección", e)
                }
            }, 300)
            
        } catch (e: Exception) {
            Log.e(TAG, "Error en forceRedirectToKiosk", e)
            // Intentar método alternativo
            tryAlternativeRedirect()
        }
    }
    
    private fun tryAlternativeRedirect() {
        try {
            val intent = Intent(context, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Error en método alternativo", e)
        }
    }
    
    private fun showBlockMessage() {
        try {
            val handler = android.os.Handler(android.os.Looper.getMainLooper())
            handler.post {
                Toast.makeText(
                    context,
                    "🔒 Acceso bloqueado - Solo se permite esta aplicación",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error mostrando mensaje", e)
        }
    }
    
    private fun killOtherApps() {
        try {
            val runningTasks = activityManager.getRunningTasks(10)
            for (task in runningTasks) {
                val topActivity = task.topActivity
                if (topActivity != null && topActivity.packageName != PACKAGE_NAME) {
                    try {
                        // Intentar cerrar la aplicación de múltiples maneras
                        activityManager.killBackgroundProcesses(topActivity.packageName)
                        
                        // Intentar cerrar procesos adicionales
                        try {
                            val runningProcesses = activityManager.runningAppProcesses
                            runningProcesses?.forEach { process ->
                                if (process.processName == topActivity.packageName) {
                                    try {
                                        android.os.Process.killProcess(process.pid)
                                    } catch (e: Exception) {
                                        // Ignorar errores
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            // Ignorar si no está disponible
                        }
                        
                        // Intentar con métodos adicionales
                        try {
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                                // Intentar con métodos disponibles
                                activityManager.killBackgroundProcesses(topActivity.packageName)
                            }
                        } catch (e: Exception) {
                            // Ignorar si no está disponible
                        }
                        
                        // Intentar cerrar procesos relacionados
                        try {
                            val relatedPackages = listOf(
                                topActivity.packageName,
                                "${topActivity.packageName}.main",
                                "${topActivity.packageName}.ui",
                                "${topActivity.packageName}.activity",
                                "${topActivity.packageName}.service"
                            )
                            
                            relatedPackages.forEach { packageName ->
                                try {
                                    activityManager.killBackgroundProcesses(packageName)
                                } catch (e: Exception) {
                                    // Ignorar errores
                                }
                            }
                        } catch (e: Exception) {
                            // Ignorar errores
                        }
                        
                    } catch (e: Exception) {
                        Log.d(TAG, "No se pudo cerrar: ${topActivity.packageName}")
                    }
                }
            }
            
            // Intentar cerrar procesos del sistema que pueden ser problemáticos
            killSystemProcesses()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error cerrando otras apps", e)
        }
    }
    
    // Cerrar procesos del sistema problemáticos
    private fun killSystemProcesses() {
        try {
            val systemProcessesToKill = listOf(
                "com.android.settings",
                "com.android.systemui",
                "com.android.quickstep",
                "com.android.launcher",
                "com.google.android.apps.nexuslauncher"
            )
            
            systemProcessesToKill.forEach { packageName ->
                try {
                    activityManager.killBackgroundProcesses(packageName)
                    
                    // Intentar matar procesos adicionales
                    try {
                        val runningProcesses = activityManager.runningAppProcesses
                        runningProcesses?.forEach { process ->
                            if (process.processName.contains(packageName)) {
                                try {
                                    android.os.Process.killProcess(process.pid)
                                } catch (e: Exception) {
                                    // Ignorar errores
                                }
                            }
                        }
                    } catch (e: Exception) {
                        // Ignorar si no está disponible
                    }
                } catch (e: Exception) {
                    // Ignorar errores
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error cerrando procesos del sistema", e)
        }
    }
    
    private fun getTopPackageName(): String {
        return try {
            val runningTasks = activityManager.getRunningTasks(1)
            if (runningTasks.isNotEmpty()) {
                val topActivity = runningTasks[0].topActivity
                topActivity?.packageName ?: ""
            } else {
                ""
            }
        } catch (e: Exception) {
            try {
                val runningProcesses = activityManager.runningAppProcesses
                if (runningProcesses != null && runningProcesses.isNotEmpty()) {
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
    
    // Método adicional para bloquear específicamente ajustes
    private fun blockSettingsApp() {
        try {
            // Intentar cerrar específicamente la aplicación de ajustes
            activityManager.killBackgroundProcesses("com.android.settings")
            
            // También intentar cerrar otros procesos relacionados
            val settingsRelatedApps = listOf(
                "com.android.settings",
                "com.android.systemui",
                "com.android.quickstep",
                "com.android.settings.intelligence",
                "com.android.settings.overlay",
                "com.android.settingslib",
                "com.android.settings.connecteddevice",
                "com.android.settings.wifi",
                "com.android.settings.bluetooth",
                "com.android.settings.security",
                "com.android.settings.display",
                "com.android.settings.sound",
                "com.android.settings.notification",
                "com.android.settings.applications",
                "com.android.settings.storage",
                "com.android.settings.battery",
                "com.android.settings.location",
                "com.android.settings.privacy",
                "com.android.settings.accessibility",
                "com.android.settings.language",
                "com.android.settings.backup",
                "com.android.settings.development",
                "com.android.settings.aboutphone",
                "com.android.settings.system",
                "com.android.settings.network",
                "com.android.settings.deviceinfo",
                "com.android.settings.legal",
                "com.android.settings.feedback",
                "com.android.settings.help",
                "com.android.settings.support"
            )
            
            settingsRelatedApps.forEach { packageName ->
                try {
                    activityManager.killBackgroundProcesses(packageName)
                    // Intentar matar procesos adicionales
                    try {
                        val runningProcesses = activityManager.runningAppProcesses
                        runningProcesses?.forEach { process ->
                            if (process.processName.contains(packageName)) {
                                try {
                                    android.os.Process.killProcess(process.pid)
                                } catch (e: Exception) {
                                    // Ignorar errores
                                }
                            }
                        }
                    } catch (e: Exception) {
                        // Ignorar si no está disponible
                    }
                } catch (e: Exception) {
                    // Ignorar errores
                }
            }
            
            // Bloquear intents de ajustes
            blockSettingsIntents()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error bloqueando ajustes", e)
        }
    }
    
    // Bloquear intents de ajustes específicamente
    private fun blockSettingsIntents() {
        try {
            // Intentar deshabilitar ajustes temporalmente
            val intent = Intent("android.settings.SETTINGS")
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
            intent.addFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
            
            // Intentar cancelar cualquier intent de ajustes
            context.sendBroadcast(Intent("android.intent.action.CLOSE_SYSTEM_DIALOGS"))
            
            // Bloquear notificaciones que pueden llevar a ajustes
            blockNotificationSettings()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error bloqueando intents de ajustes", e)
        }
    }
    
    // Bloquear configuraciones de notificaciones
    private fun blockNotificationSettings() {
        try {
            // Intentar cerrar configuraciones de notificaciones
            val notificationSettings = listOf(
                "com.android.settings.notification",
                "com.android.settings.applications",
                "com.android.settings.applications.manageapplications",
                "com.android.settings.applications.appinfo",
                "com.android.settings.applications.defaultapps",
                "com.android.settings.applications.specialaccess",
                "com.android.settings.applications.assist",
                "com.android.settings.applications.overlay",
                "com.android.settings.applications.write",
                "com.android.settings.applications.usageaccess",
                "com.android.settings.applications.notificationaccess",
                "com.android.settings.applications.vrlistenersettings",
                "com.android.settings.applications.pictureinpicture",
                "com.android.settings.applications.enterprisespace",
                "com.android.settings.applications.managedprofile",
                "com.android.settings.applications.workprofile"
            )
            
            notificationSettings.forEach { packageName ->
                try {
                    activityManager.killBackgroundProcesses(packageName)
                } catch (e: Exception) {
                    // Ignorar errores
                }
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error bloqueando configuraciones de notificaciones", e)
        }
    }
} 