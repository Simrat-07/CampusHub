package com.example.campushub

import com.example.campushub.data.local.toCampusEvent
import com.example.campushub.data.local.toEntity
import com.example.campushub.model.CampusEvent
import org.junit.Assert.assertEquals
import org.junit.Test

class EventEntityTest {
    @Test
    fun eventRoundTripPreservesAllFields() {
        val event = CampusEvent(
            id = "event1", title = "Hackathon", date = "Nov 28",
            location = "Lab", category = "Technology", description = "Build apps",
            imageUrl = "https://example.com/poster.jpg", authorId = "author",
            authorName = "Simrat", timestamp = 1234L, attendees = listOf("a", "b")
        )
        assertEquals(event, event.toEntity().toCampusEvent())
    }

    @Test
    fun emptyAttendeesRoundTrip() {
        val event = CampusEvent(id = "event2", timestamp = 42L)
        assertEquals(event, event.toEntity().toCampusEvent())
    }
}
