package com.albert.myvacation.di

import com.albert.myvacation.presentation.RootViewModel
import com.albert.myvacation.presentation.auth.AuthViewModel
import com.albert.myvacation.presentation.trips.TripsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    viewModelOf(::RootViewModel)
    viewModelOf(::AuthViewModel)
    viewModelOf(::TripsViewModel)
}

/** All Koin modules, shared (data/domain) + app (viewmodels). */
val allModules = sharedModules + appModule
