package com.example.campushub.data.repository

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.campushub.CampusHubApplication
import com.example.campushub.MainActivity
import com.example.campushub.R
import com.example.campushub.model.CampusNotification
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

interface NotificationRepository {
    fun getNotifications(): Flow<List<CampusNotification>>
    suspend fun sendNotification(
        recipientId: String,
        type: String,
        title: String,
        message: String,
        targetRoute: String,
        deduplicationKey: String? = null,
        postId: String = ""
    )

    suspend fun removeEventNotifications(eventId: String)
    suspend fun removePostNotifications(postId: String)

    suspend fun markAsRead(notificationId: String)
    suspend fun markAllAsRead(notificationIds: List<String>)
}

class NotificationRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : NotificationRepository {
    override fun getNotifications(): Flow<List<CampusNotification>> = callbackFlow {
        val currentUser = auth.currentUser
        val currentUserId = currentUser?.uid
        val accountCreatedAt = currentUser?.metadata?.creationTimestamp ?: 0L
        if (currentUserId == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        var isInitialSnapshot = true
        val listener =
            firestore.collection("notifications").orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(50).addSnapshotListener { snapshots, exception ->
                if (exception != null) {
                    close(exception)
                    return@addSnapshotListener
                }
                if (snapshots != null) {
                    val myNotifications = snapshots.documents.mapNotNull { documentSnapshot ->
                        documentSnapshot.toObject(CampusNotification::class.java)
                            ?.copy(id = documentSnapshot.id)
                    }.filter { notification ->
                        (notification.recipientId == currentUserId || notification.recipientId == "ALL") &&
                            notification.senderId != currentUserId && notification.timestamp >= accountCreatedAt
                    }
                    if (!isInitialSnapshot) {
                        snapshots.documentChanges.filter { it.type == DocumentChange.Type.ADDED }
                            .forEach { change ->
                                val notif = change.document.toObject(CampusNotification::class.java)
                                val isForMe =
                                    (notif.recipientId == currentUserId || notif.recipientId == "ALL") &&
                                        notif.senderId != currentUserId && notif.timestamp >= accountCreatedAt
                                val isUnread = !notif.readBy.contains(currentUserId)
                                if (isForMe && isUnread) {
                                    showLocalNotification(
                                        notif.title,
                                        notif.message,
                                        notif.targetRoute
                                    )
                                }
                            }
                    }
                    isInitialSnapshot = false
                    trySend(myNotifications)
                }
            }
        awaitClose { listener.remove() }
    }

    override suspend fun sendNotification(
        recipientId: String,
        type: String,
        title: String,
        message: String,
        targetRoute: String,
        deduplicationKey: String?,
        postId: String
    ) {
        try {
            val user = auth.currentUser ?: return
            if (recipientId == user.uid) return
            val senderName = user.displayName?.ifBlank { null } ?: user.email?.substringBefore("@")
                ?.replaceFirstChar { it.uppercase() } ?: "Someone"
            val collection = firestore.collection("notifications")
            val docRef = if (deduplicationKey == null) collection.document()
                else collection.document(deduplicationKey)
            val notification = CampusNotification(
                id = docRef.id,
                recipientId = recipientId,
                senderId = user.uid,
                senderName = senderName,
                type = type,
                title = title,
                message = message,
                targetRoute = targetRoute,
                postId = postId,
                timestamp = System.currentTimeMillis(),
                readBy = emptyList()
            )
            if (deduplicationKey == null) {
                docRef.set(notification).await()
            } else {
                firestore.runTransaction { transaction ->
                    val existing = transaction.get(docRef)
                    if (!existing.exists()) transaction.set(docRef, notification)
                    Unit
                }.await()
            }
        } catch (e: Exception) {
            Log.e("Notifications", "Failed to send notification: ${e.message}")
        }
    }

    override suspend fun removeEventNotifications(eventId: String) {
        val notifications = firestore.collection("notifications")
            .whereEqualTo("targetRoute", "event_detail/$eventId")
            .get().await()
        notifications.documents.chunked(450).forEach { documents ->
            val batch = firestore.batch()
            documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
        }
    }

    override suspend fun removePostNotifications(postId: String) {
        val notifications = firestore.collection("notifications")
            .whereEqualTo("postId", postId)
            .get().await()
        notifications.documents.chunked(450).forEach { documents ->
            val batch = firestore.batch()
            documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
        }
    }

    override suspend fun markAsRead(notificationId: String) {
        val currentUserId = auth.currentUser?.uid ?: return
        try {
            firestore.collection("notifications").document(notificationId).update(
                "readBy",
                FieldValue.arrayUnion(currentUserId)
            ).await()
        } catch (e: Exception) {
            Log.e("Notifications", "Failed to mark read: ${e.message}")
        }
    }

    override suspend fun markAllAsRead(notificationIds: List<String>) {
        val currentUserId = auth.currentUser?.uid ?: return
        try {
            val batch = firestore.batch()
            notificationIds.forEach { id ->
                val ref = firestore.collection("notifications").document(id)
                batch.update(ref, "readBy", FieldValue.arrayUnion(currentUserId))
            }
            batch.commit().await()
        } catch (e: Exception) {
            Log.e("Notifications", "Failed to mark all read: ${e.message}")
        }
    }

    private fun showLocalNotification(title: String, message: String, targetRoute: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("target_screen", targetRoute)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            targetRoute.hashCode(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(
            context,
            CampusHubApplication.CAMPUS_NOTIFICATION_CHANNEL_ID
        ).setSmallIcon(R.mipmap.ic_launcher).setContentTitle(title).setContentText(message)
            .setPriority(
                NotificationCompat.PRIORITY_HIGH
            ).setAutoCancel(true).setContentIntent(pendingIntent).build()
        NotificationManagerCompat.from(context)
            .notify(System.currentTimeMillis().toInt(), notification)
    }
}
