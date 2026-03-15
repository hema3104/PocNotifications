package com.example.pocnotific

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.messaging.FirebaseMessaging

@Composable
fun ReminderScreen(context: Context) {

    var message by remember { mutableStateOf("") }

    // Remote config state
    var localEnabled by remember { mutableStateOf(true) }
    var pushEnabled by remember { mutableStateOf(true) }

    // Toggle state
    var isSubscribed by remember { mutableStateOf(false) }

    // Runs when screen loads
    LaunchedEffect(Unit) {
        localEnabled = RemoteConfigHelper.isLocalNotificationEnabled()
        pushEnabled = RemoteConfigHelper.isPushNotificationEnabled()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = "Notification Demo",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text("Notification Message") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Local notification
        Button(
            onClick = {
                if (message.isNotEmpty()) {
                    scheduleNotification(context, message)
                }
            },
            enabled = localEnabled
        ) {
            Text("Local Notification (10s)")
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Push notification
        Button(
            onClick = {
                Toast.makeText(
                    context,
                    "Send push notification from Firebase Console (Topic: movies)",
                    Toast.LENGTH_LONG
                ).show()
            },
            enabled = pushEnabled
        ) {
            Text("Push Notification")
        }

        Spacer(modifier = Modifier.height(40.dp))

        // MOVIE NOTIFICATION TOGGLE
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = "Movie Notifications",
                style = MaterialTheme.typography.bodyLarge
            )

            Switch(
                checked = isSubscribed,
                onCheckedChange = { checked ->

                    isSubscribed = checked

                    if (checked) {

                        FirebaseMessaging.getInstance()
                            .subscribeToTopic("movies")

                        Toast.makeText(
                            context,
                            "Subscribed to Movies notifications",
                            Toast.LENGTH_SHORT
                        ).show()

                    } else {

                        FirebaseMessaging.getInstance()
                            .unsubscribeFromTopic("movies")

                        Toast.makeText(
                            context,
                            "Unsubscribed from Movies notifications",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            )
        }
    }
}

fun scheduleNotification(context: Context, message: String) {

    val intent = Intent(context, NotificationReceiver::class.java)
    intent.putExtra("message", message)

    val pendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    val triggerTime = System.currentTimeMillis() + 10000

    alarmManager.set(
        AlarmManager.RTC_WAKEUP,
        triggerTime,
        pendingIntent
    )

    Toast.makeText(
        context,
        "Local notification scheduled",
        Toast.LENGTH_SHORT
    ).show()
}