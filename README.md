# Y4P

> "To go wrong in one's own way is better than to go right in someone else's."
> — Fyodor Dostoyevsky, _Crime and Punishment_

An offline-first, multi-branch retail Point-of-Sale (POS), inventory, and M-Pesa reconciliation system built for the Kenyan retail sector.

The repository is a monorepo composed of three core modules sharing a strict data and transport specification ([DATA_CONTRACT.md](./DATA_CONTRACT.md), [API_CONTRACT.md](./API_CONTRACT.md)):

| Module        | Path                            | Role                                                                                                   |
| ------------- | ------------------------------- | ------------------------------------------------------------------------------------------------------ |
| Backend API   | [`backend/`](./backend)         | Central TypeScript/Fastify server, PostgreSQL persistence, sync engine, and M-Pesa Daraja gateway      |
| POS Terminal  | [`orangemain/`](./orangemain)   | Offline-first Kotlin Multiplatform (KMP) checkout, local SQLite storage, and STK Push client           |
| Admin Console | [`orangeadmin/`](./orangeadmin) | Native Android Jetpack Compose app for branch management, catalog, device provisioning, and BI reports |

---

## Architecture & Core Capabilities

- **Offline-first POS (`orangemain`)**: Local SQLDelight database stores categories, products, carts, and sales on-device. Cash and card checkouts complete offline; sales queue locally and push deterministically on reconnect.
- **Record-type-aware synchronization**:
  - **Sales & sale items** are append-only with client-generated UUIDs. The server applies each sale exactly once inside a database transaction and decrements `stock_quantity` as a relative delta.
  - **Categories & products** use timestamp-based conflict resolution with server clock-skew guards (`CLOCK_AHEAD`) and audit logging of dropped stale writes (`SYNC_STALE_WRITE`).
  - **Sync cycle**: Runs on app launch, periodically in the background, and on manual trigger (`POST /sync/push`, `GET /sync/pull`, `POST /devices/heartbeat`).
- **M-Pesa Daraja STK Push & Reconciliation**:
  - Supports `CASH`, `CARD`, `MPESA`, and `SPLIT` (cash + M-Pesa) tenders, with all monetary values stored as integer KES cents (`*_cents`).
  - Normalizes Kenyan phone numbers to E.164 (`+254...`), enforces whole-shilling Daraja constraints, deduplicates in-flight STK requests, and expires stale `PENDING` attempts via a background sweeper.
  - Idempotent callback ingestion (`POST /payments/daraja/callback`) backed by a shared secret, raw payload archiving, and a manual reconciliation queue for late or unmatched callbacks.
- **Role & Device Scoping**:
  - Admin accounts use Argon2id password hashing, short-lived JWT access tokens, and rotating refresh tokens with reuse detection (`OWNER` and branch-scoped `MANAGER` roles).
  - POS terminals are provisioned by an admin and authenticate via `X-Device-Token` (QR code or text credential transfer from `orangeadmin` to `orangemain`) with revocation and heartbeat tracking.
- **Catalog Media & BI Reporting**:
  - Product image uploads (`POST /media`, up to 2 MB JPEG/PNG/WebP/GIF) or external URLs.
  - Daily sales trends (`1..90` days) and branch revenue/stock/device comparisons.

---

## Tech Stack

### Backend (`backend/`)

- **Runtime & Language**: Node.js (`>=22`), TypeScript `5.9` (`tsx`, ESM)
- **Web Framework**: Fastify `5` (`@fastify/multipart`)
- **Database**: PostgreSQL (`pg` `8.16`, raw SQL migrations)
- **Validation & Security**: Zod `4`, `jose` (JWT), `@node-rs/argon2` (password hashing), `uuid` (UUIDv7/v5)
- **External Integration**: Safaricom Daraja STK Push REST API (with `DARAJA_FAKE` dev/test mode)
- **Testing**: Node.js built-in test runner (`node --import tsx --test`)

### POS Application (`orangemain/`)

- **Platform**: Kotlin Multiplatform (`2.4.21`) targeting **Android**, **Desktop (JVM)**, **iOS**, and **Web (JS / WasmJS)**
- **UI**: Compose Multiplatform (`1.12.2`), Material 3, Navigation Compose
- **Local Storage**: SQLDelight `2.4` (`OrangeDatabase`, async driver across Android, JVM SQLite, Native/iOS, and Web SQL.js worker)
- **Networking & Serialization**: Ktor Client `3.1` (`CIO`, `Darwin`, `JS`), `kotlinx-serialization-json`, `kotlinx-datetime`
- **DI & Images**: Koin `4.1`, Coil 3 (`coil-network-ktor3`)
- **Android Hardware**: ZXing Embedded (`4.3.0`) for QR credential scanning

### Admin Application (`orangeadmin/`)

- **Platform & Language**: Android (`minSdk 24`, `targetSdk 36`, `compileSdk 37`), Kotlin `2.4.10`
- **UI & Navigation**: Jetpack Compose (Material 3, Navigation 3, Adaptive Navigation Suite), Canvas charts
- **DI**: Dagger Hilt (`2.60.1`) with KSP
- **Networking**: Retrofit `3.0`, OkHttp `5.5` (auth interceptor + token authenticator), Gson converter
- **Storage & Security**: Jetpack DataStore Preferences, `androidx.security:security-crypto`, `androidx.biometric`
- **Media & Utilities**: Coil 3, Zelory Compressor, ZXing Core (QR generation), Accompanist Permissions

---

## Repository Structure

```text
y4p/
├── backend/
│   ├── migrations/              # SQL schema migrations (001_init .. 003_split_tender)
│   ├── src/
│   │   ├── lib/                 # DB pool, JWT, audit log, idempotency, rate limiter, time/ID helpers
│   │   ├── payments/            # Safaricom Daraja STK client
│   │   ├── routes/              # auth, catalog, media, stats, sync, payments, reconciliation
│   │   └── scripts/             # migrate, seed-owner, bootstrap-owner
│   └── test/                    # Integration tests (auth, catalog, sync, payments, stats)
├── orangeadmin/
│   └── app/src/main/java/com/sixteenhalves/orangeadmin/
│       ├── components/          # Shared UI and QR code generator
│       ├── di/                  # Hilt modules
│       ├── domain/              # Models, SessionManager, EventManager, preferences
│       ├── nav/                 # Navigation 3 routes and shells
│       ├── ntwk/                # Retrofit service, ApiConfig, auth interceptor/authenticator
│       ├── repository/          # Admin, User, Biometric, Settings, Snapshot repositories
│       ├── screens/             # Dashboard, Branches, Devices, Inventory, Reports, Settings
│       └── viewmodels/          # AuthViewModel, MainViewModel
├── orangemain/
│   ├── androidApp/              # Android entry point + QR scanner
│   ├── desktopApp/              # JVM Desktop entry point
│   ├── iosApp/                  # Xcode iOS entry point
│   ├── webApp/                  # Browser JS / WasmJS entry point
│   └── shared/src/commonMain/   # Shared Compose UI, SQLDelight schema, Ktor client, SyncService
├── qa/                          # End-to-end verification scripts (qa1.py, qa2.py, qa3.py)
├── API_CONTRACT.md              # v1 REST & sync protocol specification
└── DATA_CONTRACT.md             # Locked v1 entity schemas, invariants, and state machines
```

---

## Getting Started

### 1. Backend (`backend/`)

**Prerequisites**: Node.js `>=22`, PostgreSQL.

```bash
cd backend
cp .env.example .env
npm install
```

Configure `.env` (key variables):

| Variable                                                      | Description                                                            | Default                                          |
| ------------------------------------------------------------- | ---------------------------------------------------------------------- | ------------------------------------------------ |
| `PORT` / `HOST`                                               | HTTP bind address                                                      | `8080` / `0.0.0.0`                               |
| `DATABASE_URL`                                                | PostgreSQL connection string                                           | `postgres://orange:orange@localhost:5432/orange` |
| `JWT_SECRET`                                                  | Signing key (min 32 characters)                                        | Dev fallback in `config.ts`                      |
| `DARAJA_FAKE`                                                 | Set `1` to simulate STK pushes locally without Safaricom network calls | `0` (`.env.example`: `1`)                        |
| `DARAJA_CONSUMER_KEY` / `_SECRET` / `_PASSKEY` / `_SHORTCODE` | Safaricom Daraja credentials                                           | Sandbox defaults                                 |
| `DARAJA_CALLBACK_URL` / `DARAJA_CALLBACK_SECRET`              | Public callback endpoint and shared auth secret                        | See `.env.example`                               |
| `MEDIA_DIR` / `RAW_PAYLOAD_DIR`                               | Local directories for uploaded product images and raw Daraja callbacks | `./var/media` / `./var/raw-payloads`             |
| `SEED_ADMIN_EMAIL` / `SEED_ADMIN_PASSWORD`                    | Optional startup owner bootstrap credentials                           | —                                                |

Run migrations, seed the initial `OWNER` account, and start the server:

```bash
npm run migrate
npm run seed:owner       # Defaults to admin@orange.local / admin1234 if env vars omitted
npm run dev              # Development watch mode (or: npm run build && npm start)
```

Verify types and tests (tests run against PostgreSQL):

```bash
npm run typecheck
npm test
```

### 2. POS Client (`orangemain/`)

Default API base URL is configured in `SetupViewModel` (`https://y4p.onrender.com`) and can be overridden on the terminal Setup screen.

```bash
cd orangemain

# Android
./gradlew :androidApp:assembleDebug

# Desktop (JVM)
./gradlew :desktopApp:run
./gradlew :desktopApp:hotRun --auto

# Web
./gradlew :webApp:wasmJsBrowserDevelopmentRun
./gradlew :webApp:jsBrowserDevelopmentRun

# iOS: open orangemain/iosApp in Xcode

# Tests
./gradlew :shared:jvmTest
./gradlew :shared:testAndroidHostTest
./gradlew :shared:wasmJsTest
./gradlew :shared:jsTest
```

### 3. Admin App (`orangeadmin/`)

Server URL is configured in [`ApiConfig.kt`](./orangeadmin/app/src/main/java/com/sixteenhalves/orangeadmin/ntwk/ApiConfig.kt).

```bash
cd orangeadmin
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

---

## Provisioning Flow

1. Start the backend, run migrations, and seed an `OWNER` account.
2. Sign in on `orangeadmin`, create a branch (e.g., `NBO-CBD-01`), and register a POS device under that branch.
3. Open the device's credential share dialog in `orangeadmin` to display the QR code and copyable credential payload.
4. Scan the QR code or paste the credentials into the Setup screen of `orangemain`. The terminal stores the `X-Device-Token` and begins syncing catalog items and sales automatically.

---

## API Overview (`/api/v1`)

Full request/response envelopes and error codes are documented in [`API_CONTRACT.md`](./API_CONTRACT.md).

- **Health**: `GET /health`
- **Auth**: `POST /auth/login`, `POST /auth/refresh`, `POST /auth/logout`, `GET /auth/me`, `POST /auth/users`, `DELETE /auth/account`
- **Catalog & Branches**: CRUD for `/branches`, `/branches/:id/categories`, `/branches/:id/products`, `POST /products/:id/restock`, `GET /branches/:id/sales`
- **Media**: `POST /media`, `GET /media/:file`
- **Devices**: `POST /branches/:id/devices`, `GET /branches/:id/devices`, `POST /devices/heartbeat`, `DELETE /devices/:id`, `DELETE /devices/:id/permanent`
- **Sync**: `POST /sync/push`, `GET /sync/pull`
- **Payments & Reconciliation**: `POST /payments/stk-push`, `GET /payments/:id`, `POST /payments/daraja/callback`, `GET /reconciliation/payments`, `POST /reconciliation/payments/:id/resolve`
- **Stats & Reports**: `GET /dashboard/summary`, `GET /branches/:id/stats/today`, `GET /branches/:id/reports/sales-trend`, `GET /reports/branch-comparison`
