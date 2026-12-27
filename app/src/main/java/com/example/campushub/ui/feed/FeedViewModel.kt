package com.example.campushub.ui.feed

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.campushub.data.repository.FeedRepository
import com.example.campushub.data.repository.ImageUploadRepository
import com.example.campushub.model.CampusPost
import com.example.campushub.model.PostComment
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FeedUiState(
    val isLoading : Boolean = true,
    val posts : List<CampusPost> = emptyList(),
    val isPosting : Boolean = false,
    val errorMessage : String? = null,
    val isRefreshing: Boolean =false,
    val selectedPostForComments: CampusPost? = null,
    val comments: List<PostComment> = emptyList(),
    val isSubmittingComment: Boolean = false

)

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val feedRepository: FeedRepository,
    private val imageUploadRepository: ImageUploadRepository,
    private val auth: FirebaseAuth
) : ViewModel(){
    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState : StateFlow<FeedUiState> = _uiState.asStateFlow()
    val currentUserId: String? get() = auth.currentUser?.uid
    val currentUserPhotoUrl: String? get() = auth.currentUser?.photoUrl?.toString()
    private var commentsJob: Job?=null
    init {
        observePosts()
    }
    fun openComments(post: CampusPost){
        _uiState.update {
            it.copy(
                selectedPostForComments = post, comments = emptyList()
            )
        }
        commentsJob?.cancel()
        commentsJob = viewModelScope.launch {
            feedRepository.getComments(post.id).catch { exception ->
                _uiState.update { it.copy(errorMessage = exception.localizedMessage) }
            }.collect { commentsList ->
                _uiState.update {
                    it.copy(comments = commentsList)
                }
            }
        }
    }
    fun closeComments(){
        commentsJob?.cancel()
        _uiState.update {
            it.copy(
                selectedPostForComments = null,
                comments = emptyList()
            )
        }
    }
    fun addComment(content: String,parentCommentId: String?=null,onComplete: () -> Unit ={}){
        val postId = _uiState.value.selectedPostForComments?.id?:return
        if (content.isBlank()){
            return }
            viewModelScope.launch {
                _uiState.update {
                    it.copy(
                        isSubmittingComment = true
                    )
                }
                val result = feedRepository.addComment(postId,content,parentCommentId)
                result.onSuccess { _uiState.update { it.copy(isSubmittingComment = false) }
                    onComplete()
                }.onFailure { error->
                    _uiState.update { it.copy(isSubmittingComment = false, errorMessage = error.localizedMessage) } }
            }
        }

    private fun observePosts(){
        viewModelScope.launch {
            feedRepository.getPosts().catch { exception ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = exception.localizedMessage)
                }
            }.collect { postList->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        posts = postList,
                        errorMessage = null
                    )
                }
            }
        }
    }
    fun createPost(content : String,manualImageUrl:String?=null,imageUri: Uri?=null,onComplete:()-> Unit){
        if (content.isBlank()&& imageUri == null && manualImageUrl.isNullOrBlank()){
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isPosting = true
                )
            }
            val finalImageUrl: String? = if (imageUri!=null) try {
                imageUploadRepository.uploadImage(imageUri)
            } catch (e: Exception){
                _uiState.update {
                    it.copy(
                        isPosting = false,
                        errorMessage = "Upload Failed : ${e.message}"
                    )
                }
                return@launch
            } else{
                manualImageUrl?.trim()?.ifBlank { null }
            }
            val result = feedRepository.createPost(content.trim(),finalImageUrl)
            result.onSuccess {
                _uiState.update {
                    it.copy(isPosting = false)
                }
                onComplete()
            }.onFailure { error->
                _uiState.update {
                    it.copy(isPosting = false,
                        errorMessage = error.localizedMessage)
                }
            }
        }
    }
    fun toggleLike(post: CampusPost){
        viewModelScope.launch {
            feedRepository.toggleLike(post)
        }
    }
    fun deletePost(postId:String){
        viewModelScope.launch {
            feedRepository.deletePost(postId)
        }
    }
    fun refreshPosts(){
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRefreshing = true
                )
            }
            delay(800L)
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }
}
