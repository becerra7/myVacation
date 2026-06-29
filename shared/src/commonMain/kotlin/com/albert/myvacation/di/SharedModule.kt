package com.albert.myvacation.di

import com.albert.myvacation.data.remote.SupabaseClientProvider
import com.albert.myvacation.data.remote.datasource.SupabaseTripDataSource
import com.albert.myvacation.data.repository.AuthRepositoryImpl
import com.albert.myvacation.data.repository.TripRepositoryImpl
import com.albert.myvacation.domain.repository.AuthRepository
import com.albert.myvacation.domain.repository.TripRepository
import com.albert.myvacation.domain.usecase.CreateTripUseCase
import com.albert.myvacation.domain.usecase.GetTripsUseCase
import com.albert.myvacation.domain.usecase.ObserveCurrentUserUseCase
import com.albert.myvacation.domain.usecase.SignInWithGoogleUseCase
import com.albert.myvacation.domain.usecase.SignOutUseCase
import io.github.jan.supabase.SupabaseClient
import org.koin.dsl.module

val supabaseModule = module {
    single<SupabaseClient> { SupabaseClientProvider.create() }
}

val dataModule = module {
    single { SupabaseTripDataSource(get()) }
    single<TripRepository> { TripRepositoryImpl(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get()) }
}

val domainModule = module {
    factory { GetTripsUseCase(get()) }
    factory { CreateTripUseCase(get()) }
    factory { ObserveCurrentUserUseCase(get()) }
    factory { SignInWithGoogleUseCase(get()) }
    factory { SignOutUseCase(get()) }
}

val sharedModules = listOf(supabaseModule, dataModule, domainModule)
