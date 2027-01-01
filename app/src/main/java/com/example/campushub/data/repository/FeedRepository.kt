package com.example.campushub.data.repository

import com.example.campushub.model.CampusPost
import com.example.campushub.model.PostComment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

interface FeedRepository {
    fun getPosts(): Flow<List<CampusPost>>
    suspend fun createPost(content: String,imageUrl: String?=null) : Result<Unit>
    suspend fun toggleLike(post: CampusPost) : Result<Unit>
    suspend fun deletePost(postId : String) : Result<Unit>
    fun getComments(postId: String) : Flow<List<PostComment>>
    suspend fun addComment(postId: String,content: String,parentCommentId: String?=null): Result<Unit>

}

class FeedRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val notificationRepository: NotificationRepository
) : FeedRepository{
    override fun getPosts(): Flow<List<CampusPost>> = callbackFlow{
        val subscription = firestore.collection("posts").orderBy("timestamp", Query.Direction.DESCENDING).addSnapshotListener { snapshots, error ->
            if (error!=null){
                close(error)
                return@addSnapshotListener
            }
            if (snapshots!=null){
                val posts = snapshots.documents.mapNotNull { documentSnapshot ->
                    documentSnapshot.toObject(CampusPost::class.java)?.copy(id = documentSnapshot.id)
                }
                trySend(posts)
            }

        }
        awaitClose{
            subscription.remove()
        }
    }

    override suspend fun createPost(content: String,imageUrl: String?): Result<Unit> {
        return try {
            val user = auth.currentUser?: return Result.failure(Exception("User not authenticated"))
            val realName = user.displayName?.ifBlank { null }?:user.email?.substringBefore("@")?.replaceFirstChar { it.uppercase() }?:"Anonymous"
            val docRef = firestore.collection("posts").document()
            val newPost = CampusPost(
                id = docRef.id,
                authorId = user.uid,
                authorEmail = user.email?:"Anonymous",
                authorName = realName,
                content = content,
                timestamp = System.currentTimeMillis(),
                likes = emptyList(),
                imageUrl = imageUrl,
                authorPhotoUrl = user.photoUrl?.toString()
            )
            docRef.set(newPost).await()
            val preview = content.trim().take(60).let {
                if (content.trim().length>60) "$it..." else it
            }.ifBlank { "Shared a post on Campus Feed" }
            notificationRepository.sendNotification(
                recipientId = "ALL",
                type = "NEW_POST",
                title =  "New Campus Post 📝",
                message = "$realName:$preview",
                targetRoute = "feed",
                postId = docRef.id
            )
            Result.success(Unit)
        } catch (e: Exception){
            Result.failure(e)
        }
    }

    override suspend fun toggleLike(post: CampusPost): Result<Unit> {
        return try {
            val currentUserId = auth.currentUser?.uid?:return Result.failure(Exception("User not authenticated"))
            val postRef = firestore.collection("posts").document(post.id)
            val isCurrentlyLiked = post.likes.contains(currentUserId)
            val update = if(post.likes.contains(currentUserId)){
                FieldValue.arrayRemove(currentUserId)
            }else{
                FieldValue.arrayUnion(currentUserId)
            }
            postRef.update("likes",update).await()
            if (!isCurrentlyLiked && post.authorId.isNotBlank()){
                val likerName = auth.currentUser?.displayName?.ifBlank { null } ?: auth.currentUser?.email?.substringBefore("@")?.replaceFirstChar { it.uppercase() }
                ?: "Someone"
                notificationRepository.sendNotification(
                    recipientId = post.authorId,
                    type = "LIKE",
                    title = "New Like ❤️",
                    message = "$likerName liked your post",
                    targetRoute = "feed",
                    postId = post.id
                )
            }
            Result.success(Unit)
        } catch (e: Exception){
            Result.failure(e)
        }
    }

    override suspend fun deletePost(postId: String): Result<Unit> {
        return try {
            firestore.collection("posts").document(postId).delete().await()
            try {
                notificationRepository.removePostNotifications(postId)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.w("FeedRepository", "Post deleted; notification cleanup failed", e)
            }
            Result.success(Unit)
        }catch (e: Exception){
            Result.failure(e)
        }
    }

    override fun getComments(postId: String): Flow<List<PostComment>> = callbackFlow {
        val subscription = firestore.collection("posts").document(postId).collection("comments").orderBy("timestamp",
            Query.Direction.ASCENDING).addSnapshotListener { snapshots, error ->
                if (error!=null){
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshots!=null){
                    val comments = snapshots.documents.mapNotNull {
                        documentSnapshot ->
                        documentSnapshot.toObject(PostComment::class.java)?.copy(id = documentSnapshot.id)
                    }
                    trySend(comments)
                }
        }
        awaitClose {
            subscription.remove()
        }
    }

    override suspend fun addComment(
        postId: String,
        content: String,
        parentCommentId: String?
    ): Result<Unit> {
        return try {
            val user = auth.currentUser?:return Result.failure(Exception("User not authenticated"))
            val realName = auth.currentUser?.displayName?.ifBlank { null }
                ?: user.email?.substringBefore("@")?.replaceFirstChar { it.uppercase() }
                ?: "Anonymous"
            val commentDoc = firestore.collection("posts").document(postId).collection("comments").document()
            val newComment = PostComment(
                id = commentDoc.id,
                postId = postId,
                authorId = user.uid,
                authorName = realName,
                authorEmail = user.email ?: "Anonymous",
                content = content.trim(),
                timestamp = System.currentTimeMillis(),
                parentCommentId = parentCommentId
            )
            commentDoc.set(newComment).await()
            val snippet = content.trim().take(50)
            if (parentCommentId!=null){
                val parentSnap = firestore.collection("posts").document(postId).collection("comments").document(parentCommentId).get().await()
                val parentAuthorId = parentSnap.getString("authorId")?:""
                if (parentAuthorId.isNotBlank()) {
                    notificationRepository.sendNotification(
                        recipientId = parentAuthorId,
                        type = "REPLY",
                        title = "New Reply ↩️",
                        message = "$realName replied: \"$snippet\"",
                        targetRoute = "feed",
                        postId = postId
                    )
                }
            } else{
                val postSnap = firestore.collection("posts").document(postId).get().await()
                val postAuthorId = postSnap.getString("authorId") ?: ""
                if (postAuthorId.isNotBlank()) {
                    notificationRepository.sendNotification(
                        recipientId = postAuthorId,
                        type = "COMMENT",
                        title = "New Comment 💬",
                        message = "$realName commented: \"$snippet\"",
                        targetRoute = "feed",
                        postId = postId
                    )
                }
            }
            Result.success(Unit)
        }catch (e: Exception) {
            Result.failure(e)
        }
    }
}
