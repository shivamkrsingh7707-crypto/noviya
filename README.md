# Noviya v2.0 — FocusX × StudyToken

## What's New in v2.0
- **Real-Time Token Fix:** Uses `UsageEvents` (`ACTIVITY_RESUMED`/`ACTIVITY_PAUSED`) for second-accurate foreground tracking, auto-syncs on app resume & every 15s, and awards **5 Tokens per 1 minute**.
- **Liquid Glass UI & Smooth Tap Effects:** Spring press-scale micro-interactions and translucent specular glass cards.
- **Notes Upgrade:** Subject folders, **exact uncropped photos** with fullscreen viewer, **Pencil & Color Sketch** pad, and **Interactive Mindmap Creator**.
- **Top-Right Settings:** Toggle animations, toggle Liquid Glass & intensity, switch 5 UI color themes, and **Google-only Sign-In**.

## Enabling Google Sign-In & Live Top 20 Leaderboard
1. Add `app/google-services.json` from Firebase Console (enable **Google** sign-in provider & **Cloud Firestore**).
2. Paste your Firebase **Web Client ID** into `app/src/main/res/values/strings.xml` (`google_web_client_id`).
