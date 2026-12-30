package com.college.wifiautologin

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = context.getSharedPreferences(WifiAutoLoginApp.PREFS_NAME, Context.MODE_PRIVATE)
            if (prefs.getBoolean(WifiAutoLoginApp.KEY_AUTO_LOGIN, true)) {
                WifiAutoLoginService.start(context)
            }
        }
    }
}
