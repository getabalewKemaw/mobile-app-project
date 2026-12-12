# Web Admin Dashboard: Technical Architecture & Phased Implementation Plan

**Module**: Web Admin Management Portal (`web/`)  
**Target Platform**: Next.js 16 (App Router) + TypeScript + Tailwind CSS v4 + Firebase Web SDK v11  
**Project**: College Alert (Debre Berhan University)  

---

## 1. Executive Summary & Design System

The goal of this phase is to build a modern, high-performance, secure **Next.js Web Admin Dashboard** in the [`web/`](file:///D:/collegeallerapp/mobile-app-project/web) folder. This web application translates and enhances the mobile app admin management workflows (`AdminActivity`, `AdminAlertsFragment`), establishing seamless bidirectional synchronization with the Android mobile application via shared Firebase Auth and Firebase Realtime Database paths (`/announcements`, `/users`, `/news`, `/global_notifications`).

### 🎨 Design System Rules
- **Typography**: Google Font **Lexend** imported via `next/font/google`.
- **Visual Aesthetic**: Minimalist, high-contrast, clean system surfaces (`bg-slate-50` / `bg-slate-900`, subtle `border-slate-200` / `border-slate-800`).
- **Strict Prohibition**: **NO heavy gradients**, **NO loud deep background colors**, **NO cluttered decorative fluff**.
- **Status Indicators**: Crisp, subtle badges for Priority (`HIGH` 🔴, `MEDIUM` 🟡, `LOW` 🟢, `NORMAL` 🟣) and Category tags.

---

## 2. Firebase Web Configuration & Data Architecture

### Firebase Initialization Config ([`src/lib/firebase.ts`](file:///D:/collegeallerapp/mobile-app-project/web/src/lib/firebase.ts))
```typescript
import { initializeApp, getApps, getApp } from "firebase/app";
import { getAuth } from "firebase/auth";
import { getDatabase } from "firebase/database";

const firebaseConfig = {
  apiKey: "AIzaSyA_SePUcxI_8pVeFdke7mO7-AQF_bdjl9M",
  authDomain: "collegeallertapp.firebaseapp.com",
  databaseURL: "https://collegeallertapp-default-rtdb.firebaseio.com",
  projectId: "collegeallertapp",
  storageBucket: "collegeallertapp.firebasestorage.app",
  messagingSenderId: "782534985447",
  appId: "1:782534985447:web:475936bb6ed4a360d78442"
};

const app = getApps().length > 0 ? getApp() : initializeApp(firebaseConfig);
export const auth = getAuth(app);
export const database = getDatabase(app);
```

### Shared Realtime Database Paths
- `/announcements`: Admin notice creation & deletion (matches Android `RealtimeAlert.kt`).
- `/users`: User profiles, department info, and administrative role validation (`/users/{uid}/role === "admin"`).
- `/news`: Campus news posts, community moderation, likes, dislikes, and comments.
- `/global_notifications`: System-wide notification broadcasts triggered on new announcements.

---

## 3. Phased Implementation Breakdown

### 📍 Phase 1: Core Setup, Dependencies & Lexend Typography
1. Install `firebase` and `lucide-react` icons in `web/`:
   `npm install firebase lucide-react`
2. Configure Google Font `Lexend` in `src/app/layout.tsx` using `next/font/google`.
3. Create `src/lib/firebase.ts` with the provided project `firebaseConfig`.
4. Create TypeScript interfaces matching the Android data schema in `src/types/index.ts`:
   `RealtimeAlert`, `User`, `AppNotification`, `Comment`.

---

### 🔒 Phase 2: Firebase Authentication & Admin Role Gatekeeper
1. Create `src/context/AuthContext.tsx`:
   - Listens to `onAuthStateChanged(auth, ...)`.
   - Fetches user role from `/users/{uid}/role` in Realtime Database.
   - Enforces role validation: only users with `role === "admin"` are granted access to the admin portal. Non-admin users are shown a clean "Access Denied" state and signed out.
2. Build Admin Login Page (`src/app/login/page.tsx`):
   - Clean email & password input fields with error handling and loading indicators.
3. Build Route Guard wrapper (`src/components/AdminGuard.tsx`):
   - Protects dashboard pages (`/dashboard`, `/dashboard/announcements`, `/dashboard/news`, `/dashboard/users`).

---

### 📢 Phase 3: Announcement Management Portal (`/dashboard/announcements`)
1. **Publisher Form**:
   - Title & Message inputs.
   - Category selector (`EXAM`, `SEMINAR`, `HOLIDAY`, `NOTICE`, `URGENT`, `GENERAL`).
   - Priority selector (`HIGH`, `MEDIUM`, `LOW`, `NORMAL`).
   - Department targeting selector (`ALL`, `Software Engineering`, `Computer Science`, `Data Science`, `Information Technology`, `Information Science`).
   - Attachment URL input (e.g. for exam timetable links or PDF documents).
2. **Real-Time Live Feed**:
   - `onValue` listener on `/announcements` displaying all published announcements ordered by timestamp.
   - Filter bar by category, priority, and keyword search.
3. **Deletion & Broadcast Sync**:
   - Delete notice button (`remove` in Firebase Realtime Database).
   - Triggers broadcast notification under `/global_notifications` upon creation.

---

### 📰 Phase 4: Community News Moderation (`/dashboard/news`)
1. Real-time news feed monitor displaying news posts, author, likes count, dislikes count, and comment threads.
2. Moderate/Delete news posts or offensive comments in real-time.
3. Option to pin official announcements to the news feed.

---

### 📊 Phase 5: Analytics Overview & User Management (`/dashboard`)
1. **Metrics Cards**:
   - Total Published Announcements.
   - Total Registered Students.
   - Active Departments breakdown.
   - Unread Notification stats.
2. **User Management Directory**:
   - Searchable table of registered students, department assignments, and roles.

---

## 4. Expected Deliverables

| Deliverable | Description |
|---|---|
| **`src/lib/firebase.ts`** | Initialized Firebase Web SDK v11 with database & auth exports. |
| **`src/app/layout.tsx`** | Clean `Lexend` typography layout and global theme wrapper. |
| **`src/context/AuthContext.tsx`** | Auth state and admin role gatekeeper. |
| **`src/app/login/page.tsx`** | Minimalist admin login screen. |
| **`src/app/dashboard/`** | Full admin control panel with Announcements, News Moderation, and User Analytics. |
