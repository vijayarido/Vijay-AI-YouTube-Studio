# Architecture Note (Phase 1)

Date: 24 December 2026

## What exists in the repository before coding

- The repository was created empty for this project.
- No code, no workflows, no secrets.

## Blueprint alignment

The blueprint asks for a layered Android app:

- UI: Compose + ViewModel (MVVM, StateFlow)
- Domain: job state machine, skill interfaces
- AI provider layer: Gemini + OpenAI-compatible adapters, fallback
- Media layer: Media3, TTS, ASR, captions, thumbnail
- YouTube layer: OAuth, Data API v3, Analytics API, resumable upload
- Data: Room, DataStore, app-private files
- Security: Keystore AES-GCM, TLS only, log redaction

## Phase 1 decisions (and reasons)

1. **Single Gradle module `app`** with package layers (`core/*`, `features/*`).
   Reason: Phase 1 code is small; one module gives a fast, reliable first
   build. Splitting into `core:*` and `features:*` Gradle modules is a
   mechanical step for Phase 2 once shared domain code exists.

2. **Manual dependency container (`AppGraph`) instead of Hilt.**
   Reason: one graph with three objects. Hilt adds KSP and codegen to the
   build for no Phase 1 gain. Revisit in Phase 2 when repositories and
   ViewModels grow.

3. **DataStore Preferences for settings; no Room yet.**
   Reason: Phase 1 has only key/value settings (language, onboarding flag,
   provider config, encrypted key). Room arrives with jobs in Phase 3.

4. **`HttpURLConnection` + `org.json` for provider calls; no Retrofit/OkHttp yet.**
   Reason: one GET request for model listing. The provider call is isolated
   in `AiRepository`, so the blueprint's `LlmProvider` interface and Retrofit
   client can replace it in Phase 2 without touching the UI.

5. **Google Identity / OAuth from `AuthorizationClient`** (planned Phase 2).
   Phase 1 has no OAuth, so no client secret or token exists anywhere.

6. **Strings in `res/values/strings.xml` (+ `values-hi`, `values-gu`).**
   Language switch recreates the Compose context with the chosen locale.
   Stored in DataStore. No app restart needed.

7. **Debug-signed APK for the Phase 1 gate.** A release upload key is not
   in the repo and must never be committed.

## Security rules kept in Phase 1

- API key is encrypted with Android Keystore AES-256-GCM before storage.
- Only ciphertext goes to DataStore.
- No key is written to logs. No request logging interceptor exists.
- `usesCleartextTraffic=false`, so all traffic is HTTPS.
- `allowBackup=false`, so the app data is not in cloud backups.
- Custom provider base URL must be a valid http(s) URL; shown to the user in
  the input field.

## Next architecture steps (Phase 2)

- Add `LlmProvider` interface + Gemini/OpenAI-compatible adapters + fallback.
- Add YouTube OAuth (Google Identity) and channel connect.
- Split `core:*` Gradle modules if the code size needs it.
