package com.example.campushub.ui.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.campushub.data.repository.UsernameRepository
import com.example.campushub.data.repository.EventsRepository
import com.example.campushub.data.repository.FeedRepository
import com.example.campushub.data.repository.ImageUploadRepository
import com.example.campushub.model.CampusEvent
import com.example.campushub.model.CampusPost
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class ProfileUiState(
    val name : String = "",
    val email : String = "",
    val photoUrl : String? = null,
    val attendingEvents: List<CampusEvent> = emptyList(),
    val myPosts: List<CampusPost> = emptyList(),
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val eventsLoading: Boolean = true,
    val postsLoading: Boolean = true,
    val eventsError: String? = null,
    val postsError: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val usernameRepository: UsernameRepository,
    private val eventsRepository: EventsRepository,
    private val feedRepository: FeedRepository,
    private val imageUploadRepository: ImageUploadRepository
) : ViewModel(){
    private val _uiState = MutableStateFlow(ProfileUiState(
        name = auth.currentUser?.displayName
            ?.ifBlank { null }
            ?: auth.currentUser?.email?.substringBefore("@")
            ?: "Student",

        email = auth.currentUser?.email.orEmpty(),

        photoUrl = auth.currentUser?.photoUrl?.toString()
    ))
    val uiState : StateFlow<ProfileUiState> = _uiState.asStateFlow()
    private val uid = auth.currentUser?.uid
    init {
        if (uid==null){
            _uiState.update {
                it.copy(
                    eventsLoading = false,
                    postsLoading = false,
                    errorMessage = "Please log in again"
                )
            }
        }
        else{
            observeAttendingEvents(uid)
            observeMyPosts(uid)
        }
    }
    private fun observeAttendingEvents(userId: String){
        viewModelScope.launch {
            eventsRepository.getEvents().catch { error->
                _uiState.update {
                    it.copy(
                        eventsLoading = false,
                        eventsError = error.localizedMessage
                            ?: "Could not load events"
                    )
                }
            }.collect { events->
                val attending = events.filter {
                    it.attendees.contains(userId)
                }
                _uiState.update {
                    it.copy(
                        attendingEvents = attending,
                        eventsLoading = false,
                        eventsError = null
                    )
                }

            }
        }
    }
    private fun observeMyPosts(userId: String){
        viewModelScope.launch {
            feedRepository.getPosts().catch { error->
                _uiState.update {
                    it.copy(
                        postsLoading = false,
                        postsError = error.localizedMessage?:"Could not load posts"
                    )
                }
            }.collect { posts ->
                val myPosts = posts.filter {
                    it.authorId == userId
                }
                _uiState.update {
                    it.copy(
                        myPosts = myPosts,
                        postsLoading = false,
                        postsError = null
                    )
                }
            }
        }
    }
    fun updateName(newName: String){
        val cleanName = newName.trim()
        if (cleanName.isBlank()){
            _uiState.update {
                it.copy(errorMessage = "Name cannot be empty")
            }
            return
        }
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    errorMessage = null
                )
            }
            try {
                val savedName = usernameRepository.claim(cleanName).getOrThrow()
                _uiState.update {
                    it.copy(
                        name = savedName,
                        isSaving = false
                    )
                }

            } catch (e: CancellationException){
                throw e
            } catch (e: Exception){
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = e.localizedMessage
                            ?: "Could not update name"
                    )
                }
            }
        }
    }
    fun updatePhoto(uri: Uri){
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    errorMessage = null
                )
            }
            try {
                val user = auth.currentUser
                    ?: throw IllegalStateException("User is not logged in")
                val photoUrl = imageUploadRepository.uploadImage(uri)
                val request = userProfileChangeRequest{
                    photoUri = Uri.parse(photoUrl)
                }
                user.updateProfile(request).await()
                _uiState.update {
                    it.copy(photoUrl = photoUrl, isSaving = false)
                }
            } catch (e: CancellationException){
                throw e
            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = e.localizedMessage
                            ?: "Could not update photo"
                    )
                }
            }

        }
    }
    fun clearError() {

        _uiState.update {
            it.copy(errorMessage = null)
        }
    }
}