# Notifications, Lifecycle Management & Testing Technical Implementation Plan

**Module**: Notifications, Lifecycle Management & Testing  
**Branch**: `feature/notifications-lifecycle-testing`  
**Project**: College Alert App (Debre Berhan University)  

---

## 1. Overview & Problem Analysis

Currently, FCM push notifications and token management are fragmented across Firestore and Realtime Database, notification permissions on Android 13+ lack an educational rationale dialog, and notifications launch `MainActivity` instead of deep-linking directly into `AnnouncementDetailActivity`. Furthermore, Firebase event listeners in several activities and fragments are not properly detached in `onStop()` / `onDestroyView()`, causing potential memory leaks and duplicate notification handlers, and `MainViewModel` uses `observeForever`. Finally, comprehensive UI and end-to-end integration tests covering student login, admin publishing, and notification deep linking are missing.

This plan details the technical analysis, affected files, step-by-step remediation plan, and expected deliverables.

---

## 2. Issues & Affected Files Inventory

| Issue ID | Description | Affected Files | Severity |
|---|---|---|---|
| **ISSUE-3.1** | FCM token stored inconsistently in Firestore (`MyFirebaseMessagingService.kt`) vs Realtime Database (`/users/{uid}/fcmToken`). | `MyFirebaseMessagingService.kt`<br>`MainActivity.kt` | **HIGH** |
| **ISSUE-3.2** | Missing Android 13+ (`POST_NOTIFICATIONS`) educational rationale dialog before requesting permission. | `MainActivity.kt`<br>`AdminActivity.kt` | **MEDIUM** |
| **ISSUE-3.3** | Notifications open home screen (`MainActivity`) instead of deep-linking directly to `AnnouncementDetailActivity` with payload extra. | `NotificationHelper.kt`<br>`MyFirebaseMessagingService.kt`<br>`MainActivity.kt` | **HIGH** |
| **ISSUE-3.4** | Firebase `ChildEventListener` and `ValueEventListener` instances remain attached across activities/fragments, risking memory leaks. | `MainActivity.kt`<br>`AdminActivity.kt`<br>`NewsFragment.kt`<br>`NotificationFragment.kt` | **HIGH** |
| **ISSUE-3.5** | `MainViewModel` uses `observeForever` in `init` block instead of lifecycle-aware transformations. | `MainViewModel.kt` | **MEDIUM** |
| **ISSUE-3.6** | Absence of Espresso / Robolectric UI tests verifying student login, admin publishing, and deep-link navigation. | `app/src/androidTest/java/com/example/collagealert/`<br>`app/src/test/java/com/example/collagealert/` | **MEDIUM** |

---

## 3. Step-by-Step Implementation Plan

### 🔔 Task 3.1: Unified Notification & Token Flow
1. **Consolidate FCM Token Path**:
   - Update `MyFirebaseMessagingService.kt` to write the updated token to Firebase Realtime Database at `/users/{uid}/fcmToken` instead of Firestore.
2. **Educational Permission Rationale Dialog (Android 13+)**:
   - In `MainActivity.kt` and `AdminActivity.kt`, show an educational `AlertDialog` explaining *why* notification permissions are necessary before invoking `ActivityResultContracts.RequestPermission()`.
3. **Distinct Notification Channels**:
   - Define standardized channels in `NotificationHelper.kt` and `MyFirebaseMessagingService.kt`:
     - `CHANNEL_URGENT = "urgent_announcements_channel"` ("Urgent Announcements")
     - `CHANNEL_GENERAL = "general_campus_news_channel"` ("General Campus News")

---

### 🔗 Task 3.2: Actionable Deep-Link Notifications
1. **Notification Intent Payload Extras**:
   - Update `NotificationHelper.showLocalNotification` and `MyFirebaseMessagingService` to attach `announcementId` / `relatedId` into the `PendingIntent` extras (`EXTRA_ID`).
2. **Deep-Link Intent Handling**:
   - When tapping a notification containing an `announcementId`, launch `AnnouncementDetailActivity` directly (or route from `MainActivity`).

---

### 🧹 Task 3.3: Lifecycle Management & Memory Cleanup
1. **Detach Firebase Event Listeners**:
   - Store references to `ChildEventListener` in `MainActivity.kt` and `AdminActivity.kt` and detach them in `onStop()`.
   - Store references to `ValueEventListener` in `NewsFragment.kt` and `NotificationFragment.kt` and detach them in `onDestroyView()`.
2. **Eliminate `observeForever`**:
   - Replace `allAlerts.observeForever` in `MainViewModel.kt` with `MediatorLiveData` or `switchMap` so observation is strictly lifecycle-aware.

---

### 💬 Task 3.4: News Feed Moderation & Interactivity Cleanup
1. **News & Comment Dialog Lifecycle**:
   - Clean up comment dialog `ValueEventListener` instances when the comment dialog is dismissed.
   - Refactor reaction (likes/dislikes) listeners to prevent duplicate triggers.

---

### 🧪 Task 3.5: UI & End-to-End Workflow Tests
1. **Integration & Deep-Link Unit/UI Tests**:
   - Create `NotificationAndDeepLinkTest.kt` in `app/src/test/java/com/example/collagealert/`.
   - Write tests for:
     - FCM token path consistency (`/users/{uid}/fcmToken`).
     - Deep link payload Intent extra extraction.
     - Notification channel initialization and importance levels.

---

## 4. Expected Deliverables & Outcomes

| Deliverable | Expected Result |
|---|---|
| **Unified Token Storage** | Single source of truth for FCM tokens at `/users/{uid}/fcmToken`. |
| **Deep-Link Notifications** | Tapping alerts opens `AnnouncementDetailActivity` directly. |
| **Educational Permission Dialog** | Clear rationale shown to users before requesting `POST_NOTIFICATIONS`. |
| **Leak-Free Listeners** | All Firebase listeners detached in `onStop()` / `onDestroyView()`. |
| **Lifecycle-Aware ViewModel** | Zero `observeForever` usage in `MainViewModel.kt`. |
| **Deep Link & Notification Tests** | `NotificationAndDeepLinkTest.kt` passing unit/integration tests. |
