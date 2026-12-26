package com.example.campushub.service

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Message
import android.util.Log
import androidx.compose.runtime.R
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.campushub.CampusHubApplication
import com.example.campushub.MainActivity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class CampusFirebaseMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM_TOKEN", "Device FCM Token : $token")
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val title = remoteMessage.notification?.title ?: remoteMessage.data["title"] ?: "CampusHub"
        val message = remoteMessage.notification?.body ?: remoteMessage.data["message"]
        ?: "You have a new campus notification"
        showNotification(title, message, remoteMessage.data)
    }

    private fun showNotification(title: String, message: String, data: Map<String, String>) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            data.forEach { (key,value) -> putExtra(key,value) }
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT

        )

        val notification =
            NotificationCompat.Builder(this, CampusHubApplication.CAMPUS_NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(
                    com.example.campushub.R.mipmap.ic_launcher
                ).setContentTitle(title).setContentText(message).setPriority(
                NotificationCompat.PRIORITY_HIGH
            ).setAutoCancel(true).setContentIntent(pendingIntent).build()
        try {
            NotificationManagerCompat.from(this)
                .notify(System.currentTimeMillis().toInt(), notification)
        } catch (e: SecurityException) {
            Log.e("FCM", "Notification permission not granted yet: ${e.message}")
        }
    }

}