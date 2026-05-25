package com.example.skillswap

import android.app.Application
import com.example.skillswap.notifications.NotificationChannels

class SkillSwapApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationChannels.create(this)
    }
}
