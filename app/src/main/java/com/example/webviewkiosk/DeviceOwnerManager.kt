package com.example.androidkiosk

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.View
import android.widget.Toast
import android.os.Handler
import android.os.Looper

class DeviceOwnerManager(private val context: Context) {
    
    companion object {
        private const val TAG = "DeviceOwnerManager"
        private const val AUTO_PIN_DELAY = 2000L // 2 segundos
        private const val MAX_PIN_ATTEMPTS = 5
    }
    
    private lateinit var devicePolicyManager: DevicePolicyManager
    private lateinit var adminComponent: ComponentName
    private var autoPinAttempts = 0
    private var isAutoPinningEnabled = false
    
    fun initialize() {
        try {
            devicePolicyManager = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            adminComponent = ComponentName(context, DeviceAdminReceiver::class.java)
            
            Log.d(TAG, "DeviceOwnerManager inicializado")
            
            // Verificar si ya somos Device Owner y habilitar pinning automático
            if (isDeviceOwner()) {
                enableAutoPinning()
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error inicializando DeviceOwnerManager", e)
        }
    }
    
    fun isDeviceOwner(): Boolean {
        return try {
            devicePolicyManager.isDeviceOwnerApp(context.packageName)
        } catch (e: Exception) {
            Log.e(TAG, "Error verificando Device Owner", e)
            false
        }
    }
    
    fun isProfileOwner(): Boolean {
        return try {
            devicePolicyManager.isProfileOwnerApp(context.packageName)
        } catch (e: Exception) {
            Log.e(TAG, "Error verificando Profile Owner", e)
            false
        }
    }
    
    fun isAdminActive(): Boolean {
        return try {
            devicePolicyManager.isAdminActive(adminComponent)
        } catch (e: Exception) {
            Log.e(TAG, "Error verificando Device Admin", e)
            false
        }
    }
    
    fun enableLockTaskMode() {
        try {
            if (!isDeviceOwner()) {
                Log.w(TAG, "No es Device Owner, no se puede habilitar LockTaskMode")
                return
            }
            
            // Habilitar LockTaskMode para nuestra app
            devicePolicyManager.setLockTaskPackages(adminComponent, arrayOf(context.packageName))
            
            Log.d(TAG, "LockTaskMode habilitado para: ${context.packageName}")
            Toast.makeText(context, "🔒 LockTaskMode habilitado", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error habilitando LockTaskMode", e)
            Toast.makeText(context, "❌ Error habilitando LockTaskMode", Toast.LENGTH_SHORT).show()
        }
    }
    
    fun enableAutoPinning() {
        if (!isDeviceOwner()) {
            Log.w(TAG, "No es Device Owner, no se puede habilitar pinning automático")
            return
        }
        
        try {
            // Habilitar LockTaskMode primero
            enableLockTaskMode()
            
            // Configurar pinning automático
            isAutoPinningEnabled = true
            autoPinAttempts = 0
            
            Log.d(TAG, "Pinning automático habilitado")
            Toast.makeText(context, "🔒 Pinning automático habilitado", Toast.LENGTH_SHORT).show()
            
            // Iniciar pinning automático después de un delay
            Handler(Looper.getMainLooper()).postDelayed({
                startAutoPinning()
            }, AUTO_PIN_DELAY)
            
        } catch (e: Exception) {
            Log.e(TAG, "Error habilitando pinning automático", e)
        }
    }
    
    fun startAutoPinning() {
        if (!isAutoPinningEnabled || !isDeviceOwner()) {
            return
        }
        
        try {
            // Intentar entrar en LockTask automáticamente
            val intent = Intent(context, context.javaClass)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            
            // Usar startLockTask() directamente
            if (context is android.app.Activity) {
                context.startLockTask()
                Log.d(TAG, "Pinning automático iniciado exitosamente")
                Toast.makeText(context, "🔒 Aplicación anclada automáticamente", Toast.LENGTH_SHORT).show()
                return
            }
            
            // Si no es una Activity, programar reintento
            if (autoPinAttempts < MAX_PIN_ATTEMPTS) {
                autoPinAttempts++
                Log.d(TAG, "Reintento de pinning automático: $autoPinAttempts/$MAX_PIN_ATTEMPTS")
                
                Handler(Looper.getMainLooper()).postDelayed({
                    startAutoPinning()
                }, AUTO_PIN_DELAY * autoPinAttempts)
            } else {
                Log.w(TAG, "Máximo de intentos de pinning alcanzado")
                Toast.makeText(context, "⚠️ Pinning automático falló después de $MAX_PIN_ATTEMPTS intentos", Toast.LENGTH_LONG).show()
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error en pinning automático", e)
            
            // Reintentar si hay errores
            if (autoPinAttempts < MAX_PIN_ATTEMPTS) {
                autoPinAttempts++
                Handler(Looper.getMainLooper()).postDelayed({
                    startAutoPinning()
                }, AUTO_PIN_DELAY * autoPinAttempts)
            }
        }
    }
    
    fun forcePinning() {
        if (!isDeviceOwner()) {
            Log.w(TAG, "No es Device Owner, no se puede forzar pinning")
            return
        }
        
        try {
            // Forzar pinning inmediatamente
            if (context is android.app.Activity) {
                context.startLockTask()
                Log.d(TAG, "Pinning forzado exitosamente")
                Toast.makeText(context, "🔒 Navegación bloqueada", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error forzando pinning", e)
            Toast.makeText(context, "❌ Error forzando pinning", Toast.LENGTH_SHORT).show()
        }
    }
    
    fun disableStatusBar() {
        try {
            if (!isDeviceOwner()) {
                Log.w(TAG, "No es Device Owner, no se puede deshabilitar Status Bar")
                return
            }
            
            // Deshabilitar completamente la barra de estado
            devicePolicyManager.setStatusBarDisabled(adminComponent, true)
            
            Log.d(TAG, "Status Bar deshabilitada")
            Toast.makeText(context, "🔒 Barra de estado deshabilitada", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error deshabilitando Status Bar", e)
            Toast.makeText(context, "❌ Error deshabilitando Status Bar", Toast.LENGTH_SHORT).show()
        }
    }
    
    fun enableStatusBar() {
        try {
            if (!isDeviceOwner()) {
                Log.w(TAG, "No es Device Owner, no se puede habilitar Status Bar")
                return
            }
            
            // Habilitar la barra de estado
            devicePolicyManager.setStatusBarDisabled(adminComponent, false)
            
            Log.d(TAG, "Status Bar habilitada")
            Toast.makeText(context, "✅ Barra de estado habilitada", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error habilitando Status Bar", e)
            Toast.makeText(context, "❌ Error habilitando Status Bar", Toast.LENGTH_SHORT).show()
        }
    }
    
    fun setSystemUiVisibility(view: View) {
        try {
            // Configurar System UI para modo inmersivo completo
            view.systemUiVisibility = (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                    View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
            
            Log.d(TAG, "System UI configurado para modo inmersivo")
            
        } catch (e: Exception) {
            Log.e(TAG, "Error configurando System UI", e)
        }
    }
    
    fun disableKeyguardFeatures() {
        try {
            if (!isDeviceOwner()) {
                Log.w(TAG, "No es Device Owner, no se pueden deshabilitar características del Keyguard")
                return
            }
            
            // Deshabilitar características del Keyguard
            devicePolicyManager.setKeyguardDisabled(adminComponent, true)
            
            Log.d(TAG, "Keyguard deshabilitado")
            Toast.makeText(context, "🔒 Keyguard deshabilitado", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error deshabilitando Keyguard", e)
            Toast.makeText(context, "❌ Error deshabilitando Keyguard", Toast.LENGTH_SHORT).show()
        }
    }
    
    fun enableKeyguardFeatures() {
        try {
            if (!isDeviceOwner()) {
                Log.w(TAG, "No es Device Owner, no se pueden habilitar características del Keyguard")
                return
            }
            
            // Habilitar características del Keyguard
            devicePolicyManager.setKeyguardDisabled(adminComponent, false)
            
            Log.d(TAG, "Keyguard habilitado")
            Toast.makeText(context, "✅ Keyguard habilitado", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error habilitando Keyguard", e)
            Toast.makeText(context, "❌ Error habilitando Keyguard", Toast.LENGTH_SHORT).show()
        }
    }
    
    fun disableCamera() {
        try {
            if (!isDeviceOwner()) {
                Log.w(TAG, "No es Device Owner, no se puede deshabilitar cámara")
                return
            }
            
            // Deshabilitar cámara
            devicePolicyManager.setCameraDisabled(adminComponent, true)
            
            Log.d(TAG, "Cámara deshabilitada")
            Toast.makeText(context, "🔒 Cámara deshabilitada", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error deshabilitando cámara", e)
            Toast.makeText(context, "❌ Error deshabilitando cámara", Toast.LENGTH_SHORT).show()
        }
    }
    
    fun enableCamera() {
        try {
            if (!isDeviceOwner()) {
                Log.w(TAG, "No es Device Owner, no se puede habilitar cámara")
                return
            }
            
            // Habilitar cámara
            devicePolicyManager.setCameraDisabled(adminComponent, false)
            
            Log.d(TAG, "Cámara habilitada")
            Toast.makeText(context, "✅ Cámara habilitada", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error habilitando cámara", e)
            Toast.makeText(context, "❌ Error habilitando cámara", Toast.LENGTH_SHORT).show()
        }
    }
    
    fun setMaximumTimeToLock() {
        try {
            if (!isDeviceOwner()) {
                Log.w(TAG, "No es Device Owner, no se puede configurar tiempo de bloqueo")
                return
            }
            
            // Configurar tiempo máximo antes del bloqueo (0 = nunca)
            devicePolicyManager.setMaximumTimeToLock(adminComponent, 0)
            
            Log.d(TAG, "Tiempo de bloqueo configurado a nunca")
            Toast.makeText(context, "🔒 Pantalla nunca se bloqueará", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error configurando tiempo de bloqueo", e)
            Toast.makeText(context, "❌ Error configurando tiempo de bloqueo", Toast.LENGTH_SHORT).show()
        }
    }
    
    fun configureDeviceForKiosk() {
        if (!isDeviceOwner()) {
            Log.w(TAG, "No es Device Owner, no se puede configurar dispositivo para kiosko")
            return
        }
        
        try {
            // Configurar dispositivo para modo kiosko completo
            disableStatusBar()
            disableKeyguardFeatures()
            setMaximumTimeToLock()
            enableLockTaskMode()
            
            Log.d(TAG, "Dispositivo configurado para modo kiosko")
            Toast.makeText(context, "🔒 Dispositivo configurado para kiosko", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error configurando dispositivo para kiosko", e)
        }
    }
    
    fun showDeviceOwnerInfo() {
        val info = """
            🔍 INFORMACIÓN DE DEVICE OWNER:
            
            👑 Device Owner: ${isDeviceOwner()}
            👤 Profile Owner: ${isProfileOwner()}
            🔒 Device Admin: ${isAdminActive()}
            🔒 Pinning Automático: ${isAutoPinningEnabled}
            
            📱 Package: ${context.packageName}
            🏷️ Component: ${adminComponent.flattenToString()}
            
            💡 Para convertir en Device Owner:
            1. Restaurar a fábrica
            2. Instalar la app
            3. Ejecutar: adb shell dpm set-device-owner ${context.packageName}/.DeviceAdminReceiver
            4. Reiniciar dispositivo
        """.trimIndent()
        
        Log.d(TAG, info)
        Toast.makeText(context, "🔍 Info: ${if (isDeviceOwner()) "Device Owner" else "Device Admin"}", Toast.LENGTH_LONG).show()
    }
} 