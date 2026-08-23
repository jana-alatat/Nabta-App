# Nabta — Android (Java + XML)

A native Android client for the same Nabta backend used by the web app. This is a
**completely separate project** — it doesn't touch or depend on the web project's
files at all, but it talks to the exact same REST API.

## Before you open this in Android Studio

1. **Set your backend URL.** Open `app/src/main/res/values/strings.xml` and set
   `api_base_url` to your deployed backend (the same Render URL you used for the
   web app's `VITE_API_URL`), ending in `/api/`. It currently defaults to:
   ```
   https://nabta-backend.onrender.com/api/
   ```
   Change this to *your* actual Render URL if it's different.

2. **Open the project folder** (this folder, not a subfolder) in Android Studio via
   *File → Open*. Android Studio will run Gradle sync automatically.

3. **About the Gradle wrapper**: this project ships `gradle-wrapper.properties`
   (pointing at Gradle 8.7) but not the wrapper `.jar` binary, since it can't be
   generated without network access here. Android Studio handles this
   automatically — on first open it will either use its bundled Gradle or prompt
   you to download the wrapper. If it doesn't, run **View → Tool Windows → Gradle
   → (refresh icon)**, or from a terminal in this folder: `gradle wrapper`
   (requires Gradle installed once, only to regenerate the wrapper files).

4. Run the app on an emulator or a real device (minSdk 24 / Android 7.0+).

## Status — Phase 5 complete — all 5 phases done 🌱

- [x] **Phase 1 — Auth foundation**: project scaffold, full networking layer
      (Retrofit + OkHttp + Gson) matching every backend endpoint, secure token
      storage (`EncryptedSharedPreferences`), and three fully working screens:
      **Login**, **Register**, **Forgot Password** — all calling the real backend.
- [x] **Phase 2 — Real Dashboard screen**: plant/XP card, today's progress card,
      2x2 stats grid, goals list (`RecyclerView`, each with a working "Check in
      today" button that calls the real API and refreshes the screen), recent
      activity feed (`RecyclerView`), pull-to-refresh, and logout.
- [x] **Phase 3 — Full Goals screen**: category filter chips (All/Health/Learning/
      Personal/Work, calling the real `?category=` query param), summary row
      (active/completed/average progress), "+ Add" opens a dialog to create a
      goal, per-goal delete (with a confirm dialog) and check-in, pull-to-refresh.
      Dashboard now refreshes automatically (`onResume`) whenever you come back
      from the Goals screen, so anything you did there shows up immediately.
- [x] **Phase 4 — Progress screen**: 2x2 stats grid (streak/XP/goals completed/
      level), a real weekly bar chart built from `GET /progress/weekly` (7
      programmatically-drawn bars, proportional to each day's value), a level
      card (XP progress bar + XP until next level), and a read-only goal
      progress list. Reachable from the Dashboard's "View all" link next to
      Recent Activity — matching the web app's navigation exactly.
- [x] **Phase 5 — Profile screen**: profile card (avatar initial, name, email,
      mini stats), account details with a real view/edit toggle (name + email,
      saved via `PUT /users/profile`), and three working settings switches
      (reminders, growth notifications, quiet mode) — each one calls
      `PUT /users/settings` immediately on toggle and reverts itself visually if
      the save fails, so the switch never lies about what's actually saved.
      Reachable from a new 👤 icon in the Dashboard's top bar.

The app now covers everything the web app does: Login, Register, Forgot
Password, Dashboard, Goals (create/check-in/delete/filter), Progress (weekly
chart + level), and Profile (edit + settings) — all talking to the same
backend.

## Project structure

```
app/src/main/java/com/nabta/app/
├── model/       POJOs matching the backend's JSON exactly (User, Goal, Settings,
│                Stats, DashboardResponse, ProgressPoint, ActivityItem,
│                AuthResponse, AuthRequests — request bodies, ApiError)
├── network/
│   ├── ApiService.java      Retrofit interface — every backend endpoint
│   ├── ApiClient.java       Retrofit singleton (base URL from strings.xml)
│   ├── AuthInterceptor.java attaches the saved JWT as Bearer token automatically
│   └── ErrorUtils.java      parses backend error JSON + friendly network-error text
├── util/
│   ├── SessionManager.java  encrypted on-device token storage (~localStorage)
│   └── DateUtils.java       parses backend ISO timestamps, "time ago" labels,
│                             "Month Year" formatting, same-day check-in check
└── ui/
    ├── LoginActivity.java
    ├── RegisterActivity.java
    ├── ForgotPasswordActivity.java
    ├── DashboardActivity.java   calls GET /dashboard, refreshes on every resume
    ├── GoalAdapter.java         RecyclerView adapter for the Dashboard's mini goal list
    ├── ActivityAdapter.java     RecyclerView adapter for the activity feed
    ├── GoalsActivity.java       full Goals screen: filter, create, delete, check-in
    ├── GoalsAdapter.java        RecyclerView adapter for the full Goals list (has delete)
    ├── ProgressActivity.java    weekly chart, level card, goal progress list
    ├── GoalProgressAdapter.java read-only RecyclerView adapter for goal progress rows
    └── ProfileActivity.java     view/edit profile, settings switches, logout
```

## Notes

- Render's free tier sleeps after 15 minutes idle — the first request after that
  can take 30-60s. `ApiClient` sets generous timeouts, and `ErrorUtils` shows a
  clear message for this case instead of a scary raw timeout error.
- The `AuthInterceptor` automatically attaches `Authorization: Bearer <token>` to
  every request once logged in — no screen needs to handle this manually.
- The Dashboard's "Today's progress" is shown as a percentage + horizontal bar
  rather than the web app's circular ring — a native circular progress view is
  extra custom-view work saved for a later polish pass; the data and logic are
  identical to the web version.
- The Dashboard's mini goal cards (`item_goal.xml`/`GoalAdapter`) and the full
  Goals screen's cards (`item_goal_full.xml`/`GoalsAdapter`) are deliberately
  separate layouts/adapters — the full screen has a delete button the Dashboard
  mini cards don't, mirroring how the web app keeps those two views distinct.
- The weekly chart on the Progress screen is built with plain `View` bars sized
  programmatically (no charting library added) — same data as the web app's CSS
  bar chart, just drawn natively instead.
- `ProgressActivity` loads stats → weekly chart → goals sequentially (one
  callback triggers the next) rather than in parallel, since this project uses
  plain Retrofit callbacks with no coroutines/RxJava. Simple and predictable,
  just not the fastest possible load — fine for this data size.
- Like the web app, the settings switches only save the preference — no real
  push/email notifications are wired up behind them yet (matches the web app's
  same current state, by the same earlier decision to hold off on that).

## What's not built (known gaps, same as the web app)
- No edit-goal UI (create/delete/check-in only — same gap as the web app)
- No real push/email notifications behind the settings switches
- Reset-password screen isn't built (Forgot Password sends the request; actually
  resetting with the token is a `PUT /auth/reset-password/:token` call the
  `ApiService` already supports, just no screen calls it yet)
