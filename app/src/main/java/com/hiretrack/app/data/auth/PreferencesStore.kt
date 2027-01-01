package com.hiretrack.app.data.auth

import android.content.Context

class PreferencesStore(context: Context) : KeyValueStore {
    private val prefs = context.getSharedPreferences("accounts", Context.MODE_PRIVATE)
    override fun get(key: String): String? = prefs.getString(key, null)
    override fun put(key: String, value: String?) {
        prefs.edit().putString(key, value).apply()
    }
}
