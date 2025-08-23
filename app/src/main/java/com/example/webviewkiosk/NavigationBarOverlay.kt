package com.example.androidkiosk

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.Toast

class NavigationBarOverlay(context: Context) : FrameLayout(context) {
    
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var isShowing = false
    
    init {
        // Configurar la vista para interceptar todos los toques en la barra de navegación
        setOnTouchListener { _, event ->
            // Interceptar todos los eventos de toque en la barra de navegación
            when (event.action) {
                MotionEvent.ACTION_DOWN,
                MotionEvent.ACTION_MOVE,
                MotionEvent.ACTION_UP -> {
                    // Mostrar mensaje de bloqueo
                    Toast.makeText(context, "Navegación bloqueada", Toast.LENGTH_SHORT).show()
                    // Consumir todos los eventos de toque
                    true
                }
                else -> false
            }
        }
    }
    
    fun show() {
        if (isShowing) return
        
        val params = WindowManager.LayoutParams().apply {
            width = WindowManager.LayoutParams.MATCH_PARENT
            height = 200 // Altura específica para la barra de navegación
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
                    or WindowManager.LayoutParams.FLAG_LAYOUT_IN_OVERSCAN)
            format = PixelFormat.TRANSLUCENT
            gravity = Gravity.BOTTOM or Gravity.START // Posicionar en la parte inferior
        }
        
        try {
            windowManager.addView(this, params)
            isShowing = true
        } catch (e: Exception) {
            // Ignorar errores de permisos
        }
    }
    
    fun hide() {
        if (!isShowing) return
        
        try {
            windowManager.removeView(this)
            isShowing = false
        } catch (e: Exception) {
            // Ignorar errores
        }
    }
    
    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        isShowing = false
    }
} 