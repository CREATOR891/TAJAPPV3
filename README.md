# TAJ APP — Native Android

Kotlin + Jetpack Compose + Material 3. Supabase backend. Map: MapLibre + OpenStreetMap. No WebView.

## What works in this version
- Intro video (`res/raw/intro.mp4`), then one-question-per-screen onboarding (city, occupation, occupation-specific questions).
- Real Supabase sign-in: e-mail + required phone, 6-digit code, resend timer, session restore, sign out.
- Home with the TAJ sections (they open a "in development" screen), palettes, map tab, profile tab.

Not built yet: the sections themselves, search, orders, listings, photo upload, notifications, localisation (screens are Russian only).

## Build
GitHub Actions builds a debug APK on push to `main` or manually (Actions → Build TAJ APP APK → Run workflow). Download the `TAJ-APP-debug-apk` artifact.

## Map
By default the map uses the public OpenStreetMap tile server, which is only meant for light use. For a released app set a style URL from your tile provider:
- GitHub: Settings → Secrets and variables → Actions → secret `MAP_STYLE_URL`
- Local: `MAP_STYLE_URL=...` in `local.properties`

## Supabase
URL and the publishable key are in `data/Supa.kt` (safe to ship). Never put the service_role key in the app.
Sign-in needs the "Magic link" e-mail template to contain `{{ .Token }}` so users receive the 6-digit code.
