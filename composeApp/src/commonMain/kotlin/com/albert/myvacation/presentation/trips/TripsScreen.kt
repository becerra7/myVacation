package com.albert.myvacation.presentation.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.albert.myvacation.presentation.auth.AuthViewModel
import com.albert.myvacation.presentation.components.EmptyState
import com.albert.myvacation.presentation.components.TripCard
import com.albert.myvacation.theme.LocalSpacing
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripsScreen(
    viewModel: TripsViewModel = koinViewModel(),
    authViewModel: AuthViewModel = koinViewModel(),
    onOpenTrip: (String) -> Unit = {},
) {
    val state by viewModel.state.collectAsState()
    val spacing = LocalSpacing.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My trips") },
                actions = {
                    IconButton(onClick = authViewModel::signOut) {
                        Icon(Icons.Default.Logout, contentDescription = "Sign out")
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::openCreateDialog,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("New trip") },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            when {
                state.loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                state.trips.isEmpty() -> EmptyState(
                    title = "No trips yet",
                    subtitle = "Plan your Colombia adventure — tap “New trip” to start.",
                    actionText = "New trip",
                    onAction = viewModel::openCreateDialog,
                    modifier = Modifier.padding(top = spacing.xl),
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp).padding(spacing.md),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    items(state.trips, key = { it.id }) { trip ->
                        TripCard(trip = trip, onClick = { onOpenTrip(trip.id) })
                    }
                }
            }
            state.error?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(spacing.md),
                )
            }
        }
    }

    if (state.showCreateDialog) {
        CreateTripDialog(
            creating = state.creating,
            onDismiss = viewModel::dismissCreateDialog,
            onCreate = viewModel::create,
        )
    }
}
