# Interview preparation

## 60-second demo
1. Dashboard: "This shows where every application stands."
2. Find jobs: search "android", tap Save.
3. Applications: open it, change the status to Interview, save.
4. Go back to the dashboard: the numbers updated by themselves (Room emits a Flow).
5. Turn on airplane mode: your saved applications still work.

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

**What would you improve?** Pagination and caching for the feed, Hilt for dependency injection, Room migrations before changing the schema, deletion sync, and release shrinking with R8.

## Debugging practice
- Filter Logcat by `Lifecycle`, rotate the device and explain the order of callbacks.
- Filter by `okhttp` to see the API request.
- Open App Inspection > Database Inspector to watch rows change.

## Resume bullets (use once you have run and understood the app)
- Built a Kotlin job-application tracker (MVVM, Room, Retrofit, Navigation, Material 3).
- Added optional Firebase authentication and Firestore backup with timestamp-based merge.
- Wrote unit and instrumented tests and set up GitHub Actions to build the APK.
