# Feature: Trips

**Status:** in-progress  ·  **Owner:** Albert  ·  **Updated:** 2026-06-29

## Purpose
Trips are the top-level entity the whole app hangs off — creating one is the first
thing a user does, and every other feature (itinerary, places, packing, expenses,
documents, flights) is scoped to a trip. This is what makes myVacation reusable
across vacations.

## User stories
- As a traveler, I can create a trip (name, destination, optional dates) so I have
  a place to plan it.
- As a traveler, I can see all trips I belong to.
- As a trip owner, I can share a trip with my partner (membership) so we both
  edit it. _(invite UI pending; schema + RLS support it now.)_

## Behaviour / rules
- A signed-out user sees the sign-in screen; signed-in users land on the trips list.
- Creating a trip requires a non-blank name + destination; end date ≥ start date.
- A new trip auto-adds its creator as an `owner` member (DB trigger).
- Rows are visible only to trip members (RLS `is_trip_member`); only owner/editor
  can write (`is_trip_editor`); only the owner can delete the trip.

## Design
- Screens: `design/screens/trips.md`, `design/screens/signin.md`.
- Components (CATALOG.md): `TripCard`, `PrimaryButton`, `AppTextField`, `EmptyState`.
- Tokens: travel-warm palette (teal/coral) from `design/tokens.json`.

## Data model
- Tables: `trips`, `trip_members` (+ `profiles`). RLS is **membership-based**.
- Migration: `supabase/migrations/001_init.sql`.

## Code map
- Domain: `shared/domain/model/Trip.kt`, `usecase/TripUseCases.kt`,
  `repository/TripRepository.kt`.
- Data: `data/remote/dto/TripDto.kt`, `mapper/TripMapper.kt`,
  `datasource/SupabaseTripDataSource.kt`, `repository/TripRepositoryImpl.kt`.
- Presentation: `composeApp/.../presentation/trips/{TripsUiState,TripsViewModel,
  TripsScreen,CreateTripDialog}.kt`.
- DI: `shared/di/SharedModule.kt` (data/domain) + `composeApp/.../di/AppModule.kt`.

## Decisions / trade-offs
- Membership RLS (not `owner_id = auth.uid()`) chosen up front so sharing works
  without a schema migration later.
- `owner_id` defaults to `auth.uid()` so the client never sends it.
- First slice does list + create; edit/delete/invite are follow-ups.

## Change history
- 2026-06-29 — created (first vertical slice: auth-gated trips list + create).
