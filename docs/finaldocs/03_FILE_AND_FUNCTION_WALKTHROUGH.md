# 03 — File-by-File & Function-by-Function Walkthrough

Use this guide when the evaluator opens a specific file and asks: *"Walk me through what this file and each function inside it does."*

---

## 1. Authentication & Session Layer

### `AuthViewModel.kt`
Manages Firebase Authentication state using `LiveData` (`user`, `userRole`, `isLoading`, `error`, `updateSuccess`, `needsEmailVerification`).
- `checkExistingSession()`: Checks `auth.currentUser`. If null → clears role. If `!isEmailVerified` → flags `_needsEmailVerification`. Otherwise loads user role via `fetchUserRole()`.
- `login(email, password)`: Launches coroutine in `viewModelScope`, calls `signInWithEmailAndPassword(...).await()`, checks `isEmailVerified`, delays 300ms for auth token settle, and calls `fetchUserRole()`. Maps `FirebaseAuthException.errorCode` to readable messages.
- `signUp(email, password, name)`: Creates account via `createUserWithEmailAndPassword`, writes `User(uid, email, name, role = "student")` to `/users/{uid}`, sends verification email, and sets `_needsEmailVerification = true`.
- `resendVerificationEmail()`: Sends verification email again if `currentUser != null && !isEmailVerified`.
- `resetPassword(email)`: Calls `auth.sendPasswordResetEmail(cleanEmail)` and handles `USER_NOT_FOUND`.
- `fetchUserRole()`: Reads `/users/{uid}/role` from RTDB; defaults to `"student"` if missing.
- `updateUserName(newName)`: Writes only `/users/{uid}/name` so role/profile fields cannot be tampered with.
- `updatePassword(newPassword)`: Validates length ≥ 6, calls `currentUser.updatePassword(...)`, and catches `ERROR_REQUIRES_RECENT_LOGIN`.
- `logout()`, `clearUserRole()`, `clearError()`, `clearUpdateSuccess()`: Resets auth and UI feedback states.

---

## 2. Main Host & Tab Navigation

### `MainActivity.kt` (`FragmentActivity`)
The authenticated shell of the app.
- `onCreate()`: Redirects to `LoginActivity` if `auth.currentUser == null`. Calls `updateFCMToken()`, `requestNotificationPermission()`, `startNotificationListener()`, `handleDeepLinkIntent(intent)`, and renders `MainTabScreen` via `setContent { ... }`.
- `FragmentContainerView(fragment)`: Bridges Jetpack Compose with Android `Fragment`s (`AlertsFragment`, `NewsFragment`, `NotificationFragment`, `SettingsFragment`) using `AndroidView` + `supportFragmentManager.beginTransaction().replace(...)`.
- `handleDeepLinkIntent(intent)`: Reads `extra_alert_id` / `announcementId` / `relatedId` from notification taps and opens `AnnouncementDetailActivity`.
- `updateFCMToken()`: Saves device FCM token to `/users/{uid}/fcmToken` and subscribes to `"all_students"` topic.
- `startNotificationListener()` / `stopNotificationListener()`: Attaches/detaches `ChildEventListener` on `/users/{uid}/notifications` and `/global_notifications`, filtering by `timestamp >= startTime` to avoid re-notifying old items.
- `requestNotificationPermission()`: Requests `POST_NOTIFICATIONS` on Android 13+ (`TIRAMISU`) with a rationale dialog.

---

## 3. Data, Room & Repository Layer

### `AppDatabase.kt`
Room singleton (`alert_database`, version `4`) exposing `alertDao()` and `reminderDao()`, using `synchronized(this)` double-checked locking and `fallbackToDestructiveMigration()`.

### `AlertEntity.kt` & `RealtimeAlert.kt`
- `AlertEntity`: Room `@Entity(tableName = "alerts")` with `@PrimaryKey val id: String` and `isDeleted: Boolean = false`. `toAlertData()` converts enum strings (`type`, `priority`) safely to `AlertData`. `fromRealtimeAlert()` maps cloud models to local entities.
- `RealtimeAlert`: Firebase RTDB DTO with default values for every field (required by Firebase `DataSnapshot.getValue()`), helper getters (`displayCategory`, `displayAuthor`, `displayDepartment`), and `toAlertData()`.

### `AlertDao.kt`
Room `@Dao` interface with `suspend` write methods and reactive `LiveData` queries:
- `insert()`, `insertAll()`: Uses `OnConflictStrategy.REPLACE`.
- `getAllAlerts()`: `SELECT * FROM alerts WHERE isDeleted = 0 ORDER BY timestamp DESC`.
- `getUnreadCount()`, `getTotalCount()`: Live counts excluding soft-deleted alerts.
- `getAlertById(id)`: Point lookup used to check `isDeleted` and existing `isRead` before overwriting.
- `markAsRead(id)`, `markAsUnread(id)`, `updateReadStatus(id, isRead)`, `softDelete(id)`, `deleteAll()`.

### `AlertRepository.kt`
- `saveAnnouncementFromCloud(notice, isRead, userDepartment)`: Enforces **department filtering** (`ALL` or exact match) and **soft-delete protection** (`existing.isDeleted`), merges `isRead`, and inserts into Room on `Dispatchers.IO`.
- `insert()`, `updateReadStatus()`, `update()`, `delete()` (calls `softDelete`), `deleteAll()`.

### `MainViewModel.kt`
- Exposes `alerts` (`MediatorLiveData<List<AlertData>>` mapping `AlertEntity` → `AlertData`), `unreadCount`, `totalCount`, and `upcomingReminders`.
- `saveCloudAnnouncement()`, `markAlertAsRead()`, `markAlertAsUnread()`, `syncReadStatuses()`, `markLatestAsRead()`, `deleteAlert()`, `clearAllAlerts()`.

---

## 4. Tab Fragments & Compose UI Screens

### `AlertsFragment.kt` → `ui/AlertsScreen.kt`
- `fetchUserDepartment()`: Reads `/users/{uid}/department` (defaults to `"ALL"`).
- `listenForCloudAlerts()`: Listens to `/users/{uid}/read_alerts` (`ValueEventListener`) and `/announcements` (`ChildEventListener`), syncing into Room via `MainViewModel`.
- `showAlertDetails(alert)`: Marks unread alerts as read in Room + Firebase, then launches `AnnouncementDetailActivity`.
- `showAlertOptions(alert)`: Long-press menu (`View Details`, `Mark as Read/Unread`, `Delete`).
- `showStatistics()`: Shows total and unread alert counts.
- `AlertsScreen`: Renders student avatar greeting, Campus Pulse hero card (`img_alerts_hero`), search bar, category filter pills, `AlertItemCard` list (with `HIGH` priority & `NEW`/`READ` badges), and 3D empty state (`img_empty_alerts`).

### `NewsFragment.kt` → `ui/NewsScreen.kt`
- `fetchNews()`: Listens to `/news` (`ValueEventListener`), safely parses `RealtimeAlert` children, sorts newest-first.
- `handleLike(notice)` / `handleDislike(notice)`: Mutually exclusive toggles under `/news/{id}/likes/{uid}` and `/news/{id}/dislikes/{uid}`.
- `showCommentsDialog(notice)` / `saveComment()`: Pushes `Comment` objects under `/news/{id}/comments/{commentId}`.
- `handleShare(notice)`: Opens Android share sheet (`Intent.ACTION_SEND`).
- `showDeleteConfirmation(notice)`: Confirms and deletes `/news/{id}`.

### `NotificationFragment.kt` → `ui/NotificationsScreen.kt`
- `fetchGlobalNotifications()` & `fetchUserNotifications(uid)`: Listens to both `/global_notifications` and `/users/{uid}/notifications`.
- `rebuildNotificationsList()`: Merges both maps by `id` (user-specific overrides global) and sorts descending by `timestamp`.
- `markAsRead(notification)`: Updates `/users/{uid}/notifications/{id}/isRead = true`.

### `SettingsFragment.kt` → `ui/SettingsScreen.kt`
- `showEditNameDialog()`, `showChangePasswordDialog()`, `showLogoutConfirmation()`, `setupObservers()`.

---

## 5. Notifications, Workers & Theme

- `MyFirebaseMessagingService.kt`: `onMessageReceived()` (handles FCM push payloads), `onNewToken()` (updates `/users/{uid}/fcmToken`).
- `NotificationHelper.kt`: `createNotificationChannels()` (`CHANNEL_URGENT` vs `CHANNEL_GENERAL`), `sendNotification()`, `broadcastNotice()`, `showLocalNotification()` (builds `PendingIntent` deep-link).
- `ReminderWorker.kt`: `CoroutineWorker.doWork()` verifies reminder exists and `!isCompleted` in Room before showing local notification.
- `ui/theme/Theme.kt`: Defines `LexendFontFamily`, `CollageAlertTypography`, `LightColorScheme`, and `CollageAlertTheme`.
- `ui/components/FloatingPillBottomNav.kt`: Animated pill bottom navigation bar with `navigationBarsPadding()` and Activity badge dot.

---

## 6. Web Admin (`web/src/`)
- `hooks/useAnnouncements.ts`: `useAnnouncements()` listens to `/announcements` via `onValue`; `createAnnouncement()` pushes to `/announcements/{id}` and triggers a `/global_notifications` broadcast record with `relatedId`; `deleteAnnouncement()` removes `/announcements/{id}`.
- `hooks/useNews.ts`, `hooks/useUsers.ts`: Real-time Firebase RTDB listeners & mutations for campus news and user management.
- `components/AdminGuard.tsx`: Checks `useAuth()` (`user`, `isAdmin`, `loading`); redirects unauthenticated users to `/login` and blocks non-admin accounts with an Access Denied screen.
