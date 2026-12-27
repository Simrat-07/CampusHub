package com.example.campushub.data.repository

import com.example.campushub.data.local.EventDao
import com.example.campushub.data.local.toCampusEvent
import com.example.campushub.data.local.toEntity
import com.example.campushub.data.network.CampusHubAPIService
import com.example.campushub.data.network.toCampusEvent
import com.example.campushub.data.network.toEventEntity
import com.example.campushub.model.CampusEvent
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import com.google.firebase.firestore.Source
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

interface EventsRepository {
    fun getEvents():
            Flow<List<CampusEvent>>
    suspend fun refreshEvents()

    fun getEventById(id: String): Flow<CampusEvent?>
    fun searchEvents(query : String): Flow<List<CampusEvent>>
    suspend fun createEvent(
        title: String,
        date: String,
        location: String,
        category: String,
        description: String,
        imageUrl: String? = null
    ): Result<Unit> = Result.success(Unit)
    suspend fun deleteEvent(eventId: String): Result<Unit> = Result.success(Unit)
    suspend fun toggleRsvp(eventId: String): Result<Unit> = Result.success(Unit)
}
class EventsRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val eventDao: EventDao,
    private val notificationRepository: NotificationRepository
) : EventsRepository{
    // Room is the observable source for the list. Firestore updates its cache.
    override fun getEvents(): Flow<List<CampusEvent>> = channelFlow {
        launch {
            observeRemoteEvents().retryWhen { _, attempt ->
                delay(minOf(30_000L, 1_000L * (attempt.coerceAtMost(5) + 1)))
                true
            }.collect { events ->
                eventDao.replaceEvents(events.map { it.toEntity() })
            }
        }
        eventDao.getEvents().collect { entities ->
            send(entities.map { it.toCampusEvent() })
        }
    }

    private fun observeRemoteEvents(): Flow<List<CampusEvent>> = callbackFlow {
        val listener = firestore.collection("events")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    // Keep the Room cache available when Firestore is unreachable.
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot == null || snapshot.metadata.isFromCache || snapshot.metadata.hasPendingWrites()) {
                    return@addSnapshotListener
                }
                val events = snapshot.documents.mapNotNull { document ->
                    document.toObject(CampusEvent::class.java)?.copy(id = document.id)
                }
                trySend(events)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun refreshEvents() {
        val snapshot = firestore.collection("events")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get(Source.SERVER).await()
        val events = snapshot.documents.mapNotNull { document ->
            document.toObject(CampusEvent::class.java)?.copy(id = document.id)
        }
        eventDao.replaceEvents(events.map { it.toEntity() })
    }

    override fun getEventById(id: String): Flow<CampusEvent?> = callbackFlow {
        val listener = firestore.collection("events").document(id).addSnapshotListener { snapshot, exception ->
            if (exception!=null){
                close(exception)
                return@addSnapshotListener
            }
            if (snapshot!=null && snapshot.exists()){
                val event = snapshot.toObject(CampusEvent::class.java)?.copy(id = snapshot.id)
                trySend(event)
            } else{
                trySend(null)
            }
        }
        awaitClose { listener.remove() }
    }

    override fun searchEvents(query: String): Flow<List<CampusEvent>> {
        return getEvents().map { events ->
            events.filter { event ->
                event.title.contains(query, ignoreCase = true) ||
                        event.location.contains(query, ignoreCase = true) ||
                        event.category.contains(query, ignoreCase = true) ||
                        event.description.contains(query, ignoreCase = true)
            }
        }
    }

    override suspend fun createEvent(
        title: String,
        date: String,
        location: String,
        category: String,
        description: String,
        imageUrl: String?
    ): Result<Unit> {
        return try {
            val user = auth.currentUser
            val authorName = user?.displayName?.ifBlank {
                user.email?.substringBefore("@")
            } ?: "CampusHub User"
            val timestamp = System.currentTimeMillis()
            val newEvent = hashMapOf(
                "title" to title,
                "date" to date,
                "location" to location,
                "category" to category,
                "description" to description,
                "imageUrl" to imageUrl,
                "authorId" to (user?.uid ?: ""),
                "authorName" to authorName,
                "timestamp" to timestamp
            )
            val docRef = firestore.collection("events").add(newEvent).await()
            eventDao.insertEvents(
                listOf(
                    CampusEvent(
                        id = docRef.id,
                        title = title,
                        date = date,
                        location = location,
                        category = category,
                        description = description,
                        imageUrl = imageUrl,
                        authorId = user?.uid ?: "",
                        authorName = authorName,
                        timestamp = timestamp
                    ).toEntity()
                )
            )
            notificationRepository.sendNotification(
                recipientId = "ALL",
                type = "NEW_EVENT",
                title = "New Event: $title 🎉",
                message = "$authorName created an event on $date at $location",
                targetRoute = "event_detail/${docRef.id}"
            )
            Result.success(Unit)
        } catch (e: Exception){
            Result.failure(e)
        }
    }
    override suspend fun deleteEvent(eventId: String): Result<Unit> {
        return try {
            firestore.collection("events").document(eventId).delete().await()
            try {
                notificationRepository.removeEventNotifications(eventId)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.w("EventsRepository", "Event deleted; notification cleanup failed", e)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    override suspend fun toggleRsvp(eventId: String): Result<Unit> {
        return try {
            val currentUserId = auth.currentUser?.uid
                ?: return Result.failure(Exception("User not authenticated"))
            val eventRef = firestore.collection("events").document(eventId)
            val snapshot = eventRef.get().await()
            val event = snapshot.toObject(CampusEvent::class.java)
            val currentAttendees = snapshot.toObject(CampusEvent::class.java)?.attendees ?: emptyList()
            val alreadyAttending = currentAttendees.contains(currentUserId)

            val update = if (currentAttendees.contains(currentUserId)) {
                FieldValue.arrayRemove(currentUserId)
            } else {
                FieldValue.arrayUnion(currentUserId)
            }

            eventRef.update("attendees", update).await()
            if (!alreadyAttending && event!=null && event.authorId.isNotBlank()){
                val attendeeName = auth.currentUser?.displayName?.ifBlank { null }
                    ?: auth.currentUser?.email?.substringBefore("@")?.replaceFirstChar { it.uppercase() }
                    ?: "A student"
                notificationRepository.sendNotification(
                    recipientId = event.authorId,
                    type = "EVENT_RSVP",
                    title = "New Registration! 🎟️",
                    message = "$attendeeName registered for ${event.title}",
                    targetRoute = "event_detail/$eventId",
                    deduplicationKey = "rsvp_${eventId}_${currentUserId}"
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
