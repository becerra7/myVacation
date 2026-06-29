# Edge functions (server-held secrets)

Anything that needs a secret the client must not hold lives here (Deno). These are
the "don't reinvent the wheel" integrations — they exchange/refresh Google OAuth
tokens and call third-party APIs server-side.

Planned functions (stubs to implement as those feature slices land):

- `google-token-exchange/` — exchange the Google OAuth code for access/refresh
  tokens; store refresh token server-side (never in the client).
- `calendar-sync/` — push/patch itinerary items to Google Calendar; write back the
  `google_calendar_event_id`.
- `gmail-import/` — scan for flight/hotel confirmation emails, parse, and create
  `flights` / `documents` rows.
- `booking-search/` — proxy Booking.com accommodation search using `BOOKING_API_KEY`.

Secrets used (set via `supabase secrets set` / GitHub Actions — see SECRETS.md):
`SUPABASE_SERVICE_ROLE_KEY`, `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`,
`BOOKING_API_KEY`.

Run locally: `supabase functions serve <name>`.
