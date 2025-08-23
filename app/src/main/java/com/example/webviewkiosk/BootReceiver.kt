package com.example.androidkiosk

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper

class BootReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_PACKAGE_REPLACED -> {
                
                // Esperar un poco para que el sistema esté completamente listo
                Handler(Looper.getMainLooper()).postDelayed({
                    try {
                        // Iniciar la aplicación principal
                        val mainIntent = Intent(context, MainActivity::class.java)
                        mainIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        mainIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        mainIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        context.startActivity(mainIntent)
                        
                        // Iniciar también el servicio de kiosco
                        val serviceIntent = Intent(context, KioskService::class.java)
                        context.startService(serviceIntent)
                        
                    } catch (e: Exception) {
                        // Ignorar errores de inicio
                    }
                }, 3000) // Esperar 3 segundos para que el sistema esté listo
            }
        }
    }
} 