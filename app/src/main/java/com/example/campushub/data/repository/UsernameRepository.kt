package com.example.campushub.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class UsernameRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    suspend fun getUsername(): String? {
        val uid = auth.currentUser?.uid ?: return null
        return firestore.collection("users").document(uid).get().await()
            .getString("username")
    }

    suspend fun claim(rawName: String): Result<String> {
        val name = rawName.trim().lowercase(java.util.Locale.ROOT)
        if (!name.matches(Regex("[a-z0-9_]{3,20}"))) {
            return Result.failure(IllegalArgumentException("Use 3-20 letters, numbers or underscores"))
        }
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Please log in again"))
        return try {
            val userRef = firestore.collection("users").document(user.uid)
            val nameRef = firestore.collection("usernames").document(name)
            firestore.runTransaction { transaction ->
                val existing = transaction.get(nameRef)
                val previous = transaction.get(userRef).getString("username")
                if (existing.exists() && existing.getString("uid") != user.uid) {
                    throw IllegalStateException("Username is already taken")
                }
                if (previous != null && previous != name) {
                    val oldRef = firestore.collection("usernames").document(previous)
                    val old = transaction.get(oldRef)
                    if (old.getString("uid") == user.uid) transaction.delete(oldRef)
                }
                transaction.set(nameRef, mapOf("uid" to user.uid))
                transaction.set(userRef, mapOf("username" to name),
                    com.google.firebase.firestore.SetOptions.merge())
            }.await()
            user.updateProfile(userProfileChangeRequest { displayName = name }).await()
            Result.success(name)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
