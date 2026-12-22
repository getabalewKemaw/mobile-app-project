# Mobile App Refactoring: Student-Only Client & Admin Removal Technical Plan

**Module**: Mobile Application (`app/`)  
**Target Platform**: Android (Kotlin, Jetpack Compose / ViewBinding, Room, Firebase)  
**Project**: College Alert App (Debre Berhan University)  

---

## 1. Overview & Architecture Refactoring

With the **Next.js Web Admin Dashboard** (`web/`) now fully operational and serving as the single administrative portal for publishing announcements, targeting departments, managing users, and moderating campus news, the Android Mobile App is being refactored to be **100% Student & End-User Focused**.

### 📱 Student Mobile App Capabilities (Retained & Optimized):
- **Announcements Feed**: Browse real-time announcements from Firebase Realtime Database (`/announcements`) with Room offline caching.
- **Search & Filters**: Dynamic keyword search, category chips (`EXAM`, `SEMINAR`, `HOLIDAY`, `NOTICE`, `URGENT`), and priority filters (`HIGH`, `MEDIUM`, `LOW`).
- **Read/Unread Tracking**: Per-user read states saved under `/users/{uid}/read_alerts/{announcementId}`.
- **Detail View & Attachments**: [`AnnouncementDetailActivity`](file:///D:/collegeallerapp/mobile-app-project/app/src/main/java/com/example/collagealert/AnnouncementDetailActivity.kt) showing full notice details, author, timestamp, and PDF/web attachments.
- **Push & Local Notifications**: Deep-linked system notifications for urgent alerts and broadcast updates.
- **Campus News & Discussions**: View news, like/dislike articles, and post comments.
- **Personal Reminders**: Add, update, and receive WorkManager reminders.

---

## 2. Unused Legacy Admin Files Inventory (To Be Removed)

| Legacy File Path | Reason for Removal | Status |
|---|---|---|
| `app/src/main/java/com/example/collagealert/AdminActivity.kt` | Admin management replaced by Next.js Web Dashboard. | **Delete** |
| `app/src/main/java/com/example/collagealert/AdminAlertsFragment.kt` | Legacy mobile publishing fragment replaced by Web Admin Portal. | **Delete** |
| `app/src/main/java/com/example/collagealert/AdminAccessHelper.kt` | Legacy access denial helper no longer required in mobile app. | **Delete** |
| `app/src/main/res/layout/activity_admin.xml` | Unused legacy layout. | **Delete** |
| `app/src/main/res/layout/fragment_admin_alerts.xml` | Unused legacy layout. | **Delete** |
| `app/src/main/res/menu/admin_bottom_nav_menu.xml` | Unused legacy menu. | **Delete** |

---

## 3. Step-by-Step Refactoring Plan

### 🧹 Step 1: Delete Legacy Mobile Admin Source & Layout Files
- Remove `AdminActivity.kt`, `AdminAlertsFragment.kt`, and `AdminAccessHelper.kt` from `app/src/main/java/com/example/collagealert/`.
- Remove `activity_admin.xml`, `fragment_admin_alerts.xml`, and `admin_bottom_nav_menu.xml` from `app/src/main/res/`.

### 📱 Step 2: Update Manifest & Login Navigation
- Remove `<activity android:name=".AdminActivity" />` from [`AndroidManifest.xml`](file:///D:/collegeallerapp/mobile-app-project/app/src/main/AndroidManifest.xml).
- In [`LoginActivity.kt`](file:///D:/collegeallerapp/mobile-app-project/app/src/main/java/com/example/collagealert/LoginActivity.kt), simplify authentication flow so all users navigate directly to `MainActivity` upon login.

### 🧪 Step 3: Test Suite Verification
- Run `:app:testDebugUnitTest` to verify all 30 unit tests pass.
- Build `:app:assembleDebug` to confirm APK compiles with zero warnings or errors.

---

## 4. Expected Deliverables & Outcomes

| Deliverable | Expected Outcome |
|---|---|
| **Clean Mobile Codebase** | Zero dead code or legacy admin screens in the Android project. |
| **Streamlined Navigation** | Single direct login path to `MainActivity` for all users. |
| **Passing Test Suite** | 100% green unit test suite (30/30 tests passing). |
| **Successful Build** | `:app:assembleDebug` and `:app:testDebugUnitTest` succeed cleanly. |
