package com.college.wifiautologin

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
            }
        }

        val usernameInput = findViewById<TextInputEditText>(R.id.usernameInput)
        val passwordInput = findViewById<TextInputEditText>(R.id.passwordInput)
        val autoLoginSwitch = findViewById<MaterialSwitch>(R.id.autoLoginSwitch)
        val collegeHoursSwitch = findViewById<MaterialSwitch>(R.id.collegeHoursSwitch)
        val saveButton = findViewById<MaterialButton>(R.id.saveButton)
        val connectNowButton = findViewById<MaterialButton>(R.id.connectNowButton)
        val statusText = findViewById<TextView>(R.id.statusText)

        val prefs = getSharedPreferences(WifiAutoLoginApp.PREFS_NAME, Context.MODE_PRIVATE)
        usernameInput.setText(prefs.getString(WifiAutoLoginApp.KEY_USERNAME, ""))
        passwordInput.setText(prefs.getString(WifiAutoLoginApp.KEY_PASSWORD, ""))
        autoLoginSwitch.isChecked = prefs.getBoolean(WifiAutoLoginApp.KEY_AUTO_LOGIN, true)
        collegeHoursSwitch.isChecked = prefs.getBoolean(WifiAutoLoginApp.KEY_COLLEGE_HOURS_ONLY, true)

        val app = application as WifiAutoLoginApp
        statusText.text = "Status: ${app.lastStatus}"
        app.onStatusChanged = { msg ->
            runOnUiThread {
                statusText.text = "Status: $msg"
            }
        }

        saveButton.setOnClickListener {
            val autoLogin = autoLoginSwitch.isChecked
            val collegeHoursOnly = collegeHoursSwitch.isChecked
            prefs.edit()
                .putString(WifiAutoLoginApp.KEY_USERNAME, usernameInput.text?.toString()?.trim().orEmpty())
                .putString(WifiAutoLoginApp.KEY_PASSWORD, passwordInput.text?.toString().orEmpty())
                .putBoolean(WifiAutoLoginApp.KEY_AUTO_LOGIN, autoLogin)
                .putBoolean(WifiAutoLoginApp.KEY_COLLEGE_HOURS_ONLY, collegeHoursOnly)
                .apply()

            if (autoLogin) {
                WifiAutoLoginService.start(this)
            } else {
                WifiAutoLoginService.stop(this)
            }
            statusText.text = "Status: Credentials saved."
        }

        connectNowButton.setOnClickListener {
            saveButton.performClick()
            app.attemptLoginNow()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        (application as? WifiAutoLoginApp)?.onStatusChanged = null
    }
}
