package com.example.campushub.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.campushub.data.repository.UsernameRepository
import com.example.campushub.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val passwordResetSent: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val usernameRepository: UsernameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val isUserLoggedIn: Boolean
        get() = authRepository.currentUser != null
    val currentUserName: String
        get() = authRepository.currentUserName
    val currentUserPhotoUrl: String? get() = authRepository.currentUser?.photoUrl?.toString()
    val currentUserEmail : String? get() = authRepository.currentUser?.email
    private suspend fun claimUsername(username: String) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        usernameRepository.claim(username).onSuccess {
            _uiState.update { it.copy(isLoading = false, isSuccess = true) }
        }.onFailure { error ->
            authRepository.signOut()
            _uiState.update { it.copy(isLoading = false,
                errorMessage = error.localizedMessage ?: "Could not save username") }
        }
    }

    fun signOut(){
        authRepository.signOut()
    }
    fun signIn(email: String, password: String, username: String) {
        val normalized = username.trim().lowercase(java.util.Locale.ROOT)
        if (normalized.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Enter your username") }
            return
        }
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Email and password cannot be empty") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.signIn(email.trim(), password)
            result.onSuccess {
                try {
                    val saved = usernameRepository.getUsername()
                    when {
                        saved.isNullOrBlank() -> {
                            claimUsername(normalized)
                        }
                        saved != normalized -> {
                            authRepository.signOut()
                            _uiState.update { it.copy(isLoading = false, errorMessage = "Username does not match this account") }
                        }
                        else -> _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                    }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    authRepository.signOut()
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Could not verify username") }
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = error.localizedMessage ?: "Authentication failed")
                }
            }
        }
    }

    fun signUp(email: String, password: String, username: String) {
        if (!username.trim().lowercase(java.util.Locale.ROOT).matches(Regex("[a-z0-9_]{3,20}"))) {
            _uiState.update { it.copy(errorMessage = "Use 3-20 letters, numbers or underscores") }
            return
        }
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Email and password cannot be empty") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.signUp(email.trim(), password, username.trim().lowercase(java.util.Locale.ROOT))
            result.onSuccess {
                claimUsername(username)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = error.localizedMessage ?: "Registration failed")
                }
            }
        }
    }
    fun sendPassword(email: String){
        if (email.isBlank()){
            _uiState.update {
                it.copy(
                    errorMessage = "Please enter your email first to reset your password"
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    passwordResetSent = false,
                    isLoading = true,
                    errorMessage = null
                )

            }
            val result = authRepository.sendPassword(email.trim())
            result.onSuccess {
                _uiState.update {
                    it.copy(isLoading = false, passwordResetSent = true)
                }
            }.onFailure { error->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = error.localizedMessage?:"Failed to send reset email")
                }
            }
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState()
    }
}
