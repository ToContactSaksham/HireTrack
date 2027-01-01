# HireTrack

An Android app that tracks job applications and pulls live openings from a public API. Written in Kotlin with XML layouts and MVVM.

## Features
- **Accounts:** sign up and log in; each account has its own applications and profile
- **Profile:** skills, experience, education, resume upload and a 2-minute intro video
- **Dashboard:** animated ring chart, weekly goal, next interview, tappable status cards
- **Applications:** search, filter, sort, favourites, swipe to delete with undo
- **Pipeline:** move a job from Saved to Offer in one tap, with confetti for an offer
- **Interviews:** date and time pickers, add to calendar, notification about an hour before
- **Job feed:** live listings with preview sheet, pull to refresh, one-tap save
- **Interview prep:** 20 flip cards with progress tracking
- **Settings:** light, dark or system theme, CSV export, optional Firebase backup

- **Skill matching:** shows which of your skills each listing mentions, with a best-match sort
- **Offline-first feed:** cached first page when offline, more pages as you scroll
- **Insights:** weekly application chart and conversion funnel
- **Home screen widget** and an app icon shortcut to add an application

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
| Custom views and animation | `ui/views`, `PrepFragment` |
| Background work and notifications | `reminder/InterviewReminders.kt` |
| Database migration | `AppDatabase.MIGRATION_1_2`, `MigrationTest` |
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

## How accounts and files are stored
Without Firebase, accounts live only on the device and passwords are kept as salted PBKDF2 hashes. With Firebase set up, sign-in uses Firebase Authentication. Profiles, resumes and videos stay in the app's private storage in both cases, so uninstalling the app deletes them.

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
Job data comes from the [Arbeitnow API](https://www.arbeitnow.com/blog/job-board-api), which mostly lists European jobs and asks commercial users to contact the author. Skill matching is a simple keyword search, not a judgment of fit.
