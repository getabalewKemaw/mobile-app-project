# Member 1: Security, Authentication & Privacy Technical Implementation Plan

**Module**: Member 1 — Security, Authentication & Privacy Lead  
**Branch**: `feature/member-1-security-auth-privacy`  
**Project**: College Alert App (Debre Berhan University)  

---

## 1. Overview & Problem Analysis

In the current codebase, administrative privileges and access controls are partially enforced on the client side using a hard-coded email address (`kidstekinfe21@gmail.com`). Because Android client binaries can be decompiled or bypassed, client-side role checks do not provide a secure boundary. Furthermore, plain-text credentials are in `README.md`, and no Firebase Realtime Database security rules (`database.rules.json`) or security test suites exist.

This plan details the technical analysis, affected files, step-by-step remediation plan, and expected deliverables for **Member 1**.

---

## 2. Issues & Affected Files Inventory

| Issue ID | Description | Affected Files | Severity |
|---|---|---|---|
| **ISSUE-1.1** | Hardcoded admin email check (`ADMIN_EMAIL = "kidstekinfe21@gmail.com"`) and client-side role promotion. | `app/src/main/java/com/example/collagealert/AuthViewModel.kt`<br>`app/src/main/java/com/example/collagealert/SignUpActivity.kt` | **HIGH** |
| **ISSUE-1.2** | Missing server-side Firebase Realtime Database Security Rules (`database.rules.json`). Anyone with the API key can write to `/notices` or alter user roles. | `database.rules.json` *(Missing — Needs Creation)*<br>`google-services.json` | **CRITICAL** |
| **ISSUE-1.3** | Plain-text email/password credentials exposed in project documentation. | `README.md` | **MEDIUM** |
| **ISSUE-1.4** | Missing Access Denied UI error state when an unauthorized user attempts admin actions. | `app/src/main/java/com/example/collagealert/AdminActivity.kt`<br>`app/src/main/java/com/example/collagealert/LoginActivity.kt` | **MEDIUM** |
| **ISSUE-1.5** | Lack of automated security rules tests to verify access control. | `app/src/test/java/com/example/collagealert/` *(Missing Security Tests)* | **MEDIUM** |

---

## 3. Step-by-Step Implementation Plan

### 🔐 Task 1.1: Trusted Role Assignment
1. **Remove Hardcoded Email**:
   - Delete `private val ADMIN_EMAIL = "kidstekinfe21@gmail.com"` from `AuthViewModel.kt`.
   - Remove automatic client-side role override (`if (email == ADMIN_EMAIL)`).
2. **Database-Driven Role Retrieval**:
   - Retrieve the user's role exclusively from `/users/{uid}/role` in Firebase Realtime Database upon authentication.
   - New sign-ups will default to `role = "student"`. Administrator roles can only be granted directly in the Firebase Console or via an authorized owner backend script.
3. **Access Denied Dialog**:
   - In `AdminActivity.kt`, if a non-admin user navigates to the activity, show a clear **"Access Denied: Administrator Privileges Required"** alert dialog before redirecting them safely back to `MainActivity`.

---

### 🛡️ Task 1.2: Server-Side Firebase Database Security Rules (`database.rules.json`)
Create `database.rules.json` at the root of the project with the following security constraints:

```json
{
  "rules": {
    "users": {
      "$uid": {
        ".read": "auth != null",
        ".write": "auth != null && (auth.uid === $uid || root.child('users').child(auth.uid).child('role').val() === 'admin')",
        "role": {
          ".write": "auth != null && root.child('users').child(auth.uid).child('role').val() === 'admin'"
        }
      }
    },
    "announcements": {
      ".read": "auth != null",
      ".write": "auth != null && root.child('users').child(auth.uid).child('role').val() === 'admin'"
    },
    "notices": {
      ".read": "auth != null",
      ".write": "auth != null && root.child('users').child(auth.uid).child('role').val() === 'admin'"
    },
    "global_notifications": {
      ".read": "auth != null",
      ".write": "auth != null && root.child('users').child(auth.uid).child('role').val() === 'admin'"
    }
  }
}
```

---

### 🔑 Task 1.3: Privacy & Credential Sanitization
1. **Sanitize `README.md`**:
   - Remove real email addresses (`kidstekinfe21@gmail.com`, `kidkinfe7@gmail.com`) and plain-text passwords (`12345678`, `11223344`).
   - Replace with generic demo account instructions (e.g. `student@college.edu` / `admin@college.edu`) and reference a local configuration template.
2. **Local Environment Template**:
   - Create `.env.example` and update `.gitignore` to ensure secret keys and sensitive configurations are not checked into Git.
3. **Profile Privacy Controls**:
   - Restrict `updateUserName` and `changePassword` in `AuthViewModel.kt` so users cannot modify other users' data or self-elevate permissions.

---

### 🧪 Task 1.4: Security Access Rule Testing
1. **Create Security Test Suite**:
   - Add `SecurityRulesTest.kt` in `app/src/test/java/com/example/collagealert/`.
2. **Test Scenarios**:
   - Verify that authenticated `student` accounts CAN read `/announcements`.
   - Verify that `student` accounts CANNOT write or delete items under `/announcements` or `/notices`.
   - Verify that `student` accounts CANNOT write to `/users/{uid}/role`.
   - Verify that `admin` accounts CAN write and delete announcements under `/announcements`.

---

## 4. Expected Deliverables & Outcomes

| Deliverable | Expected Result |
|---|---|
| **Clean Branch** | `feature/member-1-security-auth-privacy` with modular commits. |
| **`database.rules.json`** | Server-enforced protection preventing unauthorized administrative operations. |
| **Refactored `AuthViewModel.kt`** | Zero hardcoded emails or client-side admin promotions. |
| **Updated `AdminActivity.kt`** | Graceful access-denied handling for unauthorized access attempts. |
| **Sanitized `README.md`** | Zero plain-text credentials exposed in public files. |
| **`SecurityRulesTest.kt`** | Automated unit/integration tests confirming security rules work as expected. |
