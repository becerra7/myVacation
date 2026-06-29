package com.albert.myvacation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.albert.myvacation.presentation.RootViewModel
import com.albert.myvacation.presentation.auth.SignInScreen
import com.albert.myvacation.presentation.trips.TripsScreen
import com.albert.myvacation.theme.AppTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App() {
    AppTheme {
        Surface(Modifier.fillMaxSize()) {
            val rootViewModel: RootViewModel = koinViewModel()
            val root by rootViewModel.state.collectAsState()

            when {
                root.loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                root.signedIn -> TripsScreen()
                else -> SignInScreen()
            }
        }
    }
}
