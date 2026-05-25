package com.example.skillswap.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object NotificationChannels {
    const val SESSIONS = "skill_swap_sessions"
    const val REQUESTS = "skill_swap_requests"

    fun create(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channels = listOf(
            NotificationChannel(SESSIONS, "Session reminders", NotificationManager.IMPORTANCE_DEFAULT),
            NotificationChannel(REQUESTS, "Exchange requests", NotificationManager.IMPORTANCE_DEFAULT)
        )
        manager.createNotificationChannels(channels)
    }
}
