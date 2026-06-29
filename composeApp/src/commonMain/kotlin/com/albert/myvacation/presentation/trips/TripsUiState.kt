package com.albert.myvacation.presentation.trips

import com.albert.myvacation.domain.model.Trip

data class TripsUiState(
    val loading: Boolean = true,
    val trips: List<Trip> = emptyList(),
    val error: String? = null,
    val creating: Boolean = false,
    val showCreateDialog: Boolean = false,
)
