package com.mustafa.mycoffeeshopapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.mustafa.mycoffeeshopapp.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val errorMessage: String? = null,
    val user: com.mustafa.mycoffeeshopapp.data.model.User? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        // Start in loading state so the UI (and splash screen) can wait for the initial auth check.
        _uiState.update { it.copy(isLoading = true) }
        checkAuthState()
    }

    private fun checkAuthState() {
        val isAuthenticated = authRepository.isUserLoggedIn
        val user = if (isAuthenticated) authRepository.getCurrentUserAsModel() else null

        _uiState.update { it.copy(
            isLoading = false,
            isAuthenticated = isAuthenticated,
            user = user
        ) }
    }

    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authRepository.signInWithEmailAndPassword(email, password)
            if (result.isSuccess) {
                val userModel = authRepository.getCurrentUserAsModel()
                _uiState.update { it.copy(
                    isLoading = false,
                    isAuthenticated = true,
                    user = userModel
                ) }
            } else {
                val e = result.exceptionOrNull()
                _uiState.update { it.copy(
                    isLoading = false,
                    errorMessage = e?.localizedMessage ?: "Sign in failed"
                ) }
            }
        }
    }

    fun signUpWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authRepository.signUpWithEmailAndPassword(email, password)
            if (result.isSuccess) {
                val userModel = authRepository.getCurrentUserAsModel()
                _uiState.update { it.copy(
                    isLoading = false,
                    isAuthenticated = true,
                    user = userModel
                ) }
            } else {
                val e = result.exceptionOrNull()
                _uiState.update { it.copy(
                    isLoading = false,
                    errorMessage = e?.localizedMessage ?: "Sign up failed"
                ) }
            }
        }
    }

    fun signInWithGoogle(account: GoogleSignInAccount) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authRepository.signInWithGoogle(account)
            if (result.isSuccess) {
                val userModel = authRepository.getCurrentUserAsModel()
                _uiState.update { it.copy(
                    isLoading = false,
                    isAuthenticated = true,
                    user = userModel
                ) }
            } else {
                val e = result.exceptionOrNull()
                _uiState.update { it.copy(
                    isLoading = false,
                    errorMessage = e?.localizedMessage ?: "Google sign in failed"
                ) }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            _uiState.value = AuthUiState()
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}