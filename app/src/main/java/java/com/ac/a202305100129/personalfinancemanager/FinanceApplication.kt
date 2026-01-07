package com.ac.a202305100129.personalfinancemanager

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.ac.a202305100129.personalfinancemanager.util.PrefManager

class FinanceApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        val prefManager = PrefManager(this)
        val themeMode = prefManager.getThemeMode()
        AppCompatDelegate.setDefaultNightMode(themeMode)
    }
}
