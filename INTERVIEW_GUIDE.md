# Interview preparation

## 60-second demo
1. Find jobs: tap a listing, read the preview, Save.
2. Applications: open it, tap "Move to Applied".
3. Schedule an interview for tomorrow and add it to the calendar.
4. Dashboard: the chart, weekly goal and next interview have all updated.
5. Tap "Move to Offer" for the confetti, then finish on the prep cards.

## Likely questions
**Why MVVM?** The ViewModel survives configuration changes and holds no views, so its logic can be unit tested.

**What happens on rotation?** The Activity is recreated, the ViewModel stays. Typed text is restored from view state, and a saved `populated` flag stops the database copy overwriting it.

**And on process death?** The ViewModel is lost. `SavedStateHandle` keeps the record id, search query and filter.

**Why set the binding to null in `onDestroyView`?** A Fragment can outlive its view (for example on the back stack), so keeping the binding leaks the views.

**Why `repeatOnLifecycle`?** It stops collecting when the screen is not visible and restarts when it returns.

**Explicit vs implicit Intent?** Explicit names the class (opening the edit screen). Implicit names an action and Android picks the app (share, email, browser).

**Why are the DTO fields nullable?** Gson can put null into a non-null Kotlin property, which crashes later.

**How are duplicate saved jobs prevented?** A unique index on `remoteSlug` plus `OnConflictStrategy.IGNORE`.

**How does restore handle conflicts?** Records match on a stable `uid`; the newer `updatedAt` wins. See `planMerge`.

**What would you improve?** Caching more than one page with Room, Hilt for dependency injection, deletion sync, and release shrinking with R8.

**Why WorkManager for reminders?** The work is deferrable and must survive the app closing or a reboot. Delivery time is approximate; an exact alarm would need a special permission.

**How did you upgrade the database safely?** `MIGRATION_1_2` adds three columns, and `MigrationTest` checks that version 1 rows survive.

**How does the chart work?** `DonutChartView` draws arcs in `onDraw` and a `ValueAnimator` grows them.

**How does offline mode work?** `JobRepository` saves the first page to a cache file and returns it if the request fails. Your own applications are always in Room.

**How does infinite scroll work?** The list asks for the next page near the end. The ViewModel ignores the call while a page is loading or when the API has no next link.

**How does skill matching work?** A whole-word search over title, tags and description, so Java does not match JavaScript. It is keyword matching, not AI.

**How are passwords protected?** Only a salted PBKDF2 hash is stored. This protects the stored value, but on-device accounts are not a substitute for server authentication, which is what the Firebase option provides.

**How do you keep users' data apart?** `UserScopedRepository` switches to a separate database for whoever is signed in.

**Why FileProvider?** Other apps cannot read private files, so it grants temporary access to one file.

**Why no storage or camera permission?** The system pickers and camera app do that work and return only the chosen file.

## Debugging practice
- Filter Logcat by `Lifecycle`, rotate the device and explain the order of callbacks.
- Filter by `okhttp` to see the API request.
- Open App Inspection > Database Inspector to watch rows change.

## Resume bullets (use once you have run and understood the app)
- Built a Kotlin job-application tracker (MVVM, Room, Retrofit, Navigation, Material 3).
- Added optional Firebase authentication and Firestore backup with timestamp-based merge.
- Added interview reminders with WorkManager, a custom animated chart and a Room migration.
- Wrote unit and instrumented tests and set up GitHub Actions to build the APK.
