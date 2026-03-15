package com.example.pocnotific

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Create notification channel
        NotificationHelper.createNotificationChannel(this)

        // Request notification permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                1
            )
        }

        // Get FCM Token
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val token = task.result
                    Log.d("FCM_TOKEN", token ?: "Token null")
                } else {
                    Log.e("FCM", "Token failed: ${task.exception?.message}")
                }
            }

        // ✅ SUBSCRIBE USER TO MOVIES TOPIC
        FirebaseMessaging.getInstance().subscribeToTopic("movies")
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FCM_TOPIC", "Subscribed to movies topic")
                } else {
                    Log.e("FCM_TOPIC", "Subscription failed")
                }
            }

        // Initialize Remote Config
        RemoteConfigHelper.init {
            Log.d("REMOTE_CONFIG", "Config Updated")
        }

        setContent {
            ReminderScreen(this)
        }
    }
}