# 04 — Defense Keyword Glossary & Evaluator Q&A

If the evaluator points to a keyword in the code and asks *"What does this mean?"*, use these crisp, accurate definitions.

---

## 1. Architecture & Pattern Keywords

| Keyword | Plain-English Meaning & How We Used It |
|---|---|
| **MVVM (Model–View–ViewModel)** | Separates UI (`AlertsScreen` / `LoginScreen`), state & presentation logic (`MainViewModel` / `AuthViewModel`), and data (`AlertRepository` / Room / Firebase). UI observes state instead of calling databases directly. |
| **Repository Pattern** | `AlertRepository` acts as a single source of truth that coordinates cloud data (`Firebase`) and local persistence (`Room`), enforcing business rules like department filtering and soft-delete checks. |
| **Offline-First Caching** | Cloud `/announcements` are saved into local SQLite (`Room`). Even without internet, students can still view, search, and read previously synced alerts. |
| **Soft Delete (`isDeleted`)** | Instead of permanently erasing a row (`DELETE`), `AlertDao.softDelete(id)` sets `isDeleted = 1`. Queries filter `WHERE isDeleted = 0`, and cloud sync skips re-inserting any soft-deleted ID so it stays deleted. |
| **Single Source of Truth** | Room's `getAllAlerts()` `LiveData` is the single stream driving `AlertsScreen`; cloud updates write to Room, and Room automatically notifies the UI. |

---

## 2. Android & Kotlin Keywords

| Keyword | Plain-English Meaning & How We Used It |
|---|---|
| **Jetpack Compose** | Android's modern declarative UI toolkit. Instead of XML `RecyclerView` adapters, screens are `@Composable` functions (`AlertsScreen`, `NewsScreen`) that recompose automatically when state changes. |
| **`ComposeView` & `ViewCompositionStrategy`** | `ComposeView` embeds Compose UI inside a `Fragment`. `DisposeOnViewTreeLifecycleDestroyed` ensures the Compose tree is disposed cleanly when the Fragment's view is destroyed, preventing memory leaks. |
| **`LiveData` vs `MutableLiveData` vs `MediatorLiveData`** | `MutableLiveData` is private and writable inside a ViewModel; `LiveData` is read-only for the UI; `MediatorLiveData` (`MainViewModel._alerts`) observes `allAlerts` from Room and transforms `AlertEntity` → `AlertData`. |
| **Kotlin Coroutines (`viewModelScope`, `suspend`, `Dispatchers.IO`, `await()`)** | Lightweight async execution. `suspend` marks functions that pause without blocking the UI thread; `Dispatchers.IO` runs database/network work on background I/O threads; `.await()` converts Firebase `Task` callbacks into sequential coroutine calls. |
| **Room (`@Entity`, `@Dao`, `@Database`)** | Abstraction over SQLite. `@Entity` defines the table (`AlertEntity`), `@Dao` defines compile-time checked SQL queries (`AlertDao`), and `@Database` (`AppDatabase`) manages the DB instance. |
| **KSP (Kotlin Symbol Processing)** | Compiler plugin (`ksp(libs.androidx.room.compiler)`) that generates Room's SQLite implementation code at build time, faster than legacy KAPT. |
| **`OnConflictStrategy.REPLACE`** | Tells Room: if an `AlertEntity` with the same primary key `id` already exists, replace it with the updated row instead of crashing. |
| **WorkManager (`CoroutineWorker`)** | Android's guaranteed background job scheduler (`ReminderWorker`) that runs scheduled reminders even if the app is closed or the device restarts. |
| **`PendingIntent` & `FLAG_IMMUTABLE`** | A wrapped `Intent` given to the Android OS notification system so tapping a notification opens `AnnouncementDetailActivity` later. `FLAG_IMMUTABLE` is required on Android 12+ for security. |
| **`NotificationChannel`** | Required on Android 8.0+ (`Build.VERSION_CODES.O`) to group notifications (`CHANNEL_URGENT` with high importance/vibration vs `CHANNEL_GENERAL`). |

---

## 3. Firebase & Security Keywords

| Keyword | Plain-English Meaning & How We Used It |
|---|---|
| **Firebase RTDB (Realtime Database)** | Cloud NoSQL JSON tree (`/announcements`, `/news`, `/users`, `/global_notifications`) that pushes updates in real time over persistent connections. |
| **`ValueEventListener` vs `ChildEventListener`** | `ValueEventListener` returns the entire list snapshot on any change (used in `NewsFragment` & `NotificationFragment`); `ChildEventListener` fires per-item events (`onChildAdded`, `onChildChanged`) for incremental sync (`AlertsFragment`, `MainActivity`). |
| **FCM (Firebase Cloud Messaging)** | Push notification service (`MyFirebaseMessagingService`) that wakes the app in the background/killed state via device `fcmToken` or topic `"all_students"`. |
| **Email Verification (`isEmailVerified`)** | Business rule in `AuthViewModel` blocking unverified accounts from entering `MainActivity` until the student clicks the verification link. |
| **RBAC (Role-Based Access Control)** | Users have a `role` (`"student"` vs `"admin"`). Mobile signup forces `role = "student"`, and `AdminGuard` on the Web dashboard restricts publishing to admins. |
| **Deep Linking** | Opening a specific screen (`AnnouncementDetailActivity`) directly from a notification tap using `announcementId` / `relatedId` extras. |

---

## 4. Likely Evaluator Defense Questions & Answers

1. **Q: Why do you use both Firebase RTDB and Room? Isn't Firebase enough?**
   **A:** Firebase provides real-time cloud sync across devices, while Room provides **offline-first persistence**, instant local search/filtering, and soft-delete tracking (`isDeleted`) without re-fetching from the network.

2. **Q: What happens if a user deletes an alert on their phone—won't Firebase re-download it?**
   **A:** No. `AlertDao.softDelete(id)` marks `isDeleted = 1`. When Firebase syncs `/announcements`, `AlertRepository.saveAnnouncementFromCloud()` checks `if (existing != null && existing.isDeleted) return`, so deleted alerts stay hidden.

3. **Q: How do you prevent duplicate notifications when the user opens the app?**
   **A:** In `MainActivity.startNotificationListener()`, we record `startTime = System.currentTimeMillis() - 5000` and only trigger `showLocalNotification()` for notifications where `timestamp >= startTime && !isRead`.

4. **Q: How do you stop a student from both Liking and Disliking a news post?**
   **A:** `NewsFragment.handleLike()` and `handleDislike()` enforce mutual exclusion: adding a like removes `/news/{id}/dislikes/{uid}`, and adding a dislike removes `/news/{id}/likes/{uid}`.

5. **Q: How do you prevent a student from changing their own `role` to `"admin"` in Profile Settings?**
   **A:** `AuthViewModel.updateUserName()` writes strictly to `/users/{uid}/name` rather than overwriting the entire `User` object, and mobile `signUp()` always initializes `role = "student"`.

6. **Q: Why do you have both `MyFirebaseMessagingService` and `MainActivity.startNotificationListener()`?**
   **A:** FCM (`MyFirebaseMessagingService`) handles push notifications when the app is **backgrounded or killed**; `MainActivity`'s RTDB `ChildEventListener` delivers instant in-app local notifications while the app is **open in the foreground**.

7. **Q: How does department targeting work?**
   **A:** Each student's department is fetched from `/users/{uid}/department` in `AlertsFragment`. `AlertRepository.saveAnnouncementFromCloud()` only caches announcements where `targetDepartment` is `"ALL"` or matches the student's department.
