package com.albert.myvacation.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.albert.myvacation.domain.usecase.SignInWithGoogleUseCase
import com.albert.myvacation.domain.usecase.SignOutUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val signingIn: Boolean = false,
    val error: String? = null,
)

class AuthViewModel(
    private val signInWithGoogle: SignInWithGoogleUseCase,
    private val signOut: SignOutUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun signIn() {
        _state.value = _state.value.copy(signingIn = true, error = null)
        viewModelScope.launch {
            runCatching { signInWithGoogle() }
                .onFailure { _state.value = AuthUiState(signingIn = false, error = it.message ?: "Sign-in failed") }
        }
    }

    fun signOut() {
        viewModelScope.launch { runCatching { signOut.invoke() } }
    }
}
