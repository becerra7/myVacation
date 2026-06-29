package com.albert.myvacation.domain.usecase

import com.albert.myvacation.domain.model.UserProfile
import com.albert.myvacation.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class ObserveCurrentUserUseCase(private val repository: AuthRepository) {
    operator fun invoke(): Flow<UserProfile?> = repository.currentUser
}

class SignInWithGoogleUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.signInWithGoogle()
}

class SignOutUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.signOut()
}
