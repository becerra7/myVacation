# myVacation — current state

> The dashboard. Read this first to understand the project right now. Keep it to
> one screen; link out to feature docs for detail.

**Last updated:** 2026-06-29  ·  **Stage:** prototype

## In one line
A trip companion (Android + adaptive web) to plan and run vacations together —
Colombia first, reusable for any future trip — integrating Google Calendar/Gmail/
Drive and Booking.com instead of rebuilding them.

## Environments
| Env | Web (Cloudflare Pages) | Backend (Supabase) | Mobile |
| --- | ---------------------- | ------------------ | ------ |
| production | _not provisioned_ (project `myvacation`) | _not provisioned_ | Firebase: `testers` |
| staging | _not provisioned_ | _not provisioned_ | — |

> Infra is human-gated (accounts/keys) — see `SECRETS.md`. Architecture detail:
> `docs/PRODUCT_ARCHITECTURE.md`.

## Feature index
| Feature | Status | Doc | Last change |
| ------- | ------ | --- | ----------- |
| Auth (Google) | in-progress (web wired; Android deep-link TODO) | [doc](features/auth.md) | 2026-06-29 |
| Trips (list/create + sharing) | in-progress (CRUD slice live; invite UI TODO) | [doc](features/trips.md) | 2026-06-29 |
| Itinerary | planned (table + model ready) | — | 2026-06-29 |
| Places & map | planned (table + model ready) | — | 2026-06-29 |
| Packing | planned (table + model ready) | — | 2026-06-29 |
| Expenses | planned (table + model ready) | — | 2026-06-29 |
| Documents | planned (table + model ready) | — | 2026-06-29 |
| Flights | planned (table + model ready) | — | 2026-06-29 |
| Integrations (Calendar/Gmail/Drive/Booking) | planned (edge-fn stubs) | — | 2026-06-29 |

## Infrastructure
- Auth: Supabase Google sign-in (membership-based RLS, not owner-based → sharing works).
- Worker/edge: none yet; edge-function stubs planned for server-held integration tokens.
- Payments: none.
- CI/CD: `.github/workflows/` (ci, deploy-web, deploy-mobile) · branch model: main / staging / claude-*.

## Build / verification status
- Full schema + RLS written (`supabase/migrations/`), not yet applied to a project.
- KMP scaffold + Trips slice written. **Not yet compiled in this environment:** the
  sandbox has no Android SDK and blocks Maven / the Gradle distribution download, so
  the first real build must run in CI or locally. On that first build:
  - Resolve/bump versions in `gradle/libs.versions.toml` to latest compatible stable
    (Kotlin / Compose MP / supabase-kt / ktor must agree).
  - Confirm the wasmJs ktor engine (`ktor-client-js`) resolves for the wasm target.
  - Run `./gradlew :composeApp:compileKotlinWasmJs` (the CI gate).

## Open threads / next up
1. First green build in CI; pin versions.
2. Trip sharing UI: invite a member by email (writes `trip_members`).
3. Itinerary slice + Google Calendar push (first integration).
4. Android Google OAuth deep-link handling.

## Known gaps / tech debt
- Create-trip dialog uses text date fields (date picker is a polish).
- Android entry points written but unverified (no SDK here).
- Integrations are stubs (`supabase/functions/README.md`) pending OAuth scopes.
