package com.example.lostandfound.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lostandfound.data.repository.AuthRepository
import com.example.lostandfound.data.repository.AuthResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authUiState = MutableStateFlow(AuthUiState())
    val authUiState: StateFlow<AuthUiState> = _authUiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.currentUser.collect { user ->
                _authUiState.value = _authUiState.value.copy(currentUser = user)
            }
        }
    }

    fun onEvent(event: AuthUiEvent) {
        when (event) {
            is AuthUiEvent.EmailChanged -> {
                _authUiState.value = _authUiState.value.copy(email = event.email)
            }
            is AuthUiEvent.PasswordChanged -> {
                _authUiState.value = _authUiState.value.copy(password = event.password)
            }
            is AuthUiEvent.NameChanged -> {
                _authUiState.value = _authUiState.value.copy(name = event.name)
            }
            AuthUiEvent.Login -> {
                loginUser()
            }
            AuthUiEvent.Register -> {
                registerUser()
            }
            AuthUiEvent.ForgotPassword -> {
                sendPasswordReset()
            }
            AuthUiEvent.SignOut -> {
                signOutUser()
            }
            AuthUiEvent.DismissError -> {
                _authUiState.value = _authUiState.value.copy(error = null)
            }
        }
    }

    private fun loginUser() {
        _authUiState.value = _authUiState.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            when (val result = authRepository.loginWithEmailAndPassword(
                _authUiState.value.email,
                _authUiState.value.password
            )) {
                is AuthResult.Success -> {
                    _authUiState.value = _authUiState.value.copy(isLoading = false, isAuthenticated = true)
                }
                is AuthResult.Error -> {
                    _authUiState.value = _authUiState.value.copy(isLoading = false, error = result.exception.message)
                }
            }
        }
    }

    private fun registerUser() {
        _authUiState.value = _authUiState.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            when (val result = authRepository.registerWithEmailAndPassword(
                _authUiState.value.email,
                _authUiState.value.password
            )) {
                is AuthResult.Success -> {
                    _authUiState.value = _authUiState.value.copy(isLoading = false, isAuthenticated = true)
                    // Optionally, store user name in Firestore here if needed
                }
                is AuthResult.Error -> {
                    _authUiState.value = _authUiState.value.copy(isLoading = false, error = result.exception.message)
                }
            }
        }
    }

    private fun sendPasswordReset() {
        _authUiState.value = _authUiState.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            when (val result = authRepository.sendPasswordResetEmail(_authUiState.value.email)) {
                is AuthResult.Success -> {
                    _authUiState.value = _authUiState.value.copy(isLoading = false, passwordResetSent = true)
                }
                is AuthResult.Error -> {
                    _authUiState.value = _authUiState.value.copy(isLoading = false, error = result.exception.message)
                }
            }
        }
    }

    private fun signOutUser() {
        _authUiState.value = _authUiState.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            when (val result = authRepository.signOut()) {
                is AuthResult.Success -> {
                    _authUiState.value = _authUiState.value.copy(isLoading = false, isAuthenticated = false, currentUser = null)
                }
                is AuthResult.Error -> {
                    _authUiState.value = _authUiState.value.copy(isLoading = false, error = result.exception.message)
                }
            }
        }
    }
}

// UI State for AuthScreen
data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val name: String = "", // For registration
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAuthenticated: Boolean = false,
    val passwordResetSent: Boolean = false,
    val currentUser: com.google.firebase.auth.FirebaseUser? = null
)

// UI Events for AuthScreen
sealed class AuthUiEvent {
    data class EmailChanged(val email: String) : AuthUiEvent()
    data class PasswordChanged(val password: String) : AuthUiEvent()
    data class NameChanged(val name: String) : AuthUiEvent()
    object Login : AuthUiEvent()
    object Register : AuthUiEvent()
    object ForgotPassword : AuthUiEvent()
    object SignOut : AuthUiEvent()
    object DismissError : AuthUiEvent()
}
