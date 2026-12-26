package com.example.campushub.ui.home

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.campushub.data.local.CampusHubDatabase
import com.example.campushub.data.network.RetrofitClient
import com.example.campushub.data.repository.EventsRepository
import com.example.campushub.data.repository.EventsRepositoryImpl
import com.example.campushub.data.repository.ImageUploadRepository
import com.example.campushub.model.CampusEvent
import com.google.android.play.integrity.internal.b
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class HomeUIState(
    val isCreatingEvent: Boolean = false,
    val isLoading: Boolean = false,
    val selectedCategory: String = "ALL",
    val errorMessage: String? = null,
    val categories: List<String> = listOf("ALL", "Technology", "Sports", "Cultural", "Career", "Seminar","General"),
    val events : List<CampusEvent> = emptyList()
)

@HiltViewModel
class HomeViewModel @Inject constructor(private val repository: EventsRepository,private val imageUploadRepository: ImageUploadRepository? = null): ViewModel(){
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    private val _uiState = MutableStateFlow(HomeUIState())
    val uiState: StateFlow<HomeUIState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getEvents().catch { exception->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.localizedMessage?:"Failed to load events"
                    )
                }
            }.collect{
                cachedEvents->
                _uiState.update {
                    it.copy(
                        events = cachedEvents
                    )
                }
            }
        }
        viewModelScope.launch {
            _searchQuery.debounce(300L).distinctUntilChanged().flatMapLatest { query->
                if(query.isBlank()){
                    repository.getEvents()
                } else{
                    repository.searchEvents(query)
                }
            }.catch {
                    exception ->
                _uiState.update {
                    it.copy(errorMessage = exception.localizedMessage ?: "Search failed")
                }
            }.collect { events ->
                _uiState.update {
                    it.copy(
                        events = events
                    )
                }
            }
        }

        loadEvents()
    }
    fun loadEvents(){

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }
            try {
                repository.refreshEvents()


                _uiState.update {
                    it.copy(
                        isLoading = false
                    )
                }

            } catch (
                e: Exception
            ){
                _uiState.update { it.copy(
                    isLoading = false,
                    errorMessage = e.message?:"Unknown error"
                ) }
            }



        }
    }
    fun onCategorySelected(category: String){
        _uiState.update { currentState->
            currentState.copy(
                selectedCategory = category
            )
        }
    }
    fun onSearchQueryChanged(query:String){
        _searchQuery.value = query
    }
    fun createEvent(
        title: String,
        date: String,
        location: String,
        category: String,
        description: String,
        posterUri: Uri?=null,
        onComplete: () -> Unit
    ){
        if (!EventFormValidation.isValid(title.trim(), location.trim(), description.trim()) ||
            date.isBlank() || EventCategory.values().none { it.label == category } ||
            _uiState.value.isCreatingEvent) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCreatingEvent = true) }
            try {
                val uploadUrl: String? = if (posterUri!=null && imageUploadRepository!=null){
                    imageUploadRepository.uploadImage(posterUri)
                } else null
                val result = repository.createEvent(
                    title = title.trim(),
                    date = date.trim(),
                    location = location.trim(),
                    category = category.ifBlank { "General" },
                    description = description.trim(),
                    imageUrl = uploadUrl
                )
                result.onSuccess {
                    _uiState.update {
                        it.copy(isCreatingEvent = false)
                    }
                    onComplete()
                }.onFailure { error->
                    _uiState.update {
                        it.copy(isCreatingEvent = false, errorMessage = error.localizedMessage)
                    }
                }
            } catch (e: Exception){
                _uiState.update {
                    it.copy(
                        isCreatingEvent = false,
                        errorMessage = "Upload failed: ${e.message}"
                    )
                }
            }

        }
    }
}