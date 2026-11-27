package com.zaverio.alwaysonscreen

import android.app.Activity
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

    private val clockUpdater = object : Runnable {
        override fun run() {
            val now = Date()

            clock.text = SimpleDateFormat(
                "HH:mm",
                Locale.getDefault()
            ).format(now)

            date.text = SimpleDateFormat(
                "EEEE, dd MMMM yyyy",
                Locale.getDefault()
            ).format(now)

            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setBackgroundDrawableResource(android.R.color.black)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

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
            setPadding(0, 16, 0, 40)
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
        root.addView(brand)

        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacks(clockUpdater)
        handler.post(clockUpdater)
    }

    override fun onPause() {
        handler.removeCallbacks(clockUpdater)
        super.onPause()
    }

    override fun onDestroy() {
        handler.removeCallbacks(clockUpdater)
        super.onDestroy()
    }
}
