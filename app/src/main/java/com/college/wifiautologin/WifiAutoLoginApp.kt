package com.college.wifiautologin

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import java.util.concurrent.Executors

class WifiAutoLoginApp : Application() {

    private val executor = Executors.newSingleThreadExecutor()

    @Volatile
    var lastStatus: String = "Ready"
        private set

    var onStatusChanged: ((String) -> Unit)? = null

    override fun onCreate() {
        super.onCreate()
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_AUTO_LOGIN, true)) {
            WifiAutoLoginService.start(this)
        }
    }

    fun attemptLoginNow(onComplete: ((WifiPortalClient.LoginResult) -> Unit)? = null) {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val username = prefs.getString(KEY_USERNAME, "").orEmpty()
        val password = prefs.getString(KEY_PASSWORD, "").orEmpty()
        val wifiNetwork = findActiveWifiNetwork()
        attemptLogin(username, password, wifiNetwork, onComplete)
    }

    fun attemptLogin(
        username: String,
        password: String,
        wifiNetwork: Network?,
        onComplete: ((WifiPortalClient.LoginResult) -> Unit)? = null
    ) {
        updateStatus("Connecting to portal...")
        executor.execute {
            val result = WifiPortalClient.login(username, password, wifiNetwork)
            updateStatus(result.message)
            onComplete?.invoke(result)
        }
    }

    private fun findActiveWifiNetwork(): Network? {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        @Suppress("DEPRECATION")
        return cm.allNetworks.firstOrNull { network ->
            val caps = cm.getNetworkCapabilities(network)
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        }
    }

    private fun updateStatus(status: String) {
        lastStatus = status
        onStatusChanged?.invoke(status)
    }

    companion object {
        const val PREFS_NAME = "wifi_auto_login_prefs"
        const val KEY_USERNAME = "username"
        const val KEY_PASSWORD = "password"
        const val KEY_AUTO_LOGIN = "auto_login"
        const val KEY_COLLEGE_HOURS_ONLY = "college_hours_only"
    }
}
