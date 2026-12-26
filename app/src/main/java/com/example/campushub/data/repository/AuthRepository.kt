package com.example.campushub.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

interface AuthRepository {
    val currentUser : FirebaseUser?
    val currentUserName: String
    suspend fun signIn(email: String,password: String): Result<Unit>
    suspend fun signUp(email: String,password: String,displayName: String=""): Result<Unit>
    suspend fun sendPassword(email: String): Result<Unit>
    fun signOut()
}
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : AuthRepository{
    override val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser
    override val currentUserName: String
        get() = firebaseAuth.currentUser?.displayName?.ifBlank { null }?:firebaseAuth.currentUser?.email?.substringBefore("@")?.replaceFirstChar { it.uppercase() }?:"Student"


    override suspend fun signIn(email: String, password: String): Result<Unit> {
        return try {
            firebaseAuth.signInWithEmailAndPassword(email,password).await()
            Result.success(Unit)
        } catch (e: Exception){
            Result.failure(e)
        }
    }

    override suspend fun signUp(email: String, password: String,displayName: String): Result<Unit> {
        return try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email,password).await()
            if (displayName.isNotBlank()){
                val profileUpdates = userProfileChangeRequest {
                    this.displayName = displayName.trim()
                }
                authResult.user?.updateProfile(profileUpdates)?.await()
            }
            Result.success(Unit)
        } catch (e: Exception){
            Result.failure(e)
        }

    }

    override suspend fun sendPassword(email: String): Result<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception){
            Result.failure(e)
        }
    }


    override fun signOut() {
        firebaseAuth.signOut()
    }
}