package com.example.androidkiosk

import android.app.Activity
import android.content.Context
import android.os.Build
import android.util.Log
import android.view.View
import android.view.WindowManager

class KioskModeManager(private val context: Context) {
    
    fun enableKioskMode() {
        try {
            if (context is Activity) {
                val activity = context
            
            // Configurar pantalla completa
                activity.window.setFlags(
                    WindowManager.LayoutParams.FLAG_FULLSCREEN,
                    WindowManager.LayoutParams.FLAG_FULLSCREEN
                )
                
                // Ocultar barra de navegación
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                    activity.window.decorView.systemUiVisibility = (
                        View.SYSTEM_UI_FLAG_FULLSCREEN or
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                        View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    )
                }
                
                // Mantener pantalla encendida
                    activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    
                // Bloquear teclas de hardware
                activity.window.addFlags(WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD)
                activity.window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
                activity.window.addFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
                
                Log.d("KioskModeManager", "Modo kiosk habilitado")
                    }
                } catch (e: Exception) {
            Log.e("KioskModeManager", "Error habilitando modo kiosk", e)
        }
    }
    
    fun disableKioskMode() {
        try {
            if (context is Activity) {
                val activity = context
                
                // Restaurar UI normal
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD)
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
                
                // Restaurar barra de navegación
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                    activity.window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
                }
                
                Log.d("KioskModeManager", "Modo kiosk deshabilitado")
                    }
                } catch (e: Exception) {
            Log.e("KioskModeManager", "Error deshabilitando modo kiosk", e)
        }
    }
} 