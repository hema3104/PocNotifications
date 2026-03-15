package com.example.pocnotific

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val message = intent.getStringExtra("message") ?: "Reminder"

        NotificationHelper.showNotification(
            context,
            message
        )
    }
}