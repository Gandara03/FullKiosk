package com.example.androidkiosk

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Toast

class StatusBarOverlay(private val context: Context) {
    
    companion object {
        private const val TAG = "StatusBarOverlay"
    }
    
    private var windowManager: WindowManager? = null
    private var blockingView: View? = null
    private var isOverlayActive = false
    
    fun createStatusBarOverlay() {
        try {
            if (isOverlayActive) {
                Log.d(TAG, "Overlay ya está activo")
                return
            }
            
            Log.d(TAG, "Creando overlay para bloquear barra de estado")
            
            // Obtener el servicio WindowManager
            windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            
            // Configurar parámetros del overlay
            val layoutParams = WindowManager.LayoutParams().apply {
                width = WindowManager.LayoutParams.MATCH_PARENT
                height = 100 // altura pequeña para interceptar swipe
                type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                } else {
                    WindowManager.LayoutParams.TYPE_PHONE
                }
                flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                format = PixelFormat.TRANSLUCENT
                gravity = Gravity.TOP // Posicionar en la parte superior
            }
            
            // Crear la vista de bloqueo
            blockingView = View(context).apply {
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                
                // Interceptar todos los eventos de touch
                setOnTouchListener { _, event ->
                    Log.d(TAG, "Touch interceptado en overlay: ${event.action}")
                    true // Consumir el evento
                }
                
                // Interceptar gestos de swipe
                setOnClickListener {
                    Log.d(TAG, "Click interceptado en overlay")
                    Toast.makeText(context, "🔒 Barra de estado bloqueada", Toast.LENGTH_SHORT).show()
                }
            }
            
            // Agregar la vista al WindowManager
            windowManager?.addView(blockingView, layoutParams)
            isOverlayActive = true
            
            Log.d(TAG, "Overlay de barra de estado creado exitosamente")
            Toast.makeText(context, "🔒 Barra de estado bloqueada", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error creando overlay de barra de estado", e)
            Toast.makeText(context, "❌ Error bloqueando barra de estado", Toast.LENGTH_SHORT).show()
        }
    }
    
    fun removeStatusBarOverlay() {
        try {
            if (!isOverlayActive || blockingView == null) {
                Log.d(TAG, "Overlay no está activo")
                return
            }
            
            Log.d(TAG, "Removiendo overlay de barra de estado")
            
            // Remover la vista del WindowManager
            windowManager?.removeView(blockingView)
            blockingView = null
            isOverlayActive = false
            
            Log.d(TAG, "Overlay de barra de estado removido exitosamente")
            Toast.makeText(context, "✅ Barra de estado desbloqueada", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error removiendo overlay de barra de estado", e)
            Toast.makeText(context, "❌ Error desbloqueando barra de estado", Toast.LENGTH_SHORT).show()
        }
    }
    
    fun isOverlayActive(): Boolean {
        return isOverlayActive
    }
} 