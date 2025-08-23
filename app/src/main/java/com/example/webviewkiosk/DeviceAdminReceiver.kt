package com.example.androidkiosk

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast

class DeviceAdminReceiver : DeviceAdminReceiver() {
    
    companion object {
        private const val TAG = "DeviceAdminReceiver"
    }
    
    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.d(TAG, "Device Admin habilitado")
        Toast.makeText(context, "🔒 Device Admin activado - Permisos concedidos", Toast.LENGTH_LONG).show()
    }
    
    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.d(TAG, "Device Admin deshabilitado")
        Toast.makeText(context, "⚠️ Device Admin desactivado - La aplicación no funcionará correctamente", Toast.LENGTH_LONG).show()
    }
    
    override fun onPasswordChanged(context: Context, intent: Intent) {
        super.onPasswordChanged(context, intent)
        Log.d(TAG, "Contraseña cambiada")
        Toast.makeText(context, "🔐 Contraseña cambiada", Toast.LENGTH_SHORT).show()
    }
    
    override fun onPasswordFailed(context: Context, intent: Intent) {
        super.onPasswordFailed(context, intent)
        Log.d(TAG, "Contraseña incorrecta")
        Toast.makeText(context, "❌ Contraseña incorrecta", Toast.LENGTH_SHORT).show()
    }
    
    override fun onPasswordSucceeded(context: Context, intent: Intent) {
        super.onPasswordSucceeded(context, intent)
        Log.d(TAG, "Contraseña correcta")
        Toast.makeText(context, "✅ Contraseña correcta", Toast.LENGTH_SHORT).show()
    }
    
    // Métodos específicos para Device Owner
    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        super.onProfileProvisioningComplete(context, intent)
        Log.d(TAG, "Perfil de Device Owner completado")
        Toast.makeText(context, "👑 Device Owner configurado exitosamente", Toast.LENGTH_LONG).show()
    }
    
    override fun onLockTaskModeEntering(context: Context, intent: Intent, pkg: String) {
        super.onLockTaskModeEntering(context, intent, pkg)
        Log.d(TAG, "LockTaskMode entrando: $pkg")
        Toast.makeText(context, "🔒 Modo kiosko activado", Toast.LENGTH_SHORT).show()
    }
    
    override fun onLockTaskModeExiting(context: Context, intent: Intent) {
        super.onLockTaskModeExiting(context, intent)
        Log.d(TAG, "LockTaskMode saliendo")
        Toast.makeText(context, "🔓 Modo kiosko desactivado", Toast.LENGTH_SHORT).show()
    }
} 