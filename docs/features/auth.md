# Feature: Auth (Google sign-in)

**Status:** in-progress  ·  **Owner:** Albert  ·  **Updated:** 2026-06-29

## Purpose
Gate the app behind Google sign-in so each user's trips are theirs, and so sharing
(trip membership) has real identities to attach to.

## User stories
- As a user, I sign in with Google and land on my trips.
- As a user, I can sign out.

## Behaviour / rules
- App observes Supabase auth state; null user → sign-in screen, non-null → trips.
- On first sign-up a `profiles` row is created (DB trigger) from Google metadata.

## Data model
- `profiles` (mirror of `auth.users`). Migration: `supabase/migrations/001_init.sql`.

## Code map
- Domain: `shared/domain/model/UserProfile.kt`, `repository/AuthRepository.kt`,
  `usecase/AuthUseCases.kt`.
- Data: `data/repository/AuthRepositoryImpl.kt`, `data/remote/SupabaseClientProvider.kt`.
- Presentation: `composeApp/.../presentation/RootViewModel.kt`,
  `presentation/auth/{AuthViewModel,SignInScreen}.kt`.

## Decisions / trade-offs
- Web sign-in uses the Supabase OAuth redirect (returns to app origin).
- Android deep-link/redirect handling is a known TODO (web works first).

## Change history
- 2026-06-29 — created (web Google sign-in wired; Android redirect pending).
