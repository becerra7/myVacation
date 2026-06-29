package com.albert.myvacation.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Mirrors the public.trips row exactly (snake_case, nullable where the DB is). */
@Serializable
data class TripDto(
    val id: String? = null,
    @SerialName("owner_id") val ownerId: String? = null,
    val name: String,
    val destination: String,
    val country: String? = null,
    @SerialName("start_date") val startDate: String? = null,
    @SerialName("end_date") val endDate: String? = null,
    @SerialName("cover_color") val coverColor: String? = null,
)
