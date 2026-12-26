package com.example.campushub.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.campushub.model.CampusEvent

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey
    val id : String,
    val title : String,
    val date : String,
    val location : String,
    val category : String,
)

fun EventEntity.toCampusEvent(): CampusEvent{
    return CampusEvent(
        id = this.id,
        title = this.title,
        date = this.date,
        location = this.location,
        category = this.category
    )
}

fun CampusEvent.toEntity(): EventEntity{
    return EventEntity(
        id = this.id,
        title = this.title,
        date = this.date,
        location = this.location,
        category = this.category
    )
}