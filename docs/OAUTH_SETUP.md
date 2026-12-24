# YouTube OAuth Setup (needed for Phase 2)

The app never stores a client secret. The owner must do these steps in Google Cloud:

1. Create a Google Cloud project.
2. Enable **YouTube Data API v3** and **YouTube Analytics API**.
3. Configure the OAuth consent screen. Add your own Google account as a test user.
4. Create an **Android OAuth client**:
   - Package name: `com.vijayai.studio`
   - Signing SHA-1: from the keystore that signs the installed APK
     (`keytool -list -v -keystore <keystore> -alias <alias>`).
5. For the debug APK, the debug keystore SHA-1 is different from a release
   keystore. Add both clients (one per certificate) or build with one keystore.

Scopes (asked only when the feature is used):

- `youtube.upload` - upload videos, set thumbnails
- `youtube.readonly` - read channel and video data
- `yt-analytics.readonly` - analytics reports
- `youtube.force-ssl` - captions and playlist (optional feature)

Notes from the blueprint:

- In **Testing** status the authorization can expire after 7 days. Reconnect
  from the app when that happens.
- A public release with sensitive scopes needs Google verification.
- `videos.insert` and `search.list` have separate daily buckets (about 100
  calls/day each). `videos.list` / `channels.list` use the 10,000 unit pool.
- Always send `privacyStatus` explicitly. `schedule` = `private` + future `publishAt` (UTC).
- After upload, verify the real `privacyStatus` with `videos.list`.
