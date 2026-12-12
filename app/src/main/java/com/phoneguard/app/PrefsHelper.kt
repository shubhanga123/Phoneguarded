package com.phoneguard.app

import android.content.Context
import android.content.SharedPreferences

object PrefsHelper {
    private const val PREFS = "phone_guard_prefs"

    private fun prefs(ctx: Context): SharedPreferences =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun savePin(ctx: Context, pin: String) {
        prefs(ctx).edit().putString("pin", pin).apply()
    }

    fun getPin(ctx: Context): String =
        prefs(ctx).getString("pin", "") ?: ""

    fun saveCodeMode(ctx: Context, timeBased: Boolean) {
        prefs(ctx).edit().putBoolean("time_based_code", timeBased).apply()
    }

    fun isTimeBasedCode(ctx: Context): Boolean =
        prefs(ctx).getBoolean("time_based_code", false)

    fun saveTrustedNumbers(ctx: Context, numbers: Set<String>) {
        prefs(ctx).edit().putStringSet("trusted_numbers", numbers).apply()
    }

    fun getTrustedNumbers(ctx: Context): Set<String> =
        prefs(ctx).getStringSet("trusted_numbers", emptySet()) ?: emptySet()

    fun saveReturnMessage(ctx: Context, msg: String) {
        prefs(ctx).edit().putString("return_message", msg).apply()
    }

    fun getReturnMessage(ctx: Context): String =
        prefs(ctx).getString("return_message", "यो फोन हराएको छ। कृपया फिर्ता गर्नुहोस्।") ?: ""

    fun setSetupDone(ctx: Context, done: Boolean) {
        prefs(ctx).edit().putBoolean("setup_done", done).apply()
    }

    fun isSetupDone(ctx: Context): Boolean =
        prefs(ctx).getBoolean("setup_done", false)

    fun setLostModeActive(ctx: Context, active: Boolean) {
        prefs(ctx).edit().putBoolean("lost_mode_active", active).apply()
    }

    fun isLostModeActive(ctx: Context): Boolean =
        prefs(ctx).getBoolean("lost_mode_active", false)

    fun incrementWrongPinCount(ctx: Context): Int {
        val count = prefs(ctx).getInt("wrong_pin_count", 0) + 1
        prefs(ctx).edit().putInt("wrong_pin_count", count).apply()
        return count
    }

    fun resetWrongPinCount(ctx: Context) {
        prefs(ctx).edit().putInt("wrong_pin_count", 0).apply()
    }
}
