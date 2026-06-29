package com.albert.myvacation

import android.app.Application
import com.albert.myvacation.di.allModules
import org.koin.core.context.startKoin

class MyVacationApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Note: Android Google OAuth deep-link handling (intent-filter + redirect)
        // is a follow-up step — see docs/STATE.md. Web sign-in works via redirect.
        startKoin {
            modules(allModules)
        }
    }
}
