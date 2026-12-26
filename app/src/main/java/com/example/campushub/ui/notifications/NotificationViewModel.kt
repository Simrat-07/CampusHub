package com.example.campushub.ui.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.campushub.data.repository.NotificationRepository
import com.example.campushub.model.CampusNotification
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotificationUiState(
    val isLoading: Boolean = true,
    val notifications: List<CampusNotification> = emptyList(),
    val unreadCount: Int = 0,
    val errorMessage: String? = null
)

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val auth: FirebaseAuth
) : ViewModel(){
    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()
    val currentUserId: String? get() = auth.currentUser?.uid
    init {
        observeNotifications()
    }
    private fun observeNotifications(){
        viewModelScope.launch {
            notificationRepository.getNotifications().catch { exception->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = exception.localizedMessage?:"Failed to load notifications")
                }
            }.collect { list->
                val uid = currentUserId
                val unread = if (uid==null) 0 else list.count {
                    !it.readBy.contains(uid)
                }
                _uiState.update {
                    it.copy(isLoading = false, notifications = list, unreadCount = unread,errorMessage = null)
                }
            }
        }
    }
    fun markAsRead(notificationId: String){
        viewModelScope.launch {
            notificationRepository.markAsRead(notificationId)
        }
    }
    fun markAllAsRead(){
        val uid = currentUserId?:return
        val unreadIds = _uiState.value.notifications.filter { !it.readBy.contains(uid) }.map { it.id }
        if (unreadIds.isNotEmpty()){
            viewModelScope.launch {
                notificationRepository.markAllAsRead(unreadIds)
            }
        }
    }
}