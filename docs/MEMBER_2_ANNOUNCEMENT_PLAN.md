# Announcement Management & Data Architecture Technical Implementation Plan

**Module**: Announcement Management & Data Architecture  
**Branch**: `feature/announcement-architecture`  
**Project**: College Alert App (Debre Berhan University)  

---

## 1. Overview & Problem Analysis

Currently, published notices are stored under `/notices` while student alerts and Room caching use separate, non-unified models. Furthermore, announcements do not support audience targeting (such as department filtering), read status is stored globally instead of per-user, and the student feed lacks category chips, priority filters, and search functionality.

This plan details the technical analysis, affected files, step-by-step remediation plan, and expected deliverables.

---

## 2. Issues & Affected Files Inventory

| Issue ID | Description | Affected Files | Severity |
|---|---|---|---|
| **ISSUE-2.1** | Disjointed data structures (`notices` vs `alerts`) without a single source of truth. | `RealtimeAlert.kt`<br>`AlertData.kt`<br>`AlertEntity.kt` | **HIGH** |
| **ISSUE-2.2** | Absence of department and audience targeting for campus announcements. | `AdminAlertsFragment.kt`<br>`fragment_admin_alerts.xml` | **HIGH** |
| **ISSUE-2.3** | Read status stored globally or transiently, affecting all students instead of per-user. | `AlertsFragment.kt`<br>`AlertRepository.kt` | **MEDIUM** |
| **ISSUE-2.4** | Lack of search bar, category chips, and detail view in student feed. | `fragment_alerts.xml`<br>`AlertsFragment.kt`<br>`item_alert.xml` | **MEDIUM** |
| **ISSUE-2.5** | Missing repository unit tests for offline sync and department filter logic. | `app/src/test/java/com/example/collagealert/` | **MEDIUM** |

---

## 3. Step-by-Step Implementation Plan

### 📢 Task 2.1: Unified Announcement Data Schema
1. **Unify Data Model**:
   - Standardize `RealtimeAlert.kt` / `AlertData.kt` into a unified `Announcement` schema:
     `id`, `title`, `message`, `category`, `priority`, `author`, `targetDepartment`, `timestamp`, `attachmentUrl`.
2. **Single Firebase Source of Truth**:
   - Update both Admin creation and Student feed retrieval to read/write under `/announcements`.

---

### 🎯 Task 2.2: Department & Audience Targeting
1. **Admin Audience Selection**:
   - Add a `Spinner` / `MaterialAutoCompleteTextView` in `AdminAlertsFragment` to select target audience:
     - `ALL` (Entire Student Body)
     - `Software Engineering`
     - `Computer Science`
     - `Information Technology`
2. **Student Feed Department Filter**:
   - Retrieve the student's department from `/users/{uid}/department` and filter incoming announcements so students only see announcements targeting `ALL` or their specific department.

---

### 💾 Task 2.3: Room Offline Caching & Per-User Read Tracking
1. **Room Offline Caching**:
   - Update `AlertEntity.kt`, `AlertDao.kt`, and `AlertRepository.kt` to cache all fetched `/announcements` into Room for offline viewing.
2. **Per-User Read Tracking**:
   - Save read/unread status under `/users/{uid}/read_alerts/{announcementId}` in Firebase Realtime Database.
   - Sync local Room `isRead` status with the user's private read nodes.

---

### 🔍 Task 2.4: Search, Filtering & Detail View UI
1. **Category & Priority Chips**:
   - Add interactive `ChipGroup` in `fragment_alerts.xml` for filtering by category (`EXAM`, `SEMINAR`, `HOLIDAY`, `NOTICE`, `URGENT`) and priority (`HIGH`, `MEDIUM`, `LOW`).
2. **Keyword Search Bar**:
   - Add a `SearchView` / `EditText` on `AlertsFragment` to dynamically filter title and message text.
3. **Announcement Detail Screen**:
   - Create `AnnouncementDetailActivity` to show full announcement text, author name, timestamp, and attachment links (e.g., timetable PDFs).

---

### 🧪 Task 2.5: Data & Repository Unit Testing
1. **Repository & Parser Unit Tests**:
   - Create `AnnouncementRepositoryTest.kt` in `app/src/test/java/com/example/collagealert/`.
   - Write tests for:
     - Department filtering logic (`ALL` vs specific department).
     - Category and priority enum parsing.
     - Offline Room cache fallback.

---

## 4. Expected Deliverables & Outcomes

| Deliverable | Expected Result |
|---|---|
| **Unified Schema** | Single `/announcements` data structure used across Admin and Student feeds. |
| **Audience Targeting** | Admin can target specific departments, and students only receive relevant feeds. |
| **Per-User Read Tracking** | Marking an announcement read only updates the individual student's state. |
| **Search & Filters** | Instant category chip filtering and text search bar on `AlertsFragment`. |
| **Detail Activity** | `AnnouncementDetailActivity` for displaying full notice text and attachments. |
| **Repository Tests** | `AnnouncementRepositoryTest.kt` passing unit tests for filtering and offline sync. |
