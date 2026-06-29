package com.albert.myvacation.presentation.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.albert.myvacation.domain.usecase.CreateTripUseCase
import com.albert.myvacation.domain.usecase.GetTripsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

class TripsViewModel(
    private val getTrips: GetTripsUseCase,
    private val createTrip: CreateTripUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(TripsUiState())
    val state: StateFlow<TripsUiState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        _state.value = _state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            runCatching { getTrips() }
                .onSuccess { _state.value = _state.value.copy(loading = false, trips = it) }
                .onFailure { _state.value = _state.value.copy(loading = false, error = it.message ?: "Could not load trips") }
        }
    }

    fun openCreateDialog() { _state.value = _state.value.copy(showCreateDialog = true) }
    fun dismissCreateDialog() { _state.value = _state.value.copy(showCreateDialog = false) }

    fun create(name: String, destination: String, start: LocalDate?, end: LocalDate?) {
        _state.value = _state.value.copy(creating = true, error = null)
        viewModelScope.launch {
            runCatching { createTrip(name = name, destination = destination, startDate = start, endDate = end) }
                .onSuccess {
                    _state.value = _state.value.copy(creating = false, showCreateDialog = false)
                    refresh()
                }
                .onFailure { _state.value = _state.value.copy(creating = false, error = it.message ?: "Could not create trip") }
        }
    }
}
