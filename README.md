# StudyToken Android App

A Kotlin + Jetpack Compose study motivation app featuring:
- **3-Phase Custom Splash Screen**: Pure black (`#000000`) canvas, white (`#FFFFFF`) bowl outline, three angled amber (`#E59A24` / `#F0A830`) steam lines, and rotating amber progress arc.
- **Study App Screen-Time Tracker**: Add any installed study app and earn **5 Tokens per 1 minute** of recorded usage (`UsageStatsManager` + `WorkManager`).
- **Real-Time Top 20 Leaderboard**: Live Firestore listener (`limit(20)`) with automatic offline preview fallback.
- **Private Notes**: Text and photo notes stored privately in Room + internal app storage.
- **Syllabus Tracker**: Add subjects and chapters with status tracking (`Not Started`, `In Progress`, `Completed`).

## GitHub Actions CI
Push this repository to GitHub; `.github/workflows/android-build.yml` uses JDK 17 + Gradle 8.9 to run `gradle assembleDebug` and upload `app-debug.apk`.

## Enabling Live Firebase Top 20 Leaderboard
1. Create a free Firebase project in the Firebase Console.
2. Register an Android app with package name `com.study.tokenapp`.
3. Enable **Anonymous Authentication** and **Cloud Firestore**.
4. Download `google-services.json` and place it at `app/google-services.json` (the build script applies the Google Services plugin automatically when this file is present).
# noviya
