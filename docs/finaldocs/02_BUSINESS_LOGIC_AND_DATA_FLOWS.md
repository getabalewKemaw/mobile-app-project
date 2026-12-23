# 02 — Business Logic & End-to-End Flows

This document explains the **exact business rules** and **data flows** across the app—the exact topics evaluators ask about during a defense.

---

## Flow 1: Authentication, Email Verification & Session Gate

### Business Rules
1. **First-run gate:** First-time users see the 4-step Onboarding (`OnboardingActivity`). Completion is stored in `SharedPreferences("Settings")` (`onboarding_completed`) and preserved across logouts so returning users go straight to `LoginActivity`.
2. **Mandatory Email Verification & Active Account Check:** A user **cannot** enter `MainActivity` if `!firebaseUser.isEmailVerified` or if `/users/{uid}/isActive == false` (checked in `AuthViewModel.verifyActiveAndFetchRole()`, plus a live `startAccountActiveListener()` in `MainActivity` that signs out deactivated users immediately).
3. **Department Selection & Student Role:** `SignUpScreen` provides a Department dropdown (`Software Engineering`, `Computer Science`, `Information Technology`, `Data Science`, `Other` mapped to `"ALL"`), and `AuthViewModel.signUp()` writes `User(..., role = "student", department = resolvedDept, isActive = true)` to `/users/{uid}`.
4. **Specific Error Mapping:** `FirebaseAuthException.errorCode` is mapped to user-friendly messages (e.g., `ERROR_TOO_MANY_REQUESTS`, `ERROR_USER_DISABLED`, `ERROR_INVALID_CREDENTIAL`).

```mermaid
flowchart LR
    A["App Launch (OnboardingActivity)"] --> B{"Session exists?"}
    B -- No --> C["Onboarding / LoginScreen"]
    B -- Yes --> D{"isEmailVerified?"}
    D -- No --> E["Block & Prompt Verification"]
    D -- Yes --> F["Fetch /users/{uid}/role"]
    F --> G["MainActivity (4 Tabs)"]
```

---

## Flow 2: Announcement Publishing, Department Filtering & Offline-First Sync

This is the **core business logic** of the app: how an announcement created on the Web Admin reaches a student's phone, respects their department, syncs read state across devices, and survives offline restarts.

### Business Rules
1. **Web Admin Dual-Write (`useAnnouncements.ts` → `createAnnouncement`):**
   - When an admin publishes an announcement on the Web Dashboard, `createAnnouncement()` writes to **both** `/announcements/{noticeId}` (for the `Alerts` feed) **and** `/global_notifications/{id}` with `relatedId: noticeId` (for real-time `Activity` & foreground notifications).
2. **Department Targeting (`DepartmentUtils.matchesDepartment`):**
   - Used by both `AlertRepository.saveAnnouncementFromCloud()` and `AlertsFragment.scheduleEventReminderIfNeeded()`.
   - A notice is saved/scheduled **only if**:
     `dept == "ALL"` **OR** `userDepartment == "ALL"` **OR** `dept.equals(userDepartment, ignoreCase = true)`.
3. **Priority-Aware SQL Sorting (`AlertDao.getAllAlertsByPriority`):**
   - `MainViewModel` uses a `MediatorLiveData` switching between `getAllAlertsByPriority()` (`URGENT` → `HIGH` → `MEDIUM` → `NORMAL` → `LOW`, then newest) and `getAllAlerts()` (`timestamp DESC`).
4. **2-Minute Pre-Event Reminders (`AlertsFragment` + `ReminderWorker`):**
   - When an announcement includes `eventTime` (published via Web Admin's optional date-time picker), `AlertsFragment.scheduleEventReminderIfNeeded()` enqueues a unique `WorkManager` `OneTimeWorkRequest` (`"alert_reminder_${notice.id}"`) delayed to `eventTime - 120_000L` (2 minutes before start).
2. **Soft-Delete Protection (`isDeleted`):**
   - If a student deletes an announcement locally (`AlertDao.softDelete(id)` sets `isDeleted = 1`), it is **hidden** from `getAllAlerts()` (`WHERE isDeleted = 0`).
   - When Firebase syncs again, `saveAnnouncementFromCloud()` checks `if (existing != null && existing.isDeleted) return`—so a deleted alert does **not** reappear!
3. **Read Status Merge Rule:**
   - Read state is stored privately per user in Firebase at `/users/{uid}/read_alerts/{alertId} = true/false` AND locally in Room (`alerts.isRead`).
   - On sync: `finalIsRead = isReadFromCloud || (existing?.isRead == true)` so local read progress is never lost.
   - When a student taps an alert (`AlertsFragment.showAlertDetails()`), `MainViewModel.markAlertAsRead()` updates **both** Room (`alertDao.updateReadStatus`) and Firebase (`/users/{uid}/read_alerts/{id}`).

```mermaid
sequenceDiagram
    participant Admin as Web Admin
    participant RTDB as Firebase RTDB
    participant Frag as AlertsFragment
    participant Repo as AlertRepository
    participant Room as Room DB (SQLite)
    participant UI as AlertsScreen

    Admin->>RTDB: Write /announcements/{id}
    RTDB-->>Frag: ChildEventListener (onChildAdded)
    RTDB-->>Frag: ValueEventListener (/users/{uid}/read_alerts)
    Frag->>Repo: saveAnnouncementFromCloud(notice, isRead, userDept)
    Repo->>Repo: Check department match & !isDeleted
    Repo->>Room: insert(AlertEntity)
    Room-->>UI: LiveData -> MediatorLiveData -> AlertsScreen
```

---

## Flow 3: Multi-Layer Notification & Deep-Link Flow

Why does the app have **three** notification mechanisms? Because Android apps exist in three states: **killed/background**, **foreground**, and **scheduled future time**.

1. **Layer 1 — Push Notifications (Background / Killed) via FCM:**
   - `MainActivity.updateFCMToken()` saves the device's FCM token to `/users/{uid}/fcmToken` and subscribes to topic `"all_students"`.
   - When a push arrives while the app is backgrounded/killed, `MyFirebaseMessagingService.onMessageReceived()` extracts `title`, `message`, `announcementId`, and `type` (`URGENT` vs `GENERAL`) and calls `NotificationHelper.showLocalNotification()`.
2. **Layer 2 — Foreground Real-Time Listener (`MainActivity.startNotificationListener`):**
   - Attaches `ChildEventListener` to `/users/{uid}/notifications` and `/global_notifications`.
   - **Duplicate-Prevention Business Rule:** Captures `startTime = System.currentTimeMillis() - 5000` when the activity starts, and **only** fires `showLocalNotification()` if `notif.timestamp >= startTime && !notif.isRead`. This prevents old notifications from spamming the user every time they open the app!
3. **Layer 3 — Scheduled Reminders (`WorkManager` + `ReminderWorker`):**
   - `ReminderWorker.doWork()` checks `AppDatabase.reminderDao().getReminderById(reminderId)`.
   - **Guard Rule:** Only displays the reminder notification if `reminder != null && !reminder.isCompleted`.
4. **Channel Routing & Deep-Linking (`NotificationHelper.showLocalNotification`):**
   - Routes `URGENT` to `CHANNEL_URGENT` (`IMPORTANCE_HIGH`, vibration enabled) and others to `CHANNEL_GENERAL` (`IMPORTANCE_DEFAULT`).
   - Builds a `PendingIntent` (`FLAG_UPDATE_CURRENT | FLAG_IMMUTABLE`): if `announcementId` is present, tapping the notification opens `AnnouncementDetailActivity` directly; otherwise it opens `MainActivity`.

---

## Flow 4: Campus Feed & Social Interaction Flow

### Business Rules (`NewsFragment.kt`)
1. **Real-Time Feed:** Listens to `/news` via `ValueEventListener`, safely parses each child into `RealtimeAlert`, and sorts newest-first (`sortedByDescending { it.timestamp }`).
2. **Mutual Exclusion (Like vs. Dislike):**
   - A student cannot simultaneously Like and Dislike the same post.
   - `handleLike()`: Toggles `/news/{id}/likes/{uid}`. If adding a like, it automatically **removes** `/news/{id}/dislikes/{uid}`.
   - `handleDislike()`: Toggles `/news/{id}/dislikes/{uid}`. If adding a dislike, it automatically **removes** `/news/{id}/likes/{uid}`.
3. **Author-Only Deletion:** `NewsScreen` only renders the Delete icon when `news.createdBy == currentUserId`, and `NewsFragment` confirms with an `AlertDialog` before removing `/news/{id}`.
4. **YouTube-Style Comments, Likes, Replies & Author-Only Delete:**
   - `NewsScreen` opens a Compose `ModalBottomSheet` (`CommentsBottomSheet`) supporting comment likes (`/news/{id}/comments/{commentId}/likes/{uid}`), nested replies (`/news/{id}/comments/{commentId}/replies/{replyId}`), and author-only delete (`comment.userId == currentUserId`) guarded by `ConfirmActionDialog`.
   - Sharing launches Android's `Intent.ACTION_SEND` chooser.

---

## Flow 5: Activity Feed & Profile Security

1. **Activity Merge Rule (`NotificationFragment.kt`):**
   - Listens to both `/global_notifications` and `/users/{uid}/notifications`.
   - Merges both maps (`globalNotifMap` + `userNotifMap`, with user-specific entries overriding global ones by `id`) and sorts descending by `timestamp`.
   - Tapping a notification marks `/users/{uid}/notifications/{id}/isRead = true` and opens `AnnouncementDetailActivity` if `relatedId` is set.
2. **Profile & Security (`SettingsFragment.kt` + `AuthViewModel.kt`):**
   - **Least-Privilege Name Update:** `updateUserName()` writes **only** to `/users/{uid}/name` (never overwriting the whole `User` object), preventing accidental tampering with `role` or `department`.
   - **Recent-Login Security Check:** `updatePassword()` enforces minimum 6 characters and handles `ERROR_REQUIRES_RECENT_LOGIN` by instructing the user to re-authenticate.
