# Architecture — myVacation

> The contract the rest of the pipeline builds against. Product-owned (the kit's
> own `docs/ARCHITECTURE.md` is a different, kit-owned file — don't confuse them).
> Stack defaults come from `AGENTS.md`; this records the product-specific shape.

## Product

**myVacation** is a trip companion web + Android app. It starts with a summer
trip to **Colombia** but is built **trip-first**: every piece of data hangs off a
`trip`, so the same app serves any future vacation. You create a trip, invite your
travel companions, and together plan and run the trip from one place.

Guiding principle (from the product owner): **don't reinvent the wheel.** Where a
service already does something well, we integrate instead of rebuilding —
calendars sync to **Google Calendar**, flight/hotel confirmations are read from
**Gmail**, documents live in **Google Drive**, and stays can be searched via
**Booking.com**. The app is the connective tissue, not a replacement for those.

## Core user stories

1. As a traveler, I create a trip (name, destination, dates) and see all my trips.
2. As a trip owner, I invite my partner so we both see and edit the same trip.
3. As a traveler, I plan a **day-by-day itinerary**, and can push items to my
   Google Calendar so they show up alongside everything else in my life.
4. As a traveler, I save **places** (sights, restaurants) with location + notes
   and see them on a map, and tick them off as visited.
5. As a traveler, I keep a **packing checklist** I can reuse across trips.
6. As a traveler, I track **expenses** per trip and see the running total.
7. As a traveler, I keep **flights & documents** (booking confirmations, hotel
   vouchers, passport scans) in one place — pulled from Gmail/Drive when possible.

## Stack

- **Frontend:** Kotlin Multiplatform + Compose Multiplatform — one codebase for
  **Android** + **adaptive Web (wasmJs)**. Clean-arch layering (see `conventions`).
- **Backend:** Supabase (Postgres + Auth + RLS + Storage). Google sign-in.
- **Server logic:** Supabase Edge Functions / a Cloudflare Worker **only** where a
  server-held secret is required — specifically the Google (Calendar/Gmail/Drive)
  OAuth token exchange and the Booking.com API key. Pure CRUD stays client→Supabase.
- **Hosting:** Cloudflare Pages (web), `staging` + `production`.
- **Mobile delivery:** Firebase App Distribution (Android APK from CI).
- **CI/CD:** GitHub Actions.
- **Design:** repo-owned manifest in `design/` (tool: `none` to start — agent-driven;
  switch to Stitch/Claude later via `design/config.yml`).

### Module map (KMP)

```
shared/      domain (model/repository/usecase) + data (dto/mapper/datasource/repository) + di
composeApp/  Compose UI: theme, navigation (adaptive), presentation/<feature>, platform mains
supabase/    migrations (schema + RLS), config.toml
design/      tokens.json + DESIGN.md + screens + config.yml
```

Package root: `com.albert.myvacation`.

## Data model (Supabase tables)

Everything is scoped to a trip; sharing is a membership join table.

| Table | Purpose | Key columns |
| ----- | ------- | ----------- |
| `profiles` | public profile mirror of `auth.users` | `id` (=auth uid), `display_name`, `email`, `avatar_url` |
| `trips` | top-level vacation | `id`, `owner_id`, `name`, `destination`, `country`, `start_date`, `end_date`, `cover_color` |
| `trip_members` | sharing / collaborators | `trip_id`, `user_id`, `role` (`owner`/`editor`/`viewer`) |
| `itinerary_items` | day-by-day plan | `trip_id`, `day_date`, `start_time`, `title`, `place_id?`, `google_calendar_event_id?` |
| `places` | saved places + map | `trip_id`, `name`, `category`, `lat`, `lng`, `address`, `visited` |
| `packing_items` | packing checklist | `trip_id`, `label`, `category`, `quantity`, `packed` |
| `expenses` | spend tracking | `trip_id`, `description`, `amount_cents`, `currency`, `paid_by`, `spent_on` |
| `documents` | docs vault | `trip_id`, `title`, `type`, `google_drive_file_id?`, `url?` |
| `flights` | flight details | `trip_id`, `airline`, `flight_number`, `departure_at`, `arrival_at`, `confirmation_code`, `source` |

### Auth & access model

- Supabase Auth with **Google** as the only provider to start.
- A trigger creates a `profiles` row on sign-up; creating a trip also inserts an
  `owner` row in `trip_members`.
- **RLS is membership-based**, not owner-based, so sharing works:
  - `is_trip_member(trip_id)` → can `select`.
  - `is_trip_editor(trip_id)` (role owner/editor) → can `insert`/`update`/`delete`.
  - `trips`: members read; owner/editor update; only owner deletes.
- Default-deny: RLS on, only the policies we add. See `supabase/migrations/`.

## Integrations ("don't reinvent the wheel")

| Need | Service | How | Secret home |
| ---- | ------- | --- | ----------- |
| Itinerary ↔ calendar | **Google Calendar** | push itinerary items as events; store `google_calendar_event_id` for two-way updates | user OAuth (Google) |
| Flights & bookings | **Gmail** | parse confirmation emails → prefill `flights`/`documents` | user OAuth (Google) |
| Documents | **Google Drive** | link/store vouchers & scans; keep `google_drive_file_id` | user OAuth (Google) |
| Find stays | **Booking.com** | search accommodations for a destination | API key (server-side) |

These call third-party APIs that need server-held tokens, so the OAuth exchange
and Booking key live behind a Supabase Edge Function / Worker — never in the
client. The client only ever holds the Supabase publishable key (safe under RLS).

## Environment matrix

| | local | staging | production |
| - | ----- | ------- | ---------- |
| Web host | `localhost` (gradle dev server) | Cloudflare Pages (preview) | Cloudflare Pages |
| Supabase | shared project (or local stack) | staging project | production project |
| Android | debug APK | Firebase App Distribution | Firebase App Distribution |
| OAuth redirect | `http://localhost:*` | staging Pages URL | prod Pages URL |

## External services & the secret each needs

See `SECRETS.md` (generated) for the authoritative, ordered checklist. Summary:

- `SUPABASE_URL`, `SUPABASE_PUBLISHABLE_KEY` — client config (build-time).
- `SUPABASE_SERVICE_ROLE_KEY` — edge functions only (never shipped).
- Google OAuth **client id + secret** — in Supabase Auth provider config.
- Google API scopes (Calendar/Gmail/Drive) — consent screen + token exchange.
- `BOOKING_API_KEY` — server-side only.
- Cloudflare API token, Firebase service account — CI deploy/distribution.

## Build / run

```bash
./gradlew :composeApp:wasmJsBrowserDevelopmentRun          # web (dev)
./gradlew :composeApp:wasmJsBrowserDistribution            # web (prod bundle)
./gradlew :composeApp:assembleDebug -Pandroid.enabled=true # android (needs Android SDK)
```

Supabase config is injected at build time from `SUPABASE_URL` /
`SUPABASE_PUBLISHABLE_KEY` (gradle prop or env) into a generated `AppConfig`.

## Build order (pipeline status)

1. ✅ Architecture (this doc)
2. ✅ Frontend skeleton (KMP modules, DI, nav, theme)
3. ✅ Design manifest (tokens + theme)
4. ✅ Supabase schema + RLS + auth wiring
5. ✅ First slice: Trips (auth + list/create), extensible to all features
6. ✅ CI/CD workflows + secrets manifest
7. ⏳ Remaining feature slices (itinerary, places, packing, expenses, docs, flights)
8. ⏳ Integrations (Google Calendar/Gmail/Drive, Booking.com) — need OAuth setup
</content>
