# SECRETS & manual setup — myVacation

> This is the **only** list of things a human must do. The agent has done
> everything else. Work top to bottom; each step says where to do it and which
> GitHub secret to paste the result into
> (repo → Settings → Secrets and variables → Actions → New repository secret).

## 1. Supabase (database + auth)
- [ ] Create a Supabase project (one for prod; optionally a second for staging).
      → https://supabase.com/dashboard
- [ ] Copy **Project URL** → secret `SUPABASE_URL`.
- [ ] Copy **anon/publishable key** → secret `SUPABASE_PUBLISHABLE_KEY`.
- [ ] Apply the schema: paste `supabase/migrations/001_init.sql` then
      `002_trip_content.sql` into the SQL editor (or `supabase db push` after
      `supabase link`).
- [ ] (Later, for integrations) copy the **service_role key** → set it only as an
      edge-function secret (`supabase secrets set SUPABASE_SERVICE_ROLE_KEY=...`),
      NEVER a client/web secret.

## 2. Google sign-in
- [ ] Google Cloud Console → create OAuth 2.0 **Web** client.
      Authorized redirect URI: `https://<project-ref>.supabase.co/auth/v1/callback`.
- [ ] Paste **client id + secret** into Supabase → Authentication → Providers →
      Google (these are `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET`).
- [ ] Supabase → Authentication → URL Configuration: add the prod + staging
      Pages URLs and `http://localhost:8080` (and `http://localhost:*`).

## 3. Cloudflare (web hosting)
- [ ] Create a Pages project named `myvacation`. → https://dash.cloudflare.com
- [ ] Create an API token (Pages + Workers edit) → secret `CLOUDFLARE_API_TOKEN`.
- [ ] Copy your **Account ID** → secret `CLOUDFLARE_ACCOUNT_ID`.
- [ ] Map domains: prod domain → `main` branch; `staging.<domain>` → `staging`.

## 4. Firebase App Distribution (Android)
- [ ] Create a Firebase project + register the Android app (package
      `com.albert.myvacation`) → copy the **App ID** → secret `FIREBASE_APP_ID`.
- [ ] Create a service account with "Firebase App Distribution Admin", download
      the JSON key, paste its **full contents** → secret `FIREBASE_SERVICE_ACCOUNT`.
- [ ] App Distribution → create a tester group named `testers` (matches the workflow).

## 5. Integrations ("don't reinvent the wheel") — when those slices land
- [ ] Google Cloud Console → enable **Calendar API**, **Gmail API**, **Drive API**;
      add the matching OAuth scopes to the consent screen (request incrementally).
- [ ] Booking.com → obtain an API key → edge secret `BOOKING_API_KEY`.
- [ ] Implement the edge functions in `supabase/functions/` (token exchange,
      calendar-sync, gmail-import, booking-search).

## 6. Branch protection (repo → Settings → Branches)
- [ ] Protect `main` and `staging`: require PR + passing `CI`, block force-push.

## 7. MCP env vars (let the agent run things — see `mcp/` + `secrets-manager`)
Set as shell env vars; never commit real values. Servers without a var set stay
disconnected.
- [ ] `GITHUB_PAT` — GitHub → Settings → Developer settings → tokens (repo + workflow).
- [ ] `SUPABASE_ACCESS_TOKEN` — supabase.com/dashboard/account/tokens.
- [ ] `SUPABASE_PROJECT_REF` — Supabase Project Settings → General → Project ID.

---
When boxes 1–4 are checked, the pipeline is live: push to a `claude/*` branch →
PR → merge to `staging` → run **Deploy Web** (staging) from the Actions tab.
Promote to `main` for production. Sync CI secrets in one shot with
`bin/secrets-sync.sh` after filling `secrets/secrets.local.env`.
