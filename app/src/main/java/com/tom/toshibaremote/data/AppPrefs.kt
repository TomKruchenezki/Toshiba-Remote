package com.tom.toshibaremote.data

import android.content.Context

class AppPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("tom_toshiba_remote", Context.MODE_PRIVATE)

    init {
        migrateLegacyWhiteTv()
    }

    private fun migrateLegacyWhiteTv() {
        if (prefs.contains("white_paired")) return

        val legacyPaired = prefs.getBoolean("paired", false)
        val legacyHost = prefs.getString("host", null)

        prefs.edit()
            .putBoolean("white_paired", legacyPaired && !legacyHost.isNullOrBlank())
            .putString("white_host", legacyHost)
            .putString("white_name", if (!legacyHost.isNullOrBlank()) "Toshiba 65\"" else null)
            .apply()
    }

    var blackHost: String?
        get() = prefs.getString("black_host", null)
        set(value) = prefs.edit().putString("black_host", value).apply()

    var blackPaired: Boolean
        get() = prefs.getBoolean("black_paired", false)
        set(value) = prefs.edit().putBoolean("black_paired", value).apply()

    var blackName: String
        get() = prefs.getString("black_name", "Cellcom TV") ?: "Cellcom TV"
        set(value) = prefs.edit().putString("black_name", value).apply()

    var whiteHost: String?
        get() = prefs.getString("white_host", null)
        set(value) = prefs.edit().putString("white_host", value).apply()

    var whitePaired: Boolean
        get() = prefs.getBoolean("white_paired", false)
        set(value) = prefs.edit().putBoolean("white_paired", value).apply()

    var whiteName: String
        get() = prefs.getString("white_name", "Toshiba 65\"") ?: "Toshiba 65\""
        set(value) = prefs.edit().putString("white_name", value).apply()

    var remoteStyle: String
        get() = prefs.getString("remote_style", "WHITE") ?: "WHITE"
        set(value) = prefs.edit().putString("remote_style", value).apply()
}
