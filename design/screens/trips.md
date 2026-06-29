# Screen: trips

- **Purpose:** Home. Lists all trips the user belongs to; entry point to create a
  new trip. The hub everything else hangs off.
- **Layout:**
  - Top app bar: title "My trips" + account avatar (sign out).
  - Body: vertical list of `TripCard` (destination, date range, color cover).
  - Empty: `EmptyState` ("No trips yet — plan your Colombia adventure").
  - FAB / button: "New trip" → opens create dialog (name, destination, dates).
- **States:** loading, loaded(list), empty, error, creating.
- **Data bindings:** `GetTripsUseCase`, `CreateTripUseCase`.
- **Adaptivity:** single column on Compact; max-width centered column on Expanded.
- **fingerprint:** trips-v1
