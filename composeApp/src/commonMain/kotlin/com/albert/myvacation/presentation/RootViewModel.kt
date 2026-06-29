package com.albert.myvacation.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.albert.myvacation.domain.model.UserProfile
import com.albert.myvacation.domain.usecase.ObserveCurrentUserUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RootState(
    val loading: Boolean = true,
    val user: UserProfile? = null,
) {
    val signedIn: Boolean get() = user != null
}

/** Observes auth and decides whether the app shows sign-in or the trips home. */
class RootViewModel(
    observeCurrentUser: ObserveCurrentUserUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(RootState())
    val state: StateFlow<RootState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeCurrentUser().collect { user ->
                _state.value = RootState(loading = false, user = user)
            }
        }
    }
}
