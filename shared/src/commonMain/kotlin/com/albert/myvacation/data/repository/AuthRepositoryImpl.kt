package com.albert.myvacation.data.repository

import com.albert.myvacation.domain.model.UserProfile
import com.albert.myvacation.domain.repository.AuthRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

class AuthRepositoryImpl(
    private val client: SupabaseClient,
) : AuthRepository {

    override val currentUser: Flow<UserProfile?> =
        client.auth.sessionStatus.map { status ->
            when (status) {
                is SessionStatus.Authenticated -> status.session.user?.toProfile()
                else -> null
            }
        }

    override suspend fun signInWithGoogle() {
        // On web this performs an OAuth redirect back to the app origin; on Android
        // it opens the system browser / custom tab. Redirect URLs are configured in
        // the Supabase Auth dashboard (see SECRETS.md).
        client.auth.signInWith(Google)
    }

    override suspend fun signOut() {
        client.auth.signOut()
    }

    private fun UserInfo.toProfile(): UserProfile {
        val meta = userMetadata
        fun meta(key: String): String? = meta?.get(key)?.jsonPrimitive?.contentOrNull
        return UserProfile(
            id = id,
            email = email,
            displayName = meta("full_name") ?: meta("name"),
            avatarUrl = meta("avatar_url") ?: meta("picture"),
        )
    }
}
