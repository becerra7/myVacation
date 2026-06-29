package com.albert.myvacation.navigation

/**
 * Screen registry. Today the app is auth-gated between SignIn and Trips (the home).
 * As feature slices land, per-trip destinations (Itinerary, Places, Packing,
 * Expenses, Documents, Flights) are added here and surfaced via AdaptiveScaffold.
 */
sealed interface Screen {
    data object SignIn : Screen
    data object Trips : Screen
    data class TripDetail(val tripId: String) : Screen
}
