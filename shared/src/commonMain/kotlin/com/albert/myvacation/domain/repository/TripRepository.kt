package com.albert.myvacation.domain.repository

import com.albert.myvacation.domain.model.Trip
import kotlinx.datetime.LocalDate

interface TripRepository {
    /** Trips the current user is a member of (RLS scopes this server-side). */
    suspend fun getTrips(): List<Trip>

    suspend fun createTrip(
        name: String,
        destination: String,
        country: String?,
        startDate: LocalDate?,
        endDate: LocalDate?,
        coverColor: String?,
    ): Trip
}
