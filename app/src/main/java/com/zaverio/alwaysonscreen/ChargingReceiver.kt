package com.zaverio.alwaysonscreen

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Records charger connection changes so the app can restore the correct
 * charging state the next time its display is opened.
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
    }

    companion object {
        const val PREFERENCES = "always_on_screen_preferences"
        const val KEY_IS_CHARGING = "is_charging"
    }
}
