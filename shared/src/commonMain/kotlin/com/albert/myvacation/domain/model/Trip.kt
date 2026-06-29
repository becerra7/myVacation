package com.albert.myvacation.domain.model

import kotlinx.datetime.LocalDate

/**
 * Top-level entity. Everything in the app hangs off a trip, which is what makes
 * myVacation reusable across vacations (Colombia first, anything next).
 */
data class Trip(
    val id: String,
    val ownerId: String,
    val name: String,
    val destination: String,
    val country: String?,
    val startDate: LocalDate?,
    val endDate: LocalDate?,
    val coverColor: String?,
)

enum class TripRole { OWNER, EDITOR, VIEWER }

data class TripMember(
    val tripId: String,
    val userId: String,
    val role: TripRole,
    val displayName: String?,
    val email: String?,
)
