package com.zaverio.alwaysonscreen

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var clock: TextView
    private lateinit var date: TextView
    private lateinit var chargingStatus: TextView
    private var chargingReceiverRegistered = false
    private var startedAutomaticallyByCharger = false

    private val chargingStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_POWER_CONNECTED -> showChargingState(true)
                Intent.ACTION_POWER_DISCONNECTED -> showChargingState(false)
            }
        }
    }

    private val clockUpdater = object : Runnable {
        override fun run() {
            val now = Date()
            clock.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
            date.text = SimpleDateFormat(
                "EEEE, dd MMMM yyyy",
                Locale.getDefault()
            ).format(now)
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startedAutomaticallyByCharger =
            intent.getBooleanExtra(EXTRA_STARTED_BY_CHARGER, false)

        // These APIs allow this Activity to wake the display and appear above
        // the keyguard when Android permits the Activity launch.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }

        window.setBackgroundDrawableResource(android.R.color.black)

        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(android.graphics.Color.BLACK)
            setPadding(24, 24, 24, 24)
        }

        clock = TextView(this).apply {
            text = "00:00"
            textSize = 76f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.WHITE)
            letterSpacing = 0.04f
        }

        date = TextView(this).apply {
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.LTGRAY)
            setPadding(0, 16, 0, 28)
        }

        chargingStatus = TextView(this).apply {
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.LTGRAY)
            setPadding(0, 8, 0, 28)
        }

        val brand = TextView(this).apply {
            text = "ALWAYS ON SCREEN"
            textSize = 11f
            gravity = Gravity.CENTER
            letterSpacing = 0.2f
            setTextColor(android.graphics.Color.GRAY)
        }

        root.addView(clock)
        root.addView(date)
        root.addView(chargingStatus)
        root.addView(brand)
        setContentView(root)

        showCurrentChargingState()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(EXTRA_STARTED_BY_CHARGER, false)) {
            startedAutomaticallyByCharger = true
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                setShowWhenLocked(true)
                setTurnScreenOn(true)
            }
            showCurrentChargingState()
        }
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(chargingStateReceiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(chargingStateReceiver, filter)
        }
        chargingReceiverRegistered = true
        showCurrentChargingState()
    }

    override fun onStop() {
        if (chargingReceiverRegistered) {
            unregisterReceiver(chargingStateReceiver)
            chargingReceiverRegistered = false
        }
        super.onStop()
    }

    private fun showCurrentChargingState() {
        val batteryIntent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val plugged = batteryIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL ||
            plugged != 0

        showChargingState(isCharging)
    }

    private fun showChargingState(isCharging: Boolean) {
        if (!::chargingStatus.isInitialized) return

        if (isCharging) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }

        chargingStatus.text = if (isCharging) {
            "CHARGER CONNECTED"
        } else {
            "CHARGER DISCONNECTED"
        }
        chargingStatus.setTextColor(
            if (isCharging) android.graphics.Color.rgb(128, 203, 196)
            else android.graphics.Color.LTGRAY
        )

        getSharedPreferences(
            ChargingReceiver.PREFERENCES,
            Context.MODE_PRIVATE
        ).edit().putBoolean(ChargingReceiver.KEY_IS_CHARGING, isCharging).apply()

        if (!isCharging && startedAutomaticallyByCharger) {
            handler.post { finishAndRemoveTask() }
        }
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacks(clockUpdater)
        handler.post(clockUpdater)
        showCurrentChargingState()
    }

    override fun onPause() {
        handler.removeCallbacks(clockUpdater)
        super.onPause()
    }

    override fun onDestroy() {
        handler.removeCallbacks(clockUpdater)
        super.onDestroy()
    }

    companion object {
        const val EXTRA_STARTED_BY_CHARGER = "started_by_charger"
    }
}
