package com.example.androidkiosk

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Handler
import android.os.Looper
import android.util.Log
import kotlinx.coroutines.*

class NetworkManager(private val context: Context) {
    
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val handler = Handler(Looper.getMainLooper())
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var isNetworkAvailable = false
    private var onNetworkReady: (() -> Unit)? = null
    private var checkInterval = 1000L // 1 segundo
    private var maxWaitTime = 30000L // 30 segundos máximo
    
    companion object {
        private const val TAG = "NetworkManager"
    }
    
    fun waitForNetwork(onReady: () -> Unit) {
        onNetworkReady = onReady
        
        // Verificar si ya hay conexión
        if (isNetworkConnected()) {
            Log.d(TAG, "Red ya disponible, ejecutando callback inmediatamente")
            onReady()
            return
        }
        
        Log.d(TAG, "Esperando conexión de red...")
        
        // Configurar callback para cambios de red
        networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                Log.d(TAG, "Red disponible: $network")
                isNetworkAvailable = true
                handler.post {
                    onNetworkReady?.invoke()
                }
            }
            
            override fun onLost(network: Network) {
                Log.d(TAG, "Red perdida: $network")
                isNetworkAvailable = false
            }
            
            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                Log.d(TAG, "Capacidades de red cambiadas: $networkCapabilities")
            }
        }
        
        // Registrar callback
        val networkRequest = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
            .build()
        
        connectivityManager.registerNetworkCallback(networkRequest, networkCallback!!)
        
        // Iniciar verificación periódica como respaldo
        startPeriodicCheck()
        
        // Timeout después de 30 segundos
        handler.postDelayed({
            if (!isNetworkAvailable) {
                Log.w(TAG, "Timeout esperando red, ejecutando callback de todas formas")
                onNetworkReady?.invoke()
            }
        }, maxWaitTime)
    }
    
    private fun startPeriodicCheck() {
        val runnable = object : Runnable {
            override fun run() {
                if (!isNetworkAvailable && isNetworkConnected()) {
                    Log.d(TAG, "Red detectada por verificación periódica")
                    isNetworkAvailable = true
                    onNetworkReady?.invoke()
                } else if (!isNetworkAvailable) {
                    handler.postDelayed(this, checkInterval)
                }
            }
        }
        handler.postDelayed(runnable, checkInterval)
    }
    
    private fun isNetworkConnected(): Boolean {
        val activeNetwork = connectivityManager.activeNetwork
        if (activeNetwork != null) {
            val networkCapabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
            return networkCapabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        }
        return false
    }
    
    fun isNetworkAvailable(): Boolean {
        return isNetworkAvailable || isNetworkConnected()
    }
    
    fun cleanup() {
        networkCallback?.let { callback ->
            try {
                connectivityManager.unregisterNetworkCallback(callback)
            } catch (e: Exception) {
                Log.e(TAG, "Error al desregistrar callback de red", e)
            }
        }
        networkCallback = null
        onNetworkReady = null
    }
} 