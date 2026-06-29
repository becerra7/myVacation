# Secrets manifest — myVacation

> Index of every secret: name, what uses it, scope, and home. **No values here.**
> Values live in `secrets/secrets.local.env` (gitignored) and are synced to
> GitHub Actions for CI-scoped ones via `bin/secrets-sync.sh`.

| Name | Used by | Scope | Home | Set? |
| ---- | ------- | ----- | ---- | ---- |
| `SUPABASE_URL` | web+mobile build | CI/runtime | GitHub Actions | ☐ |
| `SUPABASE_PUBLISHABLE_KEY` | web+mobile build | CI/runtime | GitHub Actions | ☐ |
| `SUPABASE_SERVICE_ROLE_KEY` | edge functions only | runtime | Supabase/edge secret | ☐ |
| `CLOUDFLARE_API_TOKEN` | web deploy | CI/runtime | GitHub Actions | ☐ |
| `CLOUDFLARE_ACCOUNT_ID` | web deploy | CI/runtime | GitHub Actions | ☐ |
| `FIREBASE_APP_ID` | mobile deploy | CI/runtime | GitHub Actions | ☐ |
| `FIREBASE_SERVICE_ACCOUNT` | mobile deploy | CI/runtime | GitHub Actions | ☐ |
| `GOOGLE_CLIENT_ID` | Supabase Google auth + integrations | runtime | Supabase Auth provider / edge secret | ☐ |
| `GOOGLE_CLIENT_SECRET` | Supabase Google auth + integrations | runtime | Supabase Auth provider / edge secret | ☐ |
| `BOOKING_API_KEY` | booking-search edge fn | runtime | edge secret | ☐ |
| `GITHUB_PAT` | GitHub MCP | local MCP | shell/keychain | ☐ |
| `SUPABASE_ACCESS_TOKEN` | Supabase MCP | local MCP | shell/keychain | ☐ |
| `SUPABASE_PROJECT_REF` | Supabase MCP (project) | local MCP | shell/keychain | ☐ |
| `E2E_TEST_EMAIL` | Playwright auth | test | local mirror (+ Actions if CI e2e) | ☐ |
| `E2E_TEST_PASSWORD` | Playwright auth | test | local mirror (+ Actions if CI e2e) | ☐ |

Legend: **CI/runtime** → only in GitHub Actions (write via `gh secret set`, never
read back). **runtime** → server-held (Supabase Auth config / edge-function
secret), never shipped to the client. **local MCP** → only in your machine's
shell/keychain. **test** → staging-only credentials.

> The client only ever holds `SUPABASE_URL` + `SUPABASE_PUBLISHABLE_KEY` (safe
> under RLS). The Google integration tokens and `BOOKING_API_KEY` live behind
> edge functions — see `supabase/functions/README.md`.
