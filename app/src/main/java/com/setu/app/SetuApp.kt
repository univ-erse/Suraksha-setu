package com.setu.app

import android.app.Application
import com.setu.app.service.AlertNotifications

class SetuApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AlertNotifications.ensureChannels(this)
    }
}
