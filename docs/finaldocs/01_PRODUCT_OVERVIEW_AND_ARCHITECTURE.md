# 01 — Product Overview, Tech Stack & Project Structure

## 1. What College Alert Does
**College Alert** is a full-stack, real-time university communication platform built to eliminate missed academic deadlines, scattered group chats, and delayed emergency notices.

It consists of **two connected applications** sharing a single **Firebase** backend:
1. **Student Mobile App (Native Android — Kotlin + Jetpack Compose):**
   - Receives real-time campus announcements filtered by the student's department (`ALL` or specific department such as `Software Engineering`).
   - Caches announcements locally in **Room (SQLite)** so students can read notices even **offline**.
   - Provides a **Campus Feed** where students read campus news, like/dislike, comment, and share posts.
   - Delivers **real-time Activity notifications** and **push notifications (FCM)** that deep-link directly into the announcement detail screen.
2. **Web Admin Dashboard (Next.js + TypeScript + Firebase Web SDK):**
   - Role-gated admin portal (`AdminGuard`) where university administrators publish targeted announcements, post campus news, and manage student accounts.

---

## 2. Core Features
- **Secure Onboarding & Verified Authentication:**
  - 4-step onboarding (`OnboardingActivity` / `OnboardingScreen`), Login, Sign Up, and Forgot Password flows.
  - Mandatory **email verification** (`isEmailVerified`) before accessing the main app.
  - Role lookup from Firebase RTDB (`/users/{uid}/role`).
- **Smart Alerts Hub (`Alerts` Tab):**
  - Personalized student greeting, unread counter, and **Campus Pulse** spotlight card.
  - Live search across titles and messages + category filter pills (`All`, `Exam`, `Seminar`, `Holiday`, `Notice`, `Urgent`).
  - Priority badges (`HIGH`, `MEDIUM`, `LOW`, `NORMAL`), `NEW`/`READ` status synced across devices via `/users/{uid}/read_alerts`.
  - Long-press context menu (View Details, Mark Read/Unread, Soft Delete), Statistics dialog, and Clear History.
  - Attachment support (opens PDF/web links) and native Android Share sheet in `NoticeDetailScreen`.
- **Interactive Campus Feed (`Campus` Tab):**
  - Real-time feed from `/news` with Likes, Dislikes (mutually exclusive), Comments (`AlertDialog` + nested `/comments` map), Share, and author-only Delete.
- **Real-Time Activity & Push Notifications (`Activity` Tab + Background):**
  - Merges `/global_notifications` and `/users/{uid}/notifications` in `NotificationFragment`.
  - Background/killed push notifications via `MyFirebaseMessagingService` (FCM topic `all_students` + device `fcmToken`).
  - Foreground RTDB listener in `MainActivity` + scheduled local reminders via `WorkManager` (`ReminderWorker`).
- **Profile & Security (`Profile` Tab):**
  - Displays student name, email, and active status.
  - Edit Display Name (updates only `/users/{uid}/name`), Change Password (with re-authentication security check), and Sign Out.

---

## 3. Tools & Tech Stack (And Why We Used Each)

| Layer | Tool / Library | Why It Is Used |
|---|---|---|
| **Language** | Kotlin 2.0.21 (`JVM 17`) | Null-safe, concise, coroutine-first native Android language. |
| **UI Framework** | Jetpack Compose + Material 3 | Declarative UI, custom `Lexend` typography, smooth animations, `FloatingPillBottomNav`. |
| **Architecture** | MVVM + Repository Pattern | Separates UI (`Compose`), state/logic (`ViewModel`), and data sources (`Repository` + `Room`/`Firebase`). |
| **Local Database** | Room 2.6.1 + KSP | Compile-time verified SQLite persistence for offline-first alerts & reminders. |
| **Async / Reactivity** | Kotlin Coroutines + `LiveData` / `MediatorLiveData` | Non-blocking I/O (`Dispatchers.IO`) and lifecycle-aware reactive UI updates. |
| **Background Jobs** | WorkManager 2.9.0 (`CoroutineWorker`) | Guaranteed execution of scheduled reminders even if the app is closed. |
| **Cloud Backend** | Firebase Auth, Realtime Database (RTDB), FCM | Instant WebSocket-like sync (`/announcements`, `/news`, `/users`), verified auth, and push alerts. |
| **Web Admin** | Next.js + React + TypeScript + Tailwind CSS | Fast admin dashboard sharing the exact same Firebase RTDB schema. |

---

## 4. Folder Structure & What Each File Does

### Android App (`app/src/main/java/com/example/collagealert/`)
| File / Folder | Responsibility |
|---|---|
| `CollageAlertApplication.kt` | App entry point: initializes `FirebaseApp` and forces light mode (`MODE_NIGHT_NO`). |
| `OnboardingActivity.kt` | Launcher activity: checks `onboarding_completed` flag & existing session before routing to Onboarding, Login, or Main. |
| `LoginActivity.kt`, `SignUpActivity.kt`, `ForgotPasswordActivity.kt` | Host Compose auth screens (`ui/auth/`) and observe `AuthViewModel` state. |
| `AuthViewModel.kt` | All authentication business logic: login, email verification check, signup, role fetch, password reset, name/password update, logout. |
| `MainActivity.kt` | Main authenticated host: checks auth, updates FCM token, requests Android 13+ notification permission, listens for real-time notifications, handles deep-links, and hosts `MainTabScreen`. |
| `AlertsFragment.kt` | Hosts `AlertsScreen`; syncs `/announcements` and `/users/{uid}/read_alerts` into Room via `MainViewModel`. |
| `NewsFragment.kt` | Hosts `NewsScreen`; listens to `/news` and handles like, dislike, comment, share, and delete actions. |
| `NotificationFragment.kt` | Hosts `NotificationsScreen`; merges `/global_notifications` + `/users/{uid}/notifications` and marks clicked notifications as read. |
| `SettingsFragment.kt` | Hosts `SettingsScreen`; provides Edit Name, Change Password, and Logout confirmation dialogs. |
| `AnnouncementDetailActivity.kt` | Hosts `NoticeDetailScreen` when a user taps an alert, notification, or deep-link. |
| `MainViewModel.kt` & `MainViewModelFactory.kt` | Bridges `AlertRepository` + `ReminderRepository` to UI; transforms `AlertEntity` → `AlertData` via `MediatorLiveData` and syncs read status to Firebase. |
| `AlertRepository.kt` | Single source of truth for alerts: enforces department filtering, soft-delete protection (`isDeleted`), and Room ↔ Firebase merge rules. |
| `AppDatabase.kt`, `AlertDao.kt`, `AlertEntity.kt`, `AlertData.kt` | Room database definition, SQL queries, table entity, and UI domain model. |
| `ReminderDao.kt`, `ReminderEntity.kt`, `ReminderRepository.kt`, `ReminderWorker.kt` | Local scheduled reminder storage and background `WorkManager` worker. |
| `RealtimeAlert.kt`, `Comment.kt`, `AppNotification.kt`, `User.kt` | Firebase RTDB data transfer models (with default values for deserialization). |
| `MyFirebaseMessagingService.kt` & `NotificationHelper.kt` | Handles incoming FCM push messages, token refresh, notification channels, and deep-link `PendingIntent`s. |
| `ui/` & `ui/theme/` & `ui/components/` | All Jetpack Compose screens, `CollageAlertTheme` (`LexendFontFamily`, colors), and `FloatingPillBottomNav`. |

### Resources (`app/src/main/res/`) & Config
- `app/google-services.json`: Firebase project config including `firebase_url` (`https://collegeallertapp-default-rtdb.firebaseio.com`).
- `res/font/`: `lexend_regular.ttf` through `lexend_extrabold.ttf` + `lexend.xml`.
- `res/drawable/`: Vector icons (`ic_*`) and 3D illustrations (`img_01_*`..`img_04_*`, `img_alerts_hero`, `img_student_avatar`, `img_empty_*`).
- `res/values/`: `colors.xml`, `themes.xml`, `strings.xml`.

### Web Admin (`web/src/`)
- `app/login/page.tsx`, `app/dashboard/page.tsx`: Admin login and overview.
- `app/dashboard/announcements/page.tsx`: Create/delete targeted campus announcements.
- `app/dashboard/news/page.tsx`: Publish/moderate campus news posts.
- `app/dashboard/users/page.tsx`: View/manage registered users.
- `hooks/useAnnouncements.ts`, `hooks/useNews.ts`, `hooks/useUsers.ts`: React hooks reading/writing the shared Firebase RTDB nodes.
- `components/AdminGuard.tsx`: Protects dashboard routes so only authenticated admins can access them.
