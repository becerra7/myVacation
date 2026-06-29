package com.albert.myvacation.domain.model

import kotlinx.datetime.LocalDate

/**
 * Domain models for the per-trip features. Trips is the slice wired end-to-end
 * first; these are the platform-free models the remaining feature slices build on
 * (the DB tables already exist — see supabase/migrations).
 */

data class ItineraryItem(
    val id: String,
    val tripId: String,
    val dayDate: LocalDate,
    val startTime: String?,   // "HH:mm" local to the destination
    val endTime: String?,
    val title: String,
    val notes: String?,
    val placeId: String?,
    val googleCalendarEventId: String?,
)

enum class PlaceCategory { SIGHT, FOOD, STAY, ACTIVITY, TRANSPORT, OTHER }

data class Place(
    val id: String,
    val tripId: String,
    val name: String,
    val category: PlaceCategory,
    val address: String?,
    val lat: Double?,
    val lng: Double?,
    val notes: String?,
    val url: String?,
    val visited: Boolean,
)

data class PackingItem(
    val id: String,
    val tripId: String,
    val label: String,
    val category: String?,
    val quantity: Int,
    val packed: Boolean,
)

data class Expense(
    val id: String,
    val tripId: String,
    val description: String,
    val amountCents: Long,
    val currency: String,
    val paidBy: String?,
    val spentOn: LocalDate?,
    val category: String?,
)

enum class DocumentType { FLIGHT, HOTEL, INSURANCE, PASSPORT, OTHER }

data class TravelDocument(
    val id: String,
    val tripId: String,
    val title: String,
    val type: DocumentType,
    val googleDriveFileId: String?,
    val url: String?,
    val notes: String?,
)

enum class FlightSource { MANUAL, GMAIL }

data class Flight(
    val id: String,
    val tripId: String,
    val airline: String?,
    val flightNumber: String?,
    val departureAirport: String?,
    val arrivalAirport: String?,
    val departureAt: String?,  // ISO-8601 instant
    val arrivalAt: String?,
    val confirmationCode: String?,
    val source: FlightSource,
)
