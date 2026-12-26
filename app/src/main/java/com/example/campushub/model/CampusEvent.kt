package com.example.campushub.model

data class CampusEvent(
    val id: String="",
    val title: String="",
    val date: String="",
    val location: String="",
    val category: String="",
    val description: String = "",
    val imageUrl: String? = null,
    val authorId: String = "",
    val authorName: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val attendees: List<String> = emptyList()
)