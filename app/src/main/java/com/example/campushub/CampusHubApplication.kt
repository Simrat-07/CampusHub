package com.example.campushub

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.campushub.worker.SyncEventsWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit

@HiltAndroidApp
class CampusHubApplication : Application(){
    override fun onCreate() {
        super.onCreate()
        scheduleEventSync()
        createNotificationChannel()
    }
    private fun scheduleEventSync(){
        val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).setRequiresBatteryNotLow(true).build()
        val request = PeriodicWorkRequestBuilder<SyncEventsWorker>(1, TimeUnit.HOURS).setConstraints(constraints).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork("sync_events",
            ExistingPeriodicWorkPolicy.KEEP,request)

    }
    companion object{
        const val CAMPUS_NOTIFICATION_CHANNEL_ID = "campus_notifications"
    }
    private fun createNotificationChannel(){
        if(Build.VERSION.SDK_INT>= Build.VERSION_CODES.O){
            val name = "Campus Notifications"
            val descriptionText = "Notifications for posts, likes and campus events"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(
                CAMPUS_NOTIFICATION_CHANNEL_ID,
                name,
                importance
            )
            channel.description = descriptionText

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(channel)
        }
    }
}
