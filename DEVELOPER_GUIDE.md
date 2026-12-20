# ClearAR — Developer Guide

ClearAR is a Kotlin / Jetpack Compose Android application designed for real-time accounts receivable (AR) recovery backed by **Firebase Authentication (Google Sign-In)**, **Cloud Firestore** (named database), and **Firebase AI Logic** (Gemini models secured with **Firebase App Check**).

The Firestore schema is intentionally platform-agnostic so matching **iOS**, **Windows**, and **Web** clients can sync against the exact same collections in real time.

---

## 1. Architecture & Package Layout

ClearAR follows **MVVM** with unidirectional state via Kotlin `StateFlow` and Compose `collectAsStateWithLifecycle()`.

```
app/src/main/java/com/example/
├── MainActivity.kt                  # App Check init, edge-to-edge, Auth gate, adaptive NavBar/NavRail, NavHost
├── auth/
│   └── AuthHelpers.kt               # Credential Manager Google Sign-In (silent + interactive) & NonCancellable sign-out
├── data/
│   ├── ClearARAiService.kt          # Firebase AI Logic: multi-turn startChat streaming + structured JSON triage
│   └── ClearARRepository.kt         # Named Firestore DB real-time Snapshot Flows & partial updates
├── domain/
│   └── ClearAREngine.kt             # Pure deterministic math: aging, late fees, KPIs, CSV, templates, local analyst
├── firebase/
│   ├── AppCheckHelper.kt            # Debug (sync .commit()) & release (reCAPTCHA Enterprise) App Check setup
│   └── FirestoreErrorHandler.kt     # Structured Firestore error logging helper
├── model/
│   └── ClearARModels.kt             # Firestore DTOs (@Keep/@DocumentId/@ServerTimestamp) + UI/AI models
├── ui/
│   ├── components/
│   │   └── LiquidGlassComponents.kt # LiquidGlassBackdrop, GlassCard, ClearARMonogram, AnalystOrb, charts
│   ├── screens/
│   │   ├── AuthScreen.kt            # Google Sign-In onboarding screen
│   │   ├── WorkspaceScreen.kt       # Ledger, KPI grid, aging bar, search/sort/filter, invoice cards
│   │   ├── WorkspaceDialogs.kt      # Invoice editor, CSV import, new workspace dialogs
│   │   ├── StudioScreen.kt          # 5-stage Escalation Studio, tones, SMS/Call/Audit logs
│   │   ├── AnalystScreen.kt         # Multi-turn Gemini chat + Local Verified mode + Saved Reports
│   │   ├── TriageSection.kt         # Score & Decide structured JSON triage UI
│   │   └── SettingsScreen.kt        # Account, theme, glass intensity, 7 languages, late-fee policy, ROI
│   └── theme/
│       ├── Color.kt                 # Obsidian / Alabaster palette tokens & aging bucket colors
│       ├── Type.kt                  # Bundled Google Fonts (Instrument Serif, Plus Jakarta Sans, JetBrains Mono)
│       └── Theme.kt                 # ClearARTheme + LocalClearARColors + GlassIntensity
└── viewmodel/
    └── ClearARViewModel.kt          # Reactive Combine pipelines, preferences sync, chat history, triage state
```

### App Identity & SDK Targets
- **Application ID:** `com.aistudio.clearar.kxvqmb`
- **R-class Namespace:** `com.example`
- **SDK:** `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`
- **Key Dependencies:** Jetpack Compose BOM, Material 3, Navigation Compose, Firebase BoM `35.1.0` (`firebase-auth`, `firebase-firestore`, `firebase-ai`, `firebase-appcheck-recaptcha`, `firebase-appcheck-debug`), Credential Manager + Google ID, Robolectric `4.16.1`.

---

## 2. Authentication (Google Sign-In via Credential Manager)

ClearAR enforces **Google Sign-In only** (no anonymous or email/password auth):

- **Silent Auto Sign-In:** `attemptAutoSignIn()` uses `GetGoogleIdOption` with `setFilterByAuthorizedAccounts(true)`.
- **Interactive Sign-In:** `onGoogleSignInClicked()` uses `GetSignInWithGoogleOption`.
- **Important Rules:**
  - Always pass `R.string.default_web_client_id` (generated from `app/google-services.json` by the Google Services plugin) — never hardcode a `.apps.googleusercontent.com` ID.
  - Keep **one** credential option per `GetCredentialRequest`.
  - Sign-out runs inside `NonCancellable` to clear both Credential Manager state and `Firebase.auth`.
- **Testing with a Test User:** Because Credential Manager authenticates real Google accounts, use a dedicated QA Gmail account (e.g., `your-qa-account@gmail.com`) registered on the emulator/device to test live Firestore sync and Gemini AI Logic calls.

---

## 3. Cloud Firestore Schema & Cross-Platform Sync Contract

- **Firebase Project ID:** `gen-lang-client-0494759752`
- **Named Database ID:** `ai-studio-android-clearar-5cdaeb51-60dd-4a3d-b97b-40f674dc2ea7` (stored in `R.string.firestore_database_id`).
- **Always** initialize Firestore using the explicit named database ID (`Firebase.firestore(databaseId)`); never call the parameterless `Firebase.firestore`.

### Collections (Per-User Isolated)
All paths live under `/users/{userId}/`:

| Collection Path | Document Model | Access |
|---|---|---|
| `/users/{userId}/workspaces/{workspaceId}` | `Workspace` | Owner read/create/update/delete |
| `/users/{userId}/workspaces/{workspaceId}/invoices/{invoiceId}` | `Invoice` | Owner read/create/update/delete |
| `/users/{userId}/reports/{reportId}` | `SavedReport` | Owner read/create/delete (`update: false`) |
| `/users/{userId}/preferences/{prefId}` | `UserPreferences` | Owner read/create/update/delete |

### Schema Invariants (Enforced by `firestore.rules`)
- Document IDs must match `^[a-zA-Z0-9_\-]+$` (1–128 chars).
- Never persist the `@DocumentId` field (`id`) inside Firestore write maps.
- Boolean flag is named `sampleEntry` (avoids Kotlin/JavaBean `is`-prefix stripping in Firestore `CustomClassMapper`).
- `createdAt` and `updatedAt` must use `FieldValue.serverTimestamp()` and satisfy `<= request.time`.
- Updates MUST use partial `.update(...)` maps and never overwrite immutable fields (`userId`, `workspaceId`, `createdAt`).
- `followUpLogs` is bounded to max 50 map entries; `Invoice.status` must be one of `Open`, `Partial`, `Escalated`, `Promised`, `Disputed`, `Paid`, `Written Off`.
- `Workspace.currency` must be one of `USD`, `EUR`, `GBP`, `INR`, `AED`, `JPY`, `CAD`, `AUD`.
- `UserPreferences.languageCode` must be one of `en`, `es`, `fr`, `de`, `hi`, `ar`, `ja`.

### Connecting iOS, Windows, and Web Clients
To sync additional platforms in real time:
1. Register each platform app (iOS bundle ID, Web app) in Firebase project `gen-lang-client-0494759752` (or use the Firebase REST/C++/Web SDK on Windows).
2. Enable Google Sign-In so `request.auth.uid` matches across devices.
3. Point each client SDK to database ID `ai-studio-android-clearar-5cdaeb51-60dd-4a3d-b97b-40f674dc2ea7`.
4. Read/write the exact paths and JSON shapes defined in `/firebase-blueprint.json`.

---

## 4. Firebase App Check & AI Logic (Gemini)

ClearAR requires **no `GEMINI_API_KEY`**. All Gemini requests authenticate via **Firebase App Check** and `Firebase.ai`.

### App Check Initialization
`configureAppCheck(this, intent)` **must** run in `MainActivity.onCreate()` right after `super.onCreate(savedInstanceState)` and before `setContent`:
- **Debug builds:** Reads `FIREBASE_APPCHECK_DEBUG_TOKEN` from the launch `Intent`, stores it with **synchronous `.commit()`** (not `.apply()`), and installs `DebugAppCheckProviderFactory`.
- **Release builds:** Installs `RecaptchaAppCheckProviderFactory` using `R.string.recaptcha_site_key`.

### Multi-Turn Chat (`ClearARAiService.streamChat`)
Maintains up to 16 recent turns in memory via `model.startChat(history = ...).sendMessageStream(userMessage)`:

| UI Tier | Model ID | Thinking Level | Fallback |
|---|---|---|---|
| `Balanced` | `gemini-4-hydrogen` | `LOW` | `gemini-3.5-flash-lite` (`MINIMAL`) |
| `Deep` | `gemini-4-hydrogen` | `MEDIUM` | `gemini-3.5-flash-lite` (`MINIMAL`) |
| `Interactive` | `gemini-3.8-flash` | `LOW` | `gemini-3.5-flash-lite` (`MINIMAL`) |
| `Fast` | `gemini-3.5-flash-lite` | `MINIMAL` | — |

- Split timeouts: `25_000L` ms primary, `35_000L` ms fallback.
- Failover triggers only on timeouts, `QuotaExceededException` (429), or transient 429/503/504 `ServerException`s — never on HTTP 400/403, App Check errors, or `CancellationException`.
- Supports 4 system-instruction personas: **Strategist**, **Diplomat**, **Auditor**, **CFO**.

### Score & Decide Triage (`ClearARAiService.scorePortfolioDecisions`)
Uses **Firebase AI Logic Structured JSON Output** (`Schema.obj(...)` + `responseMimeType = "application/json"` + `maxOutputTokens = 4096`) streamed on `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`).

Each evaluated invoice returns:
- `riskScore` (`0–100`)
- `confidencePct` (`50–99`)
- `category` (`Legal Review`, `Senior Outreach`, `Settlement Offer`, `Friendly Reminder`, `Monitor`, `Write-Off Review`)
- `escalateNow` (`Boolean`)
- `waiveLateFee` (`Boolean`)
- `recommendedStage` (`1–5`)
- `rationale` (concise string)

---

## 5. Deterministic Domain Engine (`ClearAREngine.kt`)

All core math runs locally and deterministically without network calls:
- **Aging Buckets:** `Current` (`<=0d`), `1–30`, `31–60`, `61–90`, `90+`.
- **Late Fee Formula:** When `autoCalculateFees` is true and `daysOverdue > gracePeriodDays`:
  - `chargeableDays = daysOverdue - gracePeriodDays`
  - `interest = principal * (annualInterestRate / 100) * (chargeableDays / 365)`
  - `totalFee = interest + flatLateFee`
- **Priority Score:** `max(0, daysOverdue) * amount` (`0` for `Paid`/`Written Off`).
- **CSV Safety:** RFC-4180 quote-aware parser; exporter prefixes formula triggers (`=`, `+`, `-`, `@`, `\t`, `\r`) with `'`.

---

## 6. Adaptive UI, Theming & Accessibility

- **Layouts:** `BoxWithConstraints` switches from bottom `NavigationBar` (`< 700.dp`) to side `NavigationRail` (`>= 700.dp` tablets/foldables), with `widthIn(max = 900.dp)` content constraints.
- **Themes:** Obsidian (dark) and Alabaster (light) with adjustable `GlassIntensity` (`CRISP`, `BALANCED`, `ULTRA`).
- **Typography:** Bundled local `.ttf` fonts in `app/src/main/res/font/` (`instrument_serif`, `plus_jakarta_sans`, `jetbrains_mono`).
- **Accessibility:** Interactive controls maintain `48.dp` minimum touch targets (`heightIn(min = 48.dp)` / `minimumInteractiveComponentSize()`) and explicit `testTag` identifiers for UI automation.

---

## 7. Building & Testing

### Compile Debug APK
```bash
./gradlew :app:assembleDebug
```

### Run Unit & Robolectric Feature Tests
Tests live in `app/src/test/java/com/example/ClearARFeatureTest.kt` (pinned to `@Config(sdk = [36])` for Robolectric `4.16.1`).
```bash
./gradlew :app:testDebugUnitTest
```

### Run Firestore Security Rules Tests
With the Firestore emulator running on `127.0.0.1:8085`:
```bash
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```

### Static Security Gates
Confirm no prohibited auth calls or parameterless Firestore instances exist:
```bash
grep -rnE "signInAnonymously|signInWithEmailAndPassword|\.apps\.googleusercontent\.com|Firebase\.firestore|FirebaseFirestore\.getInstance\(\)" app/src/main/
```

---

## 8. Troubleshooting

- **HTTP 403 / App Check error on AI calls:** Ensure the app runs on a device/emulator with the registered debug token passed via launch intent (debug) or valid `recaptcha_site_key` (release), and verify `configureAppCheck(this, intent)` runs before `setContent`.
- **Google Sign-In fails on emulator:** Confirm the emulator has Google Play Services signed into a Google account and that `app/google-services.json` contains your keystore's SHA-1 certificate hash.
- **Firestore `PERMISSION_DENIED`:** Check that the document omits `id`, uses `FieldValue.serverTimestamp()` for timestamps, uses valid enum strings (`currency`, `status`, `languageCode`), and passes the matching `userId`.
- **Note on SQL / External Server SDKs:** ClearAR is currently a serverless Android client backed by Firebase Firestore + AI Logic. If you later need Cloud SQL for PostgreSQL or server-side Gemini SDKs, deploy a separate authenticated API gateway (e.g., Cloud Run) rather than embedding DB credentials or API keys in the APK.
