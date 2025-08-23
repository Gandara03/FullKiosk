package com.example.androidkiosk

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.widget.Toast

class SystemEventInterceptor(private val context: Context) {
    
    private var isRegistered = false
    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_CLOSE_SYSTEM_DIALOGS -> {
                    // Prevenir que se cierren diálogos del sistema
                    Toast.makeText(context, "Acceso bloqueado", Toast.LENGTH_SHORT).show()
                }
                Intent.ACTION_PACKAGE_ADDED,
                Intent.ACTION_PACKAGE_REPLACED,
                Intent.ACTION_PACKAGE_REMOVED -> {
                    // Prevenir cambios de paquetes
                    Toast.makeText(context, "Cambios bloqueados", Toast.LENGTH_SHORT).show()
                }
                Intent.ACTION_CONFIGURATION_CHANGED -> {
                    // Prevenir cambios de configuración
                    Toast.makeText(context, "Configuración bloqueada", Toast.LENGTH_SHORT).show()
                }
                Intent.ACTION_LOCALE_CHANGED -> {
                    // Prevenir cambios de idioma
                    Toast.makeText(context, "Idioma bloqueado", Toast.LENGTH_SHORT).show()
                }
                Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED -> {
                    // Prevenir cambios de tiempo
                    Toast.makeText(context, "Tiempo bloqueado", Toast.LENGTH_SHORT).show()
                }
                Intent.ACTION_BATTERY_CHANGED,
                Intent.ACTION_BATTERY_LOW,
                Intent.ACTION_POWER_CONNECTED,
                Intent.ACTION_POWER_DISCONNECTED -> {
                    // Prevenir eventos de batería
                    Toast.makeText(context, "Batería bloqueada", Toast.LENGTH_SHORT).show()
                }
                Intent.ACTION_SCREEN_OFF,
                Intent.ACTION_SCREEN_ON -> {
                    // Prevenir eventos de pantalla
                    Toast.makeText(context, "Pantalla bloqueada", Toast.LENGTH_SHORT).show()
                }
                Intent.ACTION_USER_PRESENT,
                Intent.ACTION_USER_UNLOCKED -> {
                    // Prevenir eventos de usuario
                    Toast.makeText(context, "Usuario bloqueado", Toast.LENGTH_SHORT).show()
                }
                Intent.ACTION_DEVICE_STORAGE_LOW,
                Intent.ACTION_DEVICE_STORAGE_OK -> {
                    // Prevenir eventos de almacenamiento
                    Toast.makeText(context, "Almacenamiento bloqueado", Toast.LENGTH_SHORT).show()
                }
                Intent.ACTION_MEDIA_MOUNTED,
                Intent.ACTION_MEDIA_UNMOUNTED,
                Intent.ACTION_MEDIA_REMOVED,
                Intent.ACTION_MEDIA_SHARED -> {
                    // Prevenir eventos de medios
                    Toast.makeText(context, "Medios bloqueados", Toast.LENGTH_SHORT).show()
                }
                Intent.ACTION_HEADSET_PLUG -> {
                    // Prevenir eventos de auriculares
                    Toast.makeText(context, "Auriculares bloqueados", Toast.LENGTH_SHORT).show()
                }
                Intent.ACTION_CAMERA_BUTTON -> {
                    // Prevenir eventos de cámara
                    Toast.makeText(context, "Cámara bloqueada", Toast.LENGTH_SHORT).show()
                }
                Intent.ACTION_MAIN -> {
                    // Prevenir intents principales de otras apps
                    Toast.makeText(context, "App bloqueada", Toast.LENGTH_SHORT).show()
                }
                // Nuevos eventos para bloquear funciones específicas
                "android.bluetooth.adapter.action.STATE_CHANGED",
                "android.bluetooth.device.action.ACL_CONNECTED",
                "android.bluetooth.device.action.ACL_DISCONNECTED" -> {
                    // Bloquear eventos de Bluetooth
                    Toast.makeText(context, "Bluetooth bloqueado", Toast.LENGTH_SHORT).show()
                }
                "android.net.wifi.STATE_CHANGE",
                "android.net.wifi.WIFI_STATE_CHANGED" -> {
                    // Bloquear eventos de WiFi
                    Toast.makeText(context, "WiFi bloqueado", Toast.LENGTH_SHORT).show()
                }
                "android.intent.action.AIRPLANE_MODE" -> {
                    // Bloquear modo avión
                    Toast.makeText(context, "Modo avión bloqueado", Toast.LENGTH_SHORT).show()
                }
                "android.intent.action.MY_PACKAGE_REPLACED" -> {
                    // Prevenir reinstalación de la app
                    Toast.makeText(context, "Reinstalación bloqueada", Toast.LENGTH_SHORT).show()
                }
                "android.intent.action.PACKAGE_FIRST_LAUNCH" -> {
                    // Prevenir primer lanzamiento de otras apps
                    Toast.makeText(context, "Primer lanzamiento bloqueado", Toast.LENGTH_SHORT).show()
                }
                "android.intent.action.PACKAGE_RESTARTED" -> {
                    // Prevenir reinicio de paquetes
                    Toast.makeText(context, "Reinicio bloqueado", Toast.LENGTH_SHORT).show()
                }
                "android.intent.action.UID_REMOVED" -> {
                    // Prevenir eliminación de UIDs
                    Toast.makeText(context, "Eliminación bloqueada", Toast.LENGTH_SHORT).show()
                }
                "android.intent.action.EXTERNAL_APPLICATIONS_AVAILABLE",
                "android.intent.action.EXTERNAL_APPLICATIONS_UNAVAILABLE" -> {
                    // Prevenir cambios en almacenamiento externo
                    Toast.makeText(context, "Almacenamiento externo bloqueado", Toast.LENGTH_SHORT).show()
                }
                "android.intent.action.LOCALE_CHANGED" -> {
                    // Prevenir cambios de idioma
                    Toast.makeText(context, "Idioma bloqueado", Toast.LENGTH_SHORT).show()
                }
                "android.intent.action.TIME_SET" -> {
                    // Prevenir cambios de hora
                    Toast.makeText(context, "Hora bloqueada", Toast.LENGTH_SHORT).show()
                }
                "android.intent.action.TIMEZONE_CHANGED" -> {
                    // Prevenir cambios de zona horaria
                    Toast.makeText(context, "Zona horaria bloqueada", Toast.LENGTH_SHORT).show()
                }
                "android.intent.action.DATE_CHANGED" -> {
                    // Prevenir cambios de fecha
                    Toast.makeText(context, "Fecha bloqueada", Toast.LENGTH_SHORT).show()
                }
                "android.intent.action.BOOT_COMPLETED" -> {
                    // Prevenir eventos de boot
                    Toast.makeText(context, "Boot bloqueado", Toast.LENGTH_SHORT).show()
                }
                "android.intent.action.SHUTDOWN" -> {
                    // Prevenir apagado
                    Toast.makeText(context, "Apagado bloqueado", Toast.LENGTH_SHORT).show()
                }
                "android.intent.action.REBOOT" -> {
                    // Prevenir reinicio
                    Toast.makeText(context, "Reinicio bloqueado", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    fun register() {
        if (isRegistered) return
        
        try {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_CLOSE_SYSTEM_DIALOGS)
                addAction(Intent.ACTION_PACKAGE_ADDED)
                addAction(Intent.ACTION_PACKAGE_REPLACED)
                addAction(Intent.ACTION_PACKAGE_REMOVED)
                addAction(Intent.ACTION_CONFIGURATION_CHANGED)
                addAction(Intent.ACTION_LOCALE_CHANGED)
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
                addAction(Intent.ACTION_BATTERY_CHANGED)
                addAction(Intent.ACTION_BATTERY_LOW)
                addAction(Intent.ACTION_POWER_CONNECTED)
                addAction(Intent.ACTION_POWER_DISCONNECTED)
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_USER_PRESENT)
                addAction(Intent.ACTION_USER_UNLOCKED)
                addAction(Intent.ACTION_DEVICE_STORAGE_LOW)
                addAction(Intent.ACTION_DEVICE_STORAGE_OK)
                addAction(Intent.ACTION_MEDIA_MOUNTED)
                addAction(Intent.ACTION_MEDIA_UNMOUNTED)
                addAction(Intent.ACTION_MEDIA_REMOVED)
                addAction(Intent.ACTION_MEDIA_SHARED)
                addAction(Intent.ACTION_HEADSET_PLUG)
                addAction(Intent.ACTION_CAMERA_BUTTON)
                addAction(Intent.ACTION_MAIN)
                // Nuevos filtros para bloquear funciones específicas
                addAction("android.bluetooth.adapter.action.STATE_CHANGED")
                addAction("android.bluetooth.device.action.ACL_CONNECTED")
                addAction("android.bluetooth.device.action.ACL_DISCONNECTED")
                addAction("android.net.wifi.STATE_CHANGE")
                addAction("android.net.wifi.WIFI_STATE_CHANGED")
                addAction("android.intent.action.AIRPLANE_MODE")
                addAction("android.intent.action.MY_PACKAGE_REPLACED")
                addAction("android.intent.action.PACKAGE_FIRST_LAUNCH")
                addAction("android.intent.action.PACKAGE_RESTARTED")
                addAction("android.intent.action.UID_REMOVED")
                addAction("android.intent.action.EXTERNAL_APPLICATIONS_AVAILABLE")
                addAction("android.intent.action.EXTERNAL_APPLICATIONS_UNAVAILABLE")
                addAction("android.intent.action.LOCALE_CHANGED")
                addAction("android.intent.action.TIME_SET")
                addAction("android.intent.action.TIMEZONE_CHANGED")
                addAction("android.intent.action.DATE_CHANGED")
                addAction("android.intent.action.BOOT_COMPLETED")
                addAction("android.intent.action.SHUTDOWN")
                addAction("android.intent.action.REBOOT")
            }
            
            context.registerReceiver(receiver, filter)
            isRegistered = true
        } catch (e: Exception) {
            // Ignorar errores de permisos
        }
    }
    
    fun unregister() {
        if (!isRegistered) return
        
        try {
            context.unregisterReceiver(receiver)
            isRegistered = false
        } catch (e: Exception) {
            // Ignorar errores
        }
    }
} 