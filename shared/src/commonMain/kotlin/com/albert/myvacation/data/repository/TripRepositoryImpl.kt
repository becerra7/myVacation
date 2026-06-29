package com.albert.myvacation.data.repository

import com.albert.myvacation.data.mapper.toDomain
import com.albert.myvacation.data.mapper.toInsertDto
import com.albert.myvacation.data.remote.datasource.SupabaseTripDataSource
import com.albert.myvacation.domain.model.Trip
import com.albert.myvacation.domain.repository.TripRepository
import kotlinx.datetime.LocalDate

class TripRepositoryImpl(
    private val dataSource: SupabaseTripDataSource,
) : TripRepository {

    override suspend fun getTrips(): List<Trip> =
        dataSource.list().map { it.toDomain() }

    override suspend fun createTrip(
        name: String,
        destination: String,
        country: String?,
        startDate: LocalDate?,
        endDate: LocalDate?,
        coverColor: String?,
    ): Trip {
        val draft = Trip(
            id = "",
            ownerId = "",
            name = name,
            destination = destination,
            country = country,
            startDate = startDate,
            endDate = endDate,
            coverColor = coverColor,
        )
        return dataSource.insert(draft.toInsertDto()).toDomain()
    }
}
