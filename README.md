# Vijay AI YouTube Studio

Native Android app (Kotlin + Jetpack Compose). It runs a YouTube content pipeline:
research -> script -> fact check -> video -> captions -> thumbnail -> SEO -> upload -> analytics.

The product specification is the blueprint:
`Vijay_AI_YouTube_Studio_Complete_Project_Blueprint.pdf` (v1.0, 24 December 2026).

## Download (Phase 1 preview APK)

- Release page: https://github.com/vijayarido/Vijay-AI-YouTube-Studio/releases/tag/v0.1.0-phase1
- APK: https://github.com/vijayarido/Vijay-AI-YouTube-Studio/releases/download/v0.1.0-phase1/Vijay-AI-YouTube-Studio-v0.1.0-phase1-debug.apk

The APK is debug-signed. Requirement: Android 8.0+ (API 26+).

## Current status: Phase 1 (foundation) - preview APK

Built in Phase 1:

- Splash screen (real initialization, no fake delay).
- Onboarding with live language switch: Hindi, Gujarati, English.
- AI provider setup screen:
  - Providers: Google Gemini, Groq, OpenRouter, Custom (OpenAI-compatible).
  - Real "Test Connection" call to the provider to list live models.
  - Pick a default model from the live list.
  - Key is stored encrypted with Android Keystore (AES-256-GCM).
  - Delete key.
- Dashboard shell with 5 tabs (Home, Discover, Create, Library, Analytics).
  - Home shows real settings state (AI configured or not).
  - Tabs that are not built yet show the phase in which they arrive.
  - Start Automation is disabled with a visible reason.
- Settings: language, AI provider entry, version, delete all app data.
- Unit tests for the provider catalog.

Not built yet (later phases): YouTube OAuth, channel connect, topic research,
script, fact check, storyboard, TTS, video editor, captions, thumbnail, SEO,
upload, analytics. See `docs/PHASE_PLAN.md` and `docs/PHASE_1_REPORT.md`.

## Build

Requirements: JDK 17, Gradle 8.11.1, Android SDK with platform 36 and
build-tools 36.0.0.

```bash
cd android
gradle testDebugUnitTest assembleDebug
```

Debug APK: `android/app/build/outputs/apk/debug/app-debug.apk`

## Project layout

```
android/app/src/main/java/com/vijayai/studio/
  core/designsystem/   Theme (black + gold)
  core/i18n/           AppLanguage
  core/security/       KeystoreVault (AES-256-GCM key vault)
  core/settings/       DataStore settings
  core/ai/             Provider catalog, connection test, model list
  features/splash/     Splash screen
  features/onboarding/ Onboarding + language
  features/ai/         AI provider settings (screen + ViewModel)
  features/dashboard/  Dashboard shell with 5 tabs
  features/settings/   Settings
docs/                  Architecture, phase plan, phase reports, OAuth setup
scripts/               Secret scan
```

## Secrets

No API keys, tokens or keystores are in this repository. The user enters keys
in the app; the app encrypts them on the device with Android Keystore.

## Limitations (Phase 1)

- Debug APK only, not a Play Store build.
- No YouTube connect, no publishing, no analytics yet.
- App language switch covers screens built so far.
- No device test was run by the build pipeline (no device in CI). Install on
  an Android 8+ phone to check.

## License

MIT. See `LICENSE`.
