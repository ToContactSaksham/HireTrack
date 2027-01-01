# HireTrack

An Android app that tracks job applications and pulls live openings from a public API. Written in Kotlin with XML layouts and MVVM.

## Features
- Dashboard with counts by status and response rate
- Add, view, edit and delete applications; search, filter by status, swipe to delete with undo
- Live job feed with search and a remote-only filter; save a job in one tap (no duplicates)
- Open a posting, email the recruiter or share a job through other apps
- Works offline for your own data; optional Firebase sign-in and cloud backup
- Light and dark theme

## Skills demonstrated
| Skill | Where to look |
|---|---|
| Kotlin, coroutines, Flow | every ViewModel |
| XML layouts, Material Design 3 | `app/src/main/res` |
| Activity and Fragment lifecycle | `DetailFragment` (binding cleanup), `ui/Extensions.kt`, `LifecycleLogger` |
| Intents and navigation | `DetailFragment`, `EditApplicationActivity`, `res/navigation/nav_graph.xml` |
| REST API, JSON, Retrofit | `data/remote` |
| Room (SQLite), CRUD | `data/local`, `data/repository` |
| Firebase Auth and Firestore | `data/cloud/CloudBackup.kt`, `firestore.rules` |
| Testing and debugging | `app/src/test`, `app/src/androidTest`, `LifecycleLogger` |
| Git, GitHub, CI | `.github/workflows/android.yml` |

## Architecture
```
Fragment / Activity  ->  ViewModel (StateFlow)  ->  Repository  ->  Room | Retrofit
     XML views                                                      Firebase (backup)
```
Dependencies are wired by hand in `HireTrackApp`.

## Run it
1. Open the folder in a recent Android Studio and let Gradle sync.
2. Install Android SDK 36 if Android Studio asks.
3. Run on an emulator or phone with Android 7.0 (API 24) or newer.

```
./gradlew testDebugUnitTest          # unit tests
./gradlew connectedDebugAndroidTest  # database and UI tests, needs a device
./gradlew assembleDebug              # APK in app/build/outputs/apk/debug
```

## Enable Firebase (optional)
1. Create a project at console.firebase.google.com and add an Android app with package `com.hiretrack.app`.
2. Put the downloaded `google-services.json` in `app/`.
3. Enable **Authentication > Email/Password** and create a **Firestore** database.
4. Paste `firestore.rules` into the Firestore Rules tab and publish.

## Push to GitHub
Create an empty repository on GitHub, then:
```
git init
git add .
git update-index --chmod=+x gradlew
git commit -m "Initial version of HireTrack"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/HireTrack.git
git push -u origin main
```
The **Actions** tab then runs the unit tests and builds an APK you can download.

## Screenshots
Add your own: dashboard, application list, job feed and dark mode.

## Credits and limits
Job data comes from the [Arbeitnow API](https://www.arbeitnow.com/blog/job-board-api), which mostly lists European jobs and asks commercial users to contact the author. The app shows only the first page of results.
