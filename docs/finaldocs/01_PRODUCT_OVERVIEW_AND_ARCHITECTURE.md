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
  - 4-step onboarding (`OnboardingActivity` / `OnboardingScreen`) persisted in `SharedPreferences("Settings")` across logouts, plus Login, Sign Up (with Department dropdown: 4 departments + `Other` → `"ALL"`), and Forgot Password flows.
  - Mandatory **email verification** (`isEmailVerified`) and **active-account check** (`isActive`) before accessing the main app.
  - Role lookup from Firebase RTDB (`/users/{uid}/role`).
- **Smart Alerts Hub (`Alerts` Tab):**
  - Personalized student greeting, unread counter, and **Campus Pulse** spotlight card.
  - Live search, category filter pills (`All`, `Exam`, `Seminar`, `Holiday`, `Notice`, `Urgent`), and SQL-level **Priority Sort** toggle (`Urgent First` vs `Newest`).
  - Optional **2-minute pre-event reminder** (`WorkManager` `ReminderWorker`) for announcements with an `eventTime`.
  - Priority badges (`HIGH`, `MEDIUM`, `LOW`, `NORMAL`), `NEW`/`READ` status synced across devices via `/users/{uid}/read_alerts`.
  - Long-press context menu (View Details, Mark Read/Unread, Soft Delete), Statistics dialog, and Clear History.
  - **In-app Document / PDF Preview** (`WebView` + Google Docs viewer fallback) and native Android Share sheet in `NoticeDetailScreen`.
- **Interactive Campus Feed (`Campus` Tab):**
  - Real-time feed from `/news` with Likes, Dislikes (mutually exclusive), **YouTube-style Comments Bottom Sheet** (comment likes, nested replies, author-only delete with confirmation modal), Share, and author-only post Delete.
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
| Package / File | Responsibility |
|---|---|
| `CollageAlertApplication.kt` | App entry point: initializes `FirebaseApp` and forces light mode (`MODE_NIGHT_NO`). |
| `data/model/` | `AlertData.kt`, `RealtimeAlert.kt`, `Comment.kt` (`Comment`, `CommentReply`), `AppNotification.kt`, `User.kt` (`department`, `isActive`). |
| `data/local/` | Room SQLite layer: `AppDatabase.kt` (v5), `AlertDao.kt` (including `getAllAlertsByPriority`), `AlertEntity.kt`, `ReminderDao.kt`, `ReminderEntity.kt`. |
| `data/repository/` | `AlertRepository.kt` (department filtering, soft-delete protection, Room ↔ Firebase merge) and `ReminderRepository.kt`. |
| `viewmodel/` | `AuthViewModel.kt`, `MainViewModel.kt` (`MediatorLiveData` + priority sort toggle), `MainViewModelFactory.kt`. |
| `notifications/` | `MyFirebaseMessagingService.kt` and `NotificationHelper.kt` (channels + deep-link `PendingIntent`). |
| `worker/` | `ReminderWorker.kt` (`WorkManager` `CoroutineWorker` for 2-min pre-event & local reminders). |
| `utils/` | DRY helpers: `DepartmentUtils.kt`, `DateTimeUtils.kt`, `FirebaseUserUtils.kt`. |
| `ui/activities/` | `OnboardingActivity.kt`, `LoginActivity.kt`, `SignUpActivity.kt`, `ForgotPasswordActivity.kt`, `MainActivity.kt`, `AnnouncementDetailActivity.kt`. |
| `ui/fragments/` | `AlertsFragment.kt`, `NewsFragment.kt`, `NotificationFragment.kt`, `SettingsFragment.kt`. |
| `ui/screens/` | Compose screens: `AlertsScreen.kt`, `NewsScreen.kt`, `NotificationsScreen.kt`, `SettingsScreen.kt`, `NoticeDetailScreen.kt`, `OnboardingScreen.kt`, `MainTabScreen.kt`. |
| `ui/auth/` | `LoginScreen.kt`, `SignUpScreen.kt` (with Department dropdown), `ForgotPasswordScreen.kt`, `AuthInputFields.kt`. |
| `ui/components/` | Shared Compose UI: `FloatingPillBottomNav.kt`, `CommonComponents.kt` (`PrimaryPillButton`, `EmptyStateCard`, `ScreenHeaderRow`, `ConfirmActionDialog`). |
| `ui/utils/` & `ui/theme/` | `AlertUiUtils.kt` (`getAlertCategoryStyle`) and `Theme.kt` (`LexendFontFamily`, colors, typography). |

### Resources (`app/src/main/res/`) & Config
- `app/google-services.json`: Firebase project config including `firebase_url` (`https://collegeallertapp-default-rtdb.firebaseio.com`).
- `res/font/`: `lexend_regular.ttf` through `lexend_extrabold.ttf` + `lexend.xml`.
- `res/drawable/`: Vector icons (`ic_*`) and 3D illustrations (`img_01_*`..`img_04_*`, `img_alerts_hero`, `img_student_avatar`, `img_empty_*`).
- `res/values/`: `colors.xml`, `themes.xml`, `strings.xml`.

### Web Admin (`web/src/`)
- `app/login/page.tsx`, `app/dashboard/page.tsx`: Admin login and overview.
- `app/dashboard/announcements/page.tsx`: Create/delete targeted campus announcements.
- `app/dashboard/news/page.tsx`: Publish/moderate campus news posts.
- `app/dashboard/users/page.tsx`: View, activate/deactivate, and delete student accounts (`ConfirmModal.tsx`).
- `hooks/useAnnouncements.ts`, `hooks/useNews.ts`, `hooks/useUsers.ts`: React hooks reading/writing the shared Firebase RTDB nodes.
- `components/AdminGuard.tsx` & `components/ConfirmModal.tsx`: Route protection and reusable confirmation dialog.
