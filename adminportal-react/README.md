# Orange Admin portal

Admin portal for registering and managing client businesses, built with Bun,
React 19, Tailwind CSS v4 and shadcn-style components. It talks to the Fastify
backend in `backend/` following `API_CONTRACT.md`.

Developers use it to create a business (name, description, logo, owner email and
password) and then hand the owner their credentials for orangemain and
orangeadmin. Branches are not created from the portal.

## Running

The portal needs the API (default `http://localhost:8080`). It proxies `/api/*`
to it from the Bun server, so the browser stays same-origin and the backend needs
no CORS configuration.

```bash
bun install          # install dependencies
bun dev              # Tailwind watch + dev server on http://localhost:3000
bun run css:watch    # recompile src/styles.css on change
bun run css:build    # one-off minified Tailwind compile
bun run build        # compile CSS, then production build to dist/
bun start            # serve the production build
bun run typecheck
```

| Variable | Side | Default | Purpose |
|---|---|---|---|
| `BACKEND_URL` | server (`src/index.ts`) | `http://localhost:8080` | Target of the `/api/*` proxy. |
| `BUN_PUBLIC_API_BASE` | browser | `/api/v1` | Call the API on another origin directly (that origin must allow CORS). |

Tailwind CSS is compiled by `@tailwindcss/cli` from `src/index.css` into
`src/styles.css`, which `src/index.html` links. `src/styles.css` is generated and
git-ignored, so run `css:build` (or keep `css:watch` running) after adding class
names that are not already in the source.

## Screens

| Route | Screen |
|---|---|
| `/login` | Sign in with an OWNER account (`POST /auth/login`). |
| `/` | Dashboard: registered businesses, search, edit and delete. |
| `/metrics` | Business and branch visualisations computed from `GET /businesses`. |
| `/settings` | Theme, API connection check, account and local data. |
| `/businesses/new` | Create a business (details + logo + owner login). |
| `/businesses/:id/edit` | Edit name, description and logo. |

Routing is a small `history`-based router in `src/lib/router.ts`; the Bun server
serves `index.html` for every path, so deep links and reloads work.

## Auth & data

Access and refresh tokens are kept in `localStorage`; `src/lib/api.ts` attaches
the bearer token and, on a `401`, rotates the refresh token once before retrying.
A stored session is re-validated with `GET /auth/me` on startup and dropped only
if the API answers `401`.

A **business** is registered and managed through `/businesses`; it owns zero or
more branches (created by the owner in orangemain) and the OWNER account that
signs in to them.

| Form field | API |
|---|---|
| Business name | `business.name` |
| Description | `business.description` |
| Logo | `POST /media`, sent as `business.logo_url` |
| Owner email / password | `email` + `password` on `POST /businesses` (the API creates the OWNER account) |
| List | `GET /businesses` (`{ data: Business[] }`) |
| Edit | `PATCH /businesses/{id}` (`name`, `description`, `logo_url`) |
| Delete | `DELETE /businesses/{id}` — removes the business and every related branch |

`POST`, `PATCH` and `DELETE` on `/businesses` require the OWNER role; listing works
for MANAGERs scoped to their businesses.

### Known gaps in the current API

- There is no user-update endpoint, so an existing business's owner credentials
  cannot be edited — only its name, description and logo.

## Structure

```
src/
  components/ui/        shadcn-style primitives (button, input, textarea, label, card, dialog)
  components/           app shell, router link, logo picker
  pages/                login, businesses dashboard, metrics, settings,
                        new business, edit business
  lib/api.ts            typed API client, session store and auth flows
  lib/router.ts         history router (usePathname / navigate)
  lib/preferences.ts    localStorage-backed theme preference
  lib/businesses.ts     date and initials helpers
  index.ts              Bun server: /api/* proxy + SPA fallback
```
