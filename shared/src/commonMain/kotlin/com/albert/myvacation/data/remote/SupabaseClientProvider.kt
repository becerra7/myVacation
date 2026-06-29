package com.albert.myvacation.data.remote

import com.albert.myvacation.config.AppConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

/**
 * Single Supabase client for the app. URL + publishable key are injected at build
 * time (see shared/build.gradle.kts -> AppConfig). The publishable/anon key is
 * safe to ship because RLS protects the data; the service-role key never lives here.
 */
object SupabaseClientProvider {
    fun create(): SupabaseClient = createSupabaseClient(
        supabaseUrl = AppConfig.SUPABASE_URL,
        supabaseKey = AppConfig.SUPABASE_PUBLISHABLE_KEY,
    ) {
        install(Auth)
        install(Postgrest)
    }
}
