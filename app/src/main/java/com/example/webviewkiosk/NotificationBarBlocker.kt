package com.example.androidkiosk

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.util.Log

class NotificationBarBlocker(private val context: Context) {
    
    private var overlayView: View? = null
    private var windowManager: WindowManager? = null
    private var isShowing = false
    
    companion object {
        private const val TAG = "NotificationBarBlocker"
    }
    
    fun show() {
        if (isShowing) return
        
        try {
            windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            
            // Crear vista de bloqueo
            overlayView = FrameLayout(context).apply {
                setBackgroundColor(0x80000000.toInt()) // Semi-transparente
                isClickable = true
                isFocusable = true
                isFocusableInTouchMode = true
                
                // Interceptar todos los toques
                setOnTouchListener { _, _ -> true }
                setOnClickListener { }
                setOnLongClickListener { true }
            }
            
            // Configurar parámetros de ventana
            val params = WindowManager.LayoutParams().apply {
                width = WindowManager.LayoutParams.MATCH_PARENT
                height = 100 // Altura fija para la barra de notificaciones
                type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                } else {
                    WindowManager.LayoutParams.TYPE_PHONE
                }
                flags = (WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                        or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
                        or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                format = PixelFormat.TRANSLUCENT
                gravity = Gravity.TOP
                y = 0 // Posición en la parte superior
            }
            
            // Agregar vista a la ventana
            windowManager?.addView(overlayView, params)
            isShowing = true
            
            Log.d(TAG, "Blocker de barra de notificaciones mostrado")
            
        } catch (e: Exception) {
            Log.e(TAG, "Error mostrando blocker de notificaciones", e)
        }
    }
    
    fun hide() {
        if (!isShowing) return
        
        try {
            overlayView?.let { view ->
                windowManager?.removeView(view)
            }
            overlayView = null
            isShowing = false
            
            Log.d(TAG, "Blocker de barra de notificaciones oculto")
            
        } catch (e: Exception) {
            Log.e(TAG, "Error ocultando blocker de notificaciones", e)
        }
    }
    
    fun isVisible(): Boolean {
        return isShowing
    }
} 