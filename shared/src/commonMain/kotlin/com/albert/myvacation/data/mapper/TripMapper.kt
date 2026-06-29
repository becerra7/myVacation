package com.albert.myvacation.data.mapper

import com.albert.myvacation.data.remote.dto.TripDto
import com.albert.myvacation.domain.model.Trip
import kotlinx.datetime.LocalDate

private fun String?.toLocalDateOrNull(): LocalDate? =
    this?.takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

fun TripDto.toDomain(): Trip = Trip(
    id = id.orEmpty(),
    ownerId = ownerId.orEmpty(),
    name = name,
    destination = destination,
    country = country,
    startDate = startDate.toLocalDateOrNull(),
    endDate = endDate.toLocalDateOrNull(),
    coverColor = coverColor,
)

/** For inserts we omit id/owner_id — the DB defaults id and a trigger fills owner_id. */
fun Trip.toInsertDto(): TripDto = TripDto(
    name = name,
    destination = destination,
    country = country,
    startDate = startDate?.toString(),
    endDate = endDate?.toString(),
    coverColor = coverColor,
)
