package com.ac.a202305100129.personalfinancemanager.util

import android.content.Context
import android.content.SharedPreferences

class PrefManager(context: Context) {
    private val sharedPreferences: SharedPreferences
    private val editor: SharedPreferences.Editor

    init {
        sharedPreferences = context.getSharedPreferences("FinancePrefs", Context.MODE_PRIVATE)
        editor = sharedPreferences.edit()
    }

    fun saveBudget(budget: Float) {
        editor.putFloat("monthly_budget", budget)
        editor.apply()
    }

    fun getBudget(): Float {
        return sharedPreferences.getFloat("monthly_budget", 0f) // 默认预算为 0
    }


    fun saveThemeMode(mode: Int) {
        editor.putInt("theme_mode", mode)
        editor.apply()
    }

    fun getThemeMode(): Int {
        // -1 是 AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM 的值
        return sharedPreferences.getInt("theme_mode", -1)
    }

}
