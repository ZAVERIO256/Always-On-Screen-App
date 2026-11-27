package com.zaverio.alwaysonscreen

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Saves charging state and requests the charging display when power is connected.
 * Android may block this background Activity launch on some OS/device versions;
 * the app must be tested on the target phone.
 */
class ChargingReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val connected = when (intent.action) {
            Intent.ACTION_POWER_CONNECTED -> true
            Intent.ACTION_POWER_DISCONNECTED -> false
            else -> return
        }

        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_IS_CHARGING, connected)
            .apply()

        if (connected) {
            try {
                val displayIntent = Intent(context, MainActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP
                    )
                    putExtra(MainActivity.EXTRA_STARTED_BY_CHARGER, true)
                }
                context.startActivity(displayIntent)
            } catch (error: Exception) {
                // Android background-launch restrictions can prevent this.
                Log.w(TAG, "Android did not allow the charging display to open", error)
            }
        }
    }

    companion object {
        const val PREFERENCES = "always_on_screen_preferences"
        const val KEY_IS_CHARGING = "is_charging"
        private const val TAG = "ChargingReceiver"
    }
}
