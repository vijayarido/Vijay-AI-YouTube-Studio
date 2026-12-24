# Phase Plan (from blueprint Section 25)

Each phase stops at its gate for owner review. Gate failures block the next phase.

| Phase | Scope | Gate |
|---|---|---|
| 1 | Foundation: project, theme, navigation, onboarding, dashboard shell, settings, secure key vault, AI provider setup (real connection test + live model list) | APK builds and installs; navigation and vault tests |
| 2 | Account & AI: Google OAuth, YouTube channel connect/reconnect/disconnect, provider layer with fallback and rate limits | Real channel and real key pass |
| 3 | Content intelligence: topic research (search.list + videos.list), scoring, script, fact check, storyboard; job state machine with checkpoints and resume | Orchestrator + resume tests |
| 4 | Video production: assets, TTS, editor (Media3), captions, thumbnail, preview | Real device Short render |
| 5 | Publishing: SEO metadata, upload queue, review before publish, auto publish, schedule, history | Private test upload verified |
| 6 | Analytics: reports, dashboard, recommendations; Library; app settings polish | Numbers match YouTube Studio |
| 7 | Final: E2E tests, security, performance, recovery, release APK | All acceptance criteria |

## Phase 1 status

See `docs/PHASE_1_REPORT.md`.
