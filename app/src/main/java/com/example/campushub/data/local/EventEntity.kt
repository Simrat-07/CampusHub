package com.example.campushub.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.campushub.model.CampusEvent
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val date: String,
    val location: String,
    val category: String,
    @ColumnInfo(defaultValue = "''") val description: String = "",
    val imageUrl: String? = null,
    @ColumnInfo(defaultValue = "''") val authorId: String = "",
    @ColumnInfo(defaultValue = "''") val authorName: String = "",
    @ColumnInfo(defaultValue = "0") val timestamp: Long = 0,
    @ColumnInfo(defaultValue = "'[]'") val attendeesJson: String = "[]"
)

fun EventEntity.toCampusEvent(): CampusEvent = CampusEvent(
    id = id,
    title = title,
    date = date,
    location = location,
    category = category,
    description = description,
    imageUrl = imageUrl,
    authorId = authorId,
    authorName = authorName,
    timestamp = timestamp,
    attendees = Json.decodeFromString<List<String>>(attendeesJson)
)

fun CampusEvent.toEntity(): EventEntity = EventEntity(
    id = id,
    title = title,
    date = date,
    location = location,
    category = category,
    description = description,
    imageUrl = imageUrl,
    authorId = authorId,
    authorName = authorName,
    timestamp = timestamp,
    attendeesJson = Json.encodeToString(attendees)
)
