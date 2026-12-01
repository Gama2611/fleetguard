package com.fleetguard.app

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import com.fleetguard.app.data.AppDatabase
import com.fleetguard.app.data.SecureSettings

class FleetGuardApp : Application() {
    val db: AppDatabase by lazy { AppDatabase.build(this) }
    val settings: SecureSettings by lazy { SecureSettings(this) }
    val uiPrefs: SharedPreferences by lazy { getSharedPreferences("ui_prefs", Context.MODE_PRIVATE) }
}
