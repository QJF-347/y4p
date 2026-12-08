# Orange Admin portal

Admin portal for registering and managing businesses, built with Bun, React 19,
Tailwind CSS v4 and shadcn-style components. It talks to the Fastify backend in
`backend/` following `API_CONTRACT.md`.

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
| `/` | Businesses list, dashboard stats, search, delete. |
| `/businesses/new` | Full-screen create form (branch + owner login + logo). |
| `/businesses/:id/edit` | Edit name, location and active flag. |

Routing is a small `history`-based router in `src/lib/router.ts`; the Bun server
serves `index.html` for every path, so deep links and reloads work.

## Auth & data

Access and refresh tokens are kept in `localStorage`; `src/lib/api.ts` attaches
the bearer token and, on a `401`, rotates the refresh token once before retrying.
A stored session is re-validated with `GET /auth/me` on startup and dropped only
if the API answers `401`.

A **business** is a branch plus the OWNER account that signs in to its POS, so
creating one is two API calls:

| Form field | API |
|---|---|
| Business name | `branch.name` |
| Branch code | `branch.code` — immutable after creation, `^[A-Z0-9-]{2,12}$` |
| Location or description | `branch.location` |
| Active flag (edit only) | `branch.is_active` |
| Owner name / email / password | `POST /auth/users` (`role: OWNER`, `branch_ids: [new branch]`) |
| Logo | `POST /media`, sent as `branch.logo_url` |
| Delete | `DELETE /branches/{id}` (soft delete; `409` while devices or pending payments exist) |
| Stats strip | `GET /dashboard/summary` |

`POST /branches`, `PATCH /branches/{id}` and `POST /auth/users` require the OWNER
role; listing works for MANAGERs scoped to their branches.

If the owner account cannot be created (for example the email is already taken),
the newly created branch is deleted again so no unreachable business is left
behind.

### Known gaps in the current API

- `branch` has no logo column in `DATA_CONTRACT.md` v1. The form uploads the file
  through `/media` and sends `logo_url`; today `POST /branches` strips the unknown
  key, so cards fall back to initials until the field is added.
- There is no user-update endpoint, so an existing business's owner credentials
  cannot be edited — only its name, location and active flag.
- The portal no longer has price/currency/title fields: `branch` has nowhere to
  store them. If pricing belongs to a business, it needs a contract change first.

## Structure

```
src/
  components/ui/        shadcn-style primitives (button, input, textarea, label, card, dialog)
  components/           app shell, router link, logo picker
  pages/                login, businesses list, new business, edit business
  lib/api.ts            typed API client, session store and auth flows
  lib/router.ts         history router (usePathname / navigate)
  lib/businesses.ts     formatting and branch-code helpers
  index.ts              Bun server: /api/* proxy + SPA fallback
```
