package com.albert.myvacation.domain.usecase

import com.albert.myvacation.domain.model.Trip
import com.albert.myvacation.domain.repository.TripRepository
import kotlinx.datetime.LocalDate

class GetTripsUseCase(private val repository: TripRepository) {
    suspend operator fun invoke(): List<Trip> = repository.getTrips()
}

class CreateTripUseCase(private val repository: TripRepository) {
    suspend operator fun invoke(
        name: String,
        destination: String,
        country: String? = null,
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        coverColor: String? = null,
    ): Trip {
        require(name.isNotBlank()) { "Trip name is required" }
        require(destination.isNotBlank()) { "Destination is required" }
        if (startDate != null && endDate != null) {
            require(endDate >= startDate) { "End date cannot be before start date" }
        }
        return repository.createTrip(name.trim(), destination.trim(), country, startDate, endDate, coverColor)
    }
}
