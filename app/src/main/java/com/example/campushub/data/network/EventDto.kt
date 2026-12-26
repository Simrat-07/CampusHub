package com.example.campushub.data.network

import com.example.campushub.data.local.EventEntity
import com.example.campushub.model.CampusEvent
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EventDto(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("date") val date: String,
    @SerialName("location") val location: String,
    @SerialName("category") val category: String
)
fun EventDto.toCampusEvent():
        CampusEvent{
    return CampusEvent(
        id = this.id,
        title = this.title,
        date = this.date,
        location = this.location,
        category = this.category,
        )
}
fun EventDto.toEventEntity():
        EventEntity{
    return EventEntity(
        id = this.id,
        title = this.title,
        date = this.date,
        location = this.location,
        category = this.category
    )
}

