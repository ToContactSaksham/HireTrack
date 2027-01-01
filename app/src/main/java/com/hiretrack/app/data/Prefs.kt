package com.hiretrack.app.data

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Small user settings kept in SharedPreferences. */
class Prefs(context: Context) {
    private val store = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _weeklyGoal = MutableStateFlow(store.getInt("weekly_goal", 5))
    val weeklyGoal = _weeklyGoal.asStateFlow()

    fun setWeeklyGoal(value: Int) {
        store.edit().putInt("weekly_goal", value).apply()
        _weeklyGoal.value = value
    }

    /** The first account keeps the data saved before accounts existed. */
    @Synchronized
    fun databaseNameFor(userId: String): String {
        val owner = store.getString("first_user", null)
            ?: userId.also { store.edit().putString("first_user", it).apply() }
        return if (owner == userId) "hiretrack.db" else "hiretrack-$userId.db"
    }

    var themeMode: Int
        get() = store.getInt("theme", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        set(value) {
            store.edit().putInt("theme", value).apply()
            AppCompatDelegate.setDefaultNightMode(value)
        }

    var knownCards: Set<Int>
        get() = store.getStringSet("known_cards", emptySet()).orEmpty().map { it.toInt() }.toSet()
        set(value) {
            store.edit().putStringSet("known_cards", value.map { it.toString() }.toSet()).apply()
        }
}
