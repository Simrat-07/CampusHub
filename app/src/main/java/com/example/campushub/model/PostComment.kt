package com.example.campushub.model

data class PostComment(
    val id: String="",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorEmail: String = "",
    val content: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val parentCommentId: String? = null
)
