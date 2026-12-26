package com.example.campushub.ui.events

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.campushub.data.repository.EventsRepository
import com.example.campushub.model.CampusEvent
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EventDetailUiState(
    val isLoading : Boolean = true,
    val event : CampusEvent? = null,
    val isRsvping: Boolean = false
)
@HiltViewModel
class EventDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: EventsRepository,
    private val auth: FirebaseAuth
) : ViewModel(){
    private val eventId: String = savedStateHandle["eventID"]?:""
    private val _uiState = MutableStateFlow(EventDetailUiState())
    val uiState : StateFlow<EventDetailUiState> = _uiState.asStateFlow()
    init {
        observeEvent()
    }
    val currentUserId: String? get() = auth.currentUser?.uid
    private fun observeEvent(){
        viewModelScope.launch {
            repository.getEventById(eventId).catch {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }.collect { event ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        event = event
                    )
                }
            }
        }
    }
    fun deleteEvent(onComplete: () -> Unit) {
        val id = eventId.ifBlank { uiState.value.event?.id ?: return }
        viewModelScope.launch {
            val result = repository.deleteEvent(id)
            result.onSuccess {
                onComplete()
            }
        }
    }
    fun toggleRsvp() {
        if (_uiState.value.isRsvping) return
        val id = eventId.ifBlank { uiState.value.event?.id ?: return }
        viewModelScope.launch {
            _uiState.update { it.copy(isRsvping = true) }
            try {
                repository.toggleRsvp(id)
            } finally {
                _uiState.update { it.copy(isRsvping = false) }
            }
        }
    }
}