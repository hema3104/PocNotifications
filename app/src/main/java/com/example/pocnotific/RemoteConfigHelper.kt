package com.example.pocnotific

import android.util.Log
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.firebase.remoteconfig.ConfigUpdate
import com.google.firebase.remoteconfig.ConfigUpdateListener
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException

object RemoteConfigHelper {

    private val remoteConfig = FirebaseRemoteConfig.getInstance()

    fun init(onConfigUpdated: () -> Unit) {

        val settings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(0) // testing
            .build()

        remoteConfig.setConfigSettingsAsync(settings)

        // fallback values
        remoteConfig.setDefaultsAsync(
            mapOf(
                "enable_local_notification" to true,
                "enable_push_notification" to true
            )
        )

        // Initial fetch
        remoteConfig.fetchAndActivate()
            .addOnCompleteListener {

                Log.d("REMOTE_CONFIG", "Initial Fetch Complete")

                onConfigUpdated()
            }

        // 🔥 Realtime updates listener
        remoteConfig.addOnConfigUpdateListener(object : ConfigUpdateListener {

            override fun onUpdate(configUpdate: ConfigUpdate) {

                Log.d("REMOTE_CONFIG", "Realtime update received")

                remoteConfig.fetchAndActivate().addOnCompleteListener {

                    Log.d("REMOTE_CONFIG", "Realtime config applied")

                    onConfigUpdated()
                }
            }

            override fun onError(error: FirebaseRemoteConfigException) {

                Log.e("REMOTE_CONFIG", "Update error: ${error.message}")
            }
        })
    }

    fun isLocalNotificationEnabled(): Boolean {
        return remoteConfig.getBoolean("enable_local_notification")
    }

    fun isPushNotificationEnabled(): Boolean {
        return remoteConfig.getBoolean("enable_push_notification")
    }
}