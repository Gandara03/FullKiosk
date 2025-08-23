package com.example.androidkiosk

import android.content.Context
import android.util.Log
import android.widget.Toast

class SystemUIBlocker(private val context: Context) {
    
    companion object {
        private const val TAG = "SystemUIBlocker"
    }
    
    fun blockSystemUI() {
        try {
            Log.d(TAG, "Iniciando bloqueo de System UI")
            
            // Usar métodos nativos de Android para bloquear System UI
            blockSystemUINative()
            
            // Bloquear componentes específicos de System UI
            blockSystemUIComponents()
            
            Toast.makeText(context, "🔒 System UI bloqueado", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error bloqueando System UI", e)
            Toast.makeText(context, "❌ Error bloqueando System UI", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun blockSystemUINative() {
        try {
            Log.d(TAG, "Bloqueando System UI usando APIs nativas")
            
            // Usar ContentResolver para modificar configuraciones del sistema
            val contentResolver = context.contentResolver
            
            // Intentar bloquear configuraciones del sistema
            try {
                // Deshabilitar notificaciones del sistema
                android.provider.Settings.Global.putInt(contentResolver, "heads_up_notifications_enabled", 0)
                
                // Deshabilitar panel de notificaciones
                android.provider.Settings.Secure.putInt(contentResolver, "notification_panel_enabled", 0)
                
                // Deshabilitar configuración rápida
                android.provider.Settings.Secure.putInt(contentResolver, "qs_tiles_enabled", 0)
                
                // Deshabilitar gestos de navegación
                android.provider.Settings.Secure.putInt(contentResolver, "navigation_mode", 0)
                
                // Deshabilitar barra de navegación
                android.provider.Settings.Secure.putInt(contentResolver, "navigation_bar_enabled", 0)
                
                // Ocultar iconos de estado
                android.provider.Settings.System.putInt(contentResolver, "status_bar_icons", 0)
                
                // Ocultar porcentaje de batería
                android.provider.Settings.System.putInt(contentResolver, "status_bar_show_battery_percent", 0)
                
                Log.d(TAG, "Configuraciones del sistema bloqueadas")
                
            } catch (e: Exception) {
                Log.e(TAG, "Error bloqueando configuraciones del sistema", e)
            }
            
            // Intentar bloquear componentes específicos
            try {
                val packageManager = context.packageManager
                
                // Lista de componentes de System UI a deshabilitar
                val systemUIComponents = listOf(
                    "com.android.systemui.statusbar",
                    "com.android.systemui.notification",
                    "com.android.systemui.qs",
                    "com.android.systemui.volume",
                    "com.android.systemui.powerui",
                    "com.android.systemui.usb",
                    "com.android.systemui.media",
                    "com.android.systemui.screenshot",
                    "com.android.systemui.assist",
                    "com.android.systemui.edge",
                    "com.android.systemui.bubbles",
                    "com.android.systemui.pip",
                    "com.android.systemui.split",
                    "com.android.systemui.recents",
                    "com.android.systemui.overview",
                    "com.android.systemui.taskview",
                    "com.android.systemui.stack",
                    "com.android.systemui.dock",
                    "com.android.systemui.shelf",
                    "com.android.systemui.navbar"
                )
                
                systemUIComponents.forEach { component ->
                    try {
                        packageManager.setComponentEnabledSetting(
                            android.content.ComponentName(context, component),
                            android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                            android.content.pm.PackageManager.DONT_KILL_APP
                        )
                    } catch (e: Exception) {
                        // Ignorar errores de componentes que no existen
                    }
                }
                
                Log.d(TAG, "Componentes de System UI bloqueados")
                
            } catch (e: Exception) {
                Log.e(TAG, "Error bloqueando componentes de System UI", e)
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error en blockSystemUINative", e)
        }
    }
    

    
    private fun blockSystemUIComponents() {
        try {
            Log.d(TAG, "Bloqueando componentes adicionales de System UI")
            
            // Este método ya no es necesario porque blockSystemUINative maneja todo
            // Se mantiene por compatibilidad pero no hace nada adicional
            
        } catch (e: Exception) {
            Log.e(TAG, "Error en blockSystemUIComponents", e)
        }
    }
    
    fun unblockSystemUI() {
        try {
            Log.d(TAG, "Desbloqueando System UI")
            
            val contentResolver = context.contentResolver
            
            // Restaurar configuraciones del sistema
            try {
                android.provider.Settings.Global.putInt(contentResolver, "heads_up_notifications_enabled", 1)
                android.provider.Settings.Secure.putInt(contentResolver, "notification_panel_enabled", 1)
                android.provider.Settings.Secure.putInt(contentResolver, "qs_tiles_enabled", 1)
                android.provider.Settings.Secure.putInt(contentResolver, "navigation_mode", 1)
                android.provider.Settings.Secure.putInt(contentResolver, "navigation_bar_enabled", 1)
                android.provider.Settings.System.putInt(contentResolver, "status_bar_icons", 1)
                android.provider.Settings.System.putInt(contentResolver, "status_bar_show_battery_percent", 1)
                
                Log.d(TAG, "Configuraciones del sistema restauradas")
                
            } catch (e: Exception) {
                Log.e(TAG, "Error restaurando configuraciones del sistema", e)
            }
            
            Toast.makeText(context, "✅ System UI desbloqueado", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error desbloqueando System UI", e)
            Toast.makeText(context, "❌ Error desbloqueando System UI", Toast.LENGTH_SHORT).show()
        }
    }
} 