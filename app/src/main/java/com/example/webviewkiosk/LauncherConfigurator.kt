package com.example.androidkiosk

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.widget.Toast

class LauncherConfigurator(private val context: Context) {
    
    fun configureAsDefaultLauncher() {
        try {
            // Abrir directamente la configuración de launcher
            openLauncherSettings()
        } catch (e: Exception) {
            // Si falla, mostrar instrucciones manuales
            showManualInstructions()
        }
    }
    
    private fun openLauncherSettings() {
        try {
            // Intentar abrir configuración de launcher directamente
            val intent = Intent(Settings.ACTION_HOME_SETTINGS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            
            Toast.makeText(
                context,
                "Selecciona 'Web View Kiosk' como launcher por defecto",
                Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            // Si no funciona, intentar con configuración general
            try {
                val intent = Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                
                Toast.makeText(
                    context,
                    "Ve a 'Configuración de aplicaciones' > Busca 'Aplicación de inicio' y selecciona 'Web View Kiosk'",
                    Toast.LENGTH_LONG
                ).show()
            } catch (e2: Exception) {
                showManualInstructions()
            }
        }
    }
    
    private fun showManualInstructions() {
        Toast.makeText(
            context,
            "Configuración manual:\n1. Ve a Configuración\n2. Aplicaciones\n3. Configuración de aplicaciones\n4. Aplicación de inicio\n5. Selecciona 'Web View Kiosk'",
            Toast.LENGTH_LONG
        ).show()
    }
    
    fun isDefaultLauncher(): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_MAIN)
            intent.addCategory(Intent.CATEGORY_HOME)
            val resolveInfo = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            resolveInfo?.activityInfo?.packageName == context.packageName
        } catch (e: Exception) {
            false
        }
    }
    
    fun forceDefaultLauncher() {
        try {
            // Intentar forzar la configuración como launcher por defecto
            val intent = Intent(Intent.ACTION_MAIN)
            intent.addCategory(Intent.CATEGORY_HOME)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            context.startActivity(intent)
        } catch (e: Exception) {
            // Si falla, mostrar instrucciones
            showManualInstructions()
        }
    }
    
    fun openSettingsDirectly() {
        try {
            // Abrir configuración general
            val intent = Intent(Settings.ACTION_SETTINGS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            
            Toast.makeText(
                context,
                "Ve a: Aplicaciones > Configuración de aplicaciones > Aplicación de inicio > Selecciona 'Web View Kiosk'",
                Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            showManualInstructions()
        }
    }
} 