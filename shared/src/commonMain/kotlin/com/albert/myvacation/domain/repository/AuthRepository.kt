package com.albert.myvacation.domain.repository

import com.albert.myvacation.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    /** Emits the current signed-in user, or null when signed out. */
    val currentUser: Flow<UserProfile?>

    suspend fun signInWithGoogle()

    suspend fun signOut()
}
