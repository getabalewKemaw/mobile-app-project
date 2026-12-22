# 🎓 College Alert System — Team Contributors & Task Classification

This document provides a comprehensive classification of team contributions, git commit histories, pull requests, and architectural responsibilities for the **College Alert** project (Debre Berhan University).

---

## 👥 Summary of Team Members & Roles

| Team Member | Git Author Name & Email | Primary Architecture & Module Lead | PRs Merged to `develop` |
|---|---|---|---|
| **Getabalew Kemaw** | `Getabalew Kemaw` <br>`<getabalewkemaw@gmail.com>` | **Full-Stack Architecture, Web Admin Portal & DB Lead** | [PR #5](https://github.com/getabalewKemaw/mobile-app-project/pull/5), [PR #8](https://github.com/getabalewKemaw/mobile-app-project/pull/8) |
| **Fasika Yonas** | `Fasika Yonas` <br>`<252866204+fasikayonas@users.noreply.github.com>` | **Announcement Feed, Compose Architecture & Design Lead** | [PR #6](https://github.com/getabalewKemaw/mobile-app-project/pull/6), [PR #9](https://github.com/getabalewKemaw/mobile-app-project/pull/9) |
| **Melat Ananu** | `Melat Ananu` <br>`<melatananu@gmail.com>` | **3D Onboarding, Compose Auth & Navigation Lead** | [PR #7](https://github.com/getabalewKemaw/mobile-app-project/pull/7), [PR #10](https://github.com/getabalewKemaw/mobile-app-project/pull/10) |

---

## 📌 Detailed Task Classification by Contributor

### 1. 🏆 Getabalew Kemaw — Full-Stack Architecture, Web Admin Portal & DB Lead

#### **Key Contributions & Deliverables**:
1. **Next.js 16 Web Admin Dashboard (`web/`)**:
   - Built the complete administrative web application using TypeScript, Next.js App Router, Tailwind CSS, and Lexend typography.
   - Implemented real-time Firebase query & mutation hooks (`useAnnouncements.ts`, `useNews.ts`, `useUsers.ts`).
   - Created admin role gatekeeper (`AdminGuard.tsx` / `role === "admin"`).
2. **Environment Security & Secret Sanitization**:
   - Created `web/.env.local` & `web/.env.example` to sanitize all plain-text API keys and database URLs.
   - Refactored `web/src/lib/firebase.ts` to read exclusively from `process.env.NEXT_PUBLIC_FIREBASE_...` environment variables.
3. **Room Database v4 Schema Migration**:
   - Updated Room SQLite database version to `version = 4` with `.fallbackToDestructiveMigration()` in `AppDatabase.kt`.
4. **Automated Unit & Integration Testing**:
   - Wrote `DepartmentAndNotificationVerificationTest.kt` verifying department notice targeting (`ALL`, `Software Engineering`, `Computer Science`, `IT`) and notification channels.
5. **Compose Settings Screen Migration**:
   - Built `@Composable fun SettingsScreen` in `SettingsScreen.kt` with profile ring, password change dialogs, and destructive logout handling.

#### **Branch & PRs**:
- `feature/web-admin-and-db-v2` ➔ **Merged in [PR #8](https://github.com/getabalewKemaw/mobile-app-project/pull/8)**
- `feature/full-stack-v2-architecture` ➔ **Merged in [PR #5](https://github.com/getabalewKemaw/mobile-app-project/pull/5)**

---

### 2. 🏆 Fasika Yonas — Announcement Feed, Compose Architecture & Design Lead

#### **Key Contributions & Deliverables**:
1. **100% Jetpack Compose Student Feed (`AlertsScreen.kt`)**:
   - Migrated `AlertsFragment` to pure Jetpack Compose using a declarative `@Composable LazyColumn` with real-time room caching.
2. **Vector Icon Refactoring**:
   - Replaced raw text emojis with crisp Material vector icons (`Icons.Default.Edit`, `DateRange`, `Notifications`, `Warning`).
3. **Deep Royal Blue Design System (`#1D4ED8`)**:
   - Overhauled `colors.xml` & `themes.xml` to a high-contrast Royal Blue brand palette with Ice Soft Blue containers (`#EFF6FF`).
4. **Search Bar & Category Chips**:
   - Built real-time search bar filtering and interactive category/priority chip rows (`FilterChip`).
5. **Unified Data Schema & Per-User Read Tracking**:
   - Unified `RealtimeAlert` & `AlertData` schemas, syncing user read states under `/users/{uid}/read_alerts/{id}`.

#### **Branch & PRs**:
- `feature/student-alerts-compose-v2` ➔ **Merged in [PR #9](https://github.com/getabalewKemaw/mobile-app-project/pull/9)**
- `feature/announcement-architecture` ➔ **Merged in [PR #6](https://github.com/getabalewKemaw/mobile-app-project/pull/6)**

---

### 3. 🏆 Melat Ananu — 3D Onboarding, Compose Auth & Navigation Lead

#### **Key Contributions & Deliverables**:
1. **100% Compose 3D Onboarding Walkthrough (`OnboardingScreen.kt` & `OnboardingActivity.kt`)**:
   - Built a 4-step 3D walkthrough rendering high-resolution graphics (`img_01_graduation_bell`, `img_02_student_with_phone`, `img_03_calendar_and_clock`, `img_04_chat_messages`) over `luanch_firststeps_andauth.png` background overlay.
2. **Modular Compose Auth Screen Suite (`LoginScreen.kt`, `SignUpScreen.kt`, `ForgotPasswordScreen.kt`)**:
   - Created floating input fields with blue outglow focus effects (`RoyalBlue`), required field `*` indicators, and inline red error text.
3. **Dedicated Reset Password Flow (`ForgotPasswordActivity.kt`)**:
   - Created a standalone Forgot Password screen and activity with success confirmation banners.
4. **Ultra-Modern Floating Pill Bottom Navigation Bar (`FloatingPillBottomNav.kt` & `MainTabScreen.kt`)**:
   - Built a floating white pill navigation container (`34.dp` corners) with stroke border, dark active pill (`#0F172A`), and notification badge.
5. **FCM Token Path Consolidation & Deep-Linking**:
   - Updated `MyFirebaseMessagingService.kt` to write tokens to `/users/{uid}/fcmToken` and launch `AnnouncementDetailActivity` directly from push notifications.

#### **Branch & PRs**:
- `feature/onboarding-auth-nav-v2` ➔ **Merged in [PR #10](https://github.com/getabalewKemaw/mobile-app-project/pull/10)**
- `feature/notifications-lifecycle-testing` ➔ **Merged in [PR #7](https://github.com/getabalewKemaw/mobile-app-project/pull/7)**

---

## 🛠️ Project Repository Structure

```
mobile-app-project/
├── TEAM_CONTRIBUTORS.md                 <-- Presentation Task Classification Guide
├── database.rules.json                  <-- Server-Side Firebase Database Security Rules
├── app/
│   ├── build.gradle.kts                 <-- Android Application Build Configuration (minSdk 26, targetSdk 34)
│   └── src/main/java/com/example/collagealert/
│       ├── ui/                          <-- 100% Jetpack Compose UI Layer
│       │   ├── auth/
│       │   │   ├── AuthInputFields.kt   (Floating Inputs & Red Error Helpers)
│       │   │   ├── LoginScreen.kt       (Compose Login Screen)
│       │   │   ├── SignUpScreen.kt      (Compose Sign Up Screen)
│       │   │   └── ForgotPasswordScreen.kt (Compose Reset Password Screen)
│       │   ├── components/
│       │   │   └── FloatingPillBottomNav.kt (Floating Pill Bottom Navigation)
│       │   ├── theme/
│       │   │   └── Theme.kt             (Material 3 Deep Royal Blue #1D4ED8 Theme)
│       │   ├── AlertsScreen.kt          (Compose Student Feed)
│       │   ├── MainTabScreen.kt         (Compose Main Navigation Layout)
│       │   ├── NewsScreen.kt            (Compose Campus Feed & Reactions/Comments)
│       │   ├── NoticeDetailScreen.kt    (Compose Announcement Details)
│       │   ├── NotificationsScreen.kt   (Compose Activity Notifications Screen)
│       │   ├── OnboardingScreen.kt      (Compose 4-step 3D Walkthrough)
│       │   └── SettingsScreen.kt        (Compose Settings Screen)
│       ├── AnnouncementDetailActivity.kt
│       ├── AppDatabase.kt               (Room SQLite Database Schema v4)
│       ├── AuthViewModel.kt             (Firebase Auth ViewModel)
│       ├── ForgotPasswordActivity.kt    (Dedicated Reset Password Activity)
│       ├── LoginActivity.kt             (Login Activity)
│       ├── MainActivity.kt              (Main Activity)
│       ├── MyFirebaseMessagingService.kt(FCM Push Notifications Service)
│       ├── OnboardingActivity.kt        (Onboarding Launcher Activity)
│       └── SignUpActivity.kt            (Sign Up Activity)
└── web/                                 <-- Next.js 16 Web Admin Dashboard
    ├── .env.example                     (Environment Variable Template)
    ├── .env.local                       (Production Firebase Configuration)
    ├── package.json
    └── src/
        ├── app/
        │   ├── dashboard/               (Announcements, News Moderation & Users)
        │   └── login/                   (Minimalist Admin Login)
        ├── components/                  (AdminGuard & Navigation Layout)
        └── hooks/                       (Real-time Firebase Query & Mutation Hooks)
```

---

## 🧪 System Verification

- **Android App Build**: Executed `:app:assembleDebug` — **BUILD SUCCESSFUL**.
- **Next.js Web Build**: Executed `npm run build` in `web/` — **✓ Compiled successfully in 0.7s**.
- **Unit Tests**: Executed `DepartmentAndNotificationVerificationTest` — **3/3 PASSED**.
- **Git Branch Status**: **`develop` branch is 100% up to date with origin**.
