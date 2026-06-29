package com.albert.myvacation.data.remote.datasource

import com.albert.myvacation.data.remote.dto.TripDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order

/**
 * Talks to the `trips` table. RLS restricts rows to trips the user is a member of,
 * so we never filter by user here — the server enforces it.
 */
class SupabaseTripDataSource(private val client: SupabaseClient) {

    suspend fun list(): List<TripDto> =
        client.postgrest["trips"]
            .select { order("start_date", Order.ASCENDING) }
            .decodeList()

    suspend fun insert(dto: TripDto): TripDto =
        client.postgrest["trips"]
            .insert(dto) { select() }
            .decodeSingle()
}
