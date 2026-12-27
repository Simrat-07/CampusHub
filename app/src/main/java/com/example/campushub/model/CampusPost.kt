package com.example.campushub.model

data class CampusPost(
    val id: String = "",
    val authorId : String = "",
    val authorEmail : String = "",
    val authorName : String = "",
    val content: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val likes: List<String> = emptyList(),
    val imageUrl: String? = null,
    val authorPhotoUrl: String? = null
)
