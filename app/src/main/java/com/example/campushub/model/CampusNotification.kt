package com.example.campushub.model

data class CampusNotification(
    val id: String = "",
    val recipientId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val type: String = "",
    val title: String = "",
    val message: String = "",
    val targetRoute: String = "",
    val postId: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val readBy: List<String> = emptyList()
)
