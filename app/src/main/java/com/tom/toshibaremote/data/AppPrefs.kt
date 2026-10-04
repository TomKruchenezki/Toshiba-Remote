package com.tom.toshibaremote.data

import android.content.Context

class AppPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("tom_toshiba_remote", Context.MODE_PRIVATE)

    var host: String?
        get() = prefs.getString("host", null)
        set(value) = prefs.edit().putString("host", value).apply()

    var paired: Boolean
        get() = prefs.getBoolean("paired", false)
        set(value) = prefs.edit().putBoolean("paired", value).apply()

    var remoteStyle: String
        get() = prefs.getString("remote_style", "BLACK") ?: "BLACK"
        set(value) = prefs.edit().putString("remote_style", value).apply()
}
