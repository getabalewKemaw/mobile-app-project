# 05 — Complete Kotlin, Android, Compose & Firebase Keywords Guide

This is the complete reference of **every Kotlin, OOP, Coroutines, Room, Android, Jetpack Compose, and Firebase keyword/construct** used across `app/src/main/java/com/example/collagealert/`—what it means, why we used it, and the exact file where you can point to it during the defense.

---

## 1. Kotlin Variables, Constants & Visibility

| Keyword | Meaning | Why We Used It & Exact Example |
|---|---|---|
| **`val`** | Read-only (immutable) reference—cannot be reassigned after initialization. | Used by default everywhere (`val auth = FirebaseAuth.getInstance()`) to prevent accidental reassignment. |
| **`var`** | Mutable reference—can be reassigned later. | Used only for changing state (`var searchQuery by remember { mutableStateOf("") }` in `AlertsScreen.kt`, `var selectedTabId` in `MainActivity.kt`). |
| **`const val`** | Compile-time constant (inlined by the compiler, zero runtime overhead). | Used for notification channel IDs (`const val CHANNEL_URGENT` in `NotificationHelper.kt`) and Intent extra keys (`private const val EXTRA_ID` in `AnnouncementDetailActivity.kt`). |
| **`lateinit var`** | Promises Kotlin that a non-null `var` will be initialized before first access. | Used in Activities and Fragments (`private lateinit var viewModel: MainViewModel` in `AlertsFragment.kt`, `private lateinit var auth: FirebaseAuth` in `MainActivity.kt`) because Android components initialize in `onCreate()` / `onCreateView()`, not in a constructor. |
| **`private`** | Restricts visibility to the enclosing class or file only. | Used for backing `MutableLiveData` (`private val _user = MutableLiveData<FirebaseUser?>()` in `AuthViewModel.kt`) and helper functions so external classes cannot mutate internal state. |

---

## 2. Null Safety, Control Flow & Labels

| Keyword / Operator | Meaning | Why We Used It & Exact Example |
|---|---|---|
| **`?` (Nullable Type)** | Explicitly allows a variable or return type to hold `null` (e.g., `String?`, `AlertEntity?`). | `suspend fun getAlertById(id: String): AlertEntity?` in `AlertDao.kt`—a lookup might find no matching row. |
| **`?.` (Safe Call)** | Accesses a property or calls a method only if the receiver is not `null`; otherwise evaluates to `null`. | `auth.currentUser?.uid` in `AlertsFragment.kt`, `NotificationFragment.kt`, `MainActivity.kt`. |
| **`?:` (Elvis Operator)** | Provides a default/fallback or early exit when the left side is `null`. | `val uid = auth.currentUser?.uid ?: return` (`MainActivity.kt`); `val name = snapshot.getValue(String::class.java)` with fallback. |
| **`!!` (Not-Null Assertion)** | Asserts a nullable value is non-null at runtime (throws if null). | Used only after explicit initialization or null checks (`database.addValueEventListener(newsFeedListener!!)` in `NewsFragment.kt`). |
| **`when (...)`** | Kotlin's expressive replacement for `switch`—supports values, types (`is`), and conditions, and can return a value. | Tab routing in `MainActivity.kt` (`when (selectedTabId)`), category icon/color mapping in `AlertsScreen.kt` (`when (alert.type)`), and Firebase error code mapping in `AuthViewModel.kt`. |
| **`is` (Type Check + Smart Cast)** | Checks runtime type and automatically casts the variable inside the branch. | `if (e is FirebaseAuthException && e.errorCode == "ERROR_REQUIRES_RECENT_LOGIN")` in `AuthViewModel.kt`. |
| **`try { ... } catch (e: Exception)`** | Catches runtime errors so one bad record or network error doesn't crash the app. | Used in `AuthViewModel.kt` (`login`, `signUp`), `AlertEntity.kt` (`AlertType.valueOf`), `NewsFragment.kt`, and `NotificationFragment.kt` (per-snapshot parsing). |
| **`throw`** | Explicitly raises an exception to abort an invalid flow. | `val firebaseUser = result.user ?: throw Exception("User creation failed")` in `AuthViewModel.kt`. |
| **`return@label`** | Returns from an enclosing lambda/coroutine (`@launch`, `@withContext`, `@LaunchedEffect`) rather than the outer function. | `val uid = auth.currentUser?.uid ?: return@LaunchedEffect` (`AlertsFragment.kt`), `return@withContext` (`AlertRepository.kt`), `return@launch` (`MainViewModel.kt`). |
| **`this@ClassName`** | Qualified `this`—refers to the outer class inside an anonymous inner class or lambda. | `context = this@MainActivity` inside `ChildEventListener` in `MainActivity.kt`. |

---

## 3. Classes, Interfaces, Objects & Properties

| Keyword | Meaning | Why We Used It & Exact Example |
|---|---|---|
| **`class`** | Standard blueprint for objects with state and behavior. | `MainActivity`, `AlertsFragment`, `AuthViewModel`, `AlertRepository`. |
| **`abstract class`** | A class that cannot be instantiated directly and defines abstract members for code-generated subclasses. | `abstract class AppDatabase : RoomDatabase()` in `AppDatabase.kt`—Room/KSP generates the concrete `AppDatabase_Impl` class at compile time. |
| **`interface`** | Defines a contract of methods without storing state. | `@Dao interface AlertDao` (`AlertDao.kt`) and `ReminderDao.kt`—Room generates the SQL implementation. |
| **`data class`** | Model class that auto-generates `equals()`, `hashCode()`, `toString()`, and `copy()`. | `AlertData`, `AlertEntity`, `RealtimeAlert`, `AppNotification`, `User`, `Comment`, `NavItemData`. |
| **`enum class`** | Fixed, type-safe set of named constants. | `AlertType` (`EXAM`, `SEMINAR`, `HOLIDAY`, `NOTICE`, `URGENT`, `NEWS`, `GENERAL`) and `Priority` (`HIGH`, `MEDIUM`, `LOW`, `NORMAL`) in `AlertData.kt`. |
| **`object`** | Thread-safe **Singleton** (single global instance) OR an **anonymous class** implementing an interface (`object : ValueEventListener`). | Singleton: `object NotificationHelper`. Anonymous listener: `object : ChildEventListener { ... }` in `AlertsFragment.kt` and `MainActivity.kt`. |
| **`companion object`** | Static-like block inside a class for factory methods and constants. | `AppDatabase.getDatabase(context)`, `AnnouncementDetailActivity.start(context, alert)`, `AlertEntity.fromRealtimeAlert(...)`. |
| **`override` & `super`** | `override` replaces a parent method; `super` calls the parent implementation. | `override fun onCreate(...) { super.onCreate(...) }` in Activities, `override fun onMessageReceived(...)` in `MyFirebaseMessagingService.kt`, `override suspend fun doWork()` in `ReminderWorker.kt`. |
| **`get()` (Computed Property)** | Custom getter computed dynamically whenever accessed (not stored as a field). | `val displayCategory: String get() = ...` in `RealtimeAlert.kt`, `val formattedTime: String get() = ...` in `AlertData.kt`. |

---

## 4. Scope Functions & Collection Operators

| Keyword / Function | Meaning | Why We Used It & Exact Example |
|---|---|---|
| **`apply { ... }`** | Configures an object (`this`) and returns the object itself. | `Intent(...).apply { putExtra(...); flags = ... }` in `AnnouncementDetailActivity.kt` and `NotificationHelper.kt`. |
| **`let { ... }`** | Executes a block with `it` (commonly `?.let` for null-safe handling) and returns the block's result. | `child.getValue(RealtimeAlert::class.java)?.let { ... }` in `NewsFragment.kt` and `AlertsFragment.kt`. |
| **`run { ... }`** | Executes a block and returns its result (used with `?: run { ... }` for early exit). | `val currentUser = auth.currentUser ?: run { _error.value = ...; return }` in `AuthViewModel.kt`. |
| **`filter`, `map`, `forEach`, `sortedByDescending`** | Functional collection operations (immutable transforms). | `alertsList.filter { ... }` in `AlertsScreen.kt`; `entities.map { it.toAlertData() }` in `MainViewModel.kt`; `sortedByDescending { it.timestamp }` in `NewsFragment.kt` and `NotificationFragment.kt`. |

---

## 5. Coroutines, Concurrency & Asynchronous Execution

| Keyword / API | Meaning | Why We Used It & Exact Example |
|---|---|---|
| **`suspend`** | Marks a function that can pause/resume asynchronously without blocking the thread. | All write/lookup methods in `AlertDao.kt` and `AlertRepository.kt`, plus `ReminderWorker.doWork()`. |
| **`viewModelScope.launch`** | Starts a coroutine tied to the `ViewModel` lifecycle (automatically cancelled when the ViewModel is cleared, preventing leaks). | `AuthViewModel.login()`, `AuthViewModel.signUp()`, `MainViewModel.markAlertAsRead()`. |
| **`Dispatchers.IO`** | Thread pool designed for disk (Room SQLite) and network I/O. | `withContext(Dispatchers.IO)` in `AlertRepository.kt`; `viewModelScope.launch(Dispatchers.IO)` in `MainViewModel.kt`. |
| **`await()`** | Suspends a coroutine until a Firebase `Task` finishes, replacing nested `.addOnSuccessListener` callbacks. | `auth.signInWithEmailAndPassword(cleanedEmail, password).await()` in `AuthViewModel.kt`. |
| **`@Volatile`** | Makes writes to a field immediately visible to all threads. | `@Volatile private var INSTANCE: AppDatabase? = null` in `AppDatabase.kt`. |
| **`synchronized(this)`** | Ensures only one thread at a time executes the database initialization block. | `AppDatabase.getDatabase(context)` singleton builder. |
| **`CoroutineWorker`** | WorkManager base class that supports `suspend fun doWork()` for background tasks. | `ReminderWorker.kt` checks `AppDatabase.reminderDao().getReminderById(reminderId)` asynchronously. |

---

## 6. Jetpack Compose UI, State & Layout Keywords

| Keyword / API | Meaning | Why We Used It & Exact Example |
|---|---|---|
| **`@Composable`** | Marks a declarative UI function that Compose renders and recomposes when observed state changes. | Every screen (`AlertsScreen`, `NewsScreen`, `NotificationsScreen`, `SettingsScreen`, `NoticeDetailScreen`) and `FloatingPillBottomNav`. |
| **`LazyColumn` & `LazyRow`** | Virtualized scrolling containers that compose **only visible items** on screen (like `RecyclerView`, without adapters). | `LazyColumn` for announcements/news/activity lists; `LazyRow` for horizontal category filter chips in `AlertsScreen.kt`. |
| **`items(..., key = { it.id })`** | Binds a list to `LazyColumn`/`LazyRow` with a stable key for efficient diffing. | `items(filteredAlerts, key = { it.id })` in `AlertsScreen.kt`, `items(newsList, key = { it.id })` in `NewsScreen.kt`. |
| **`remember`** | Retains a value across UI recompositions. | `remember { mutableStateOf("") }` for `searchQuery`, `remember(news.timestamp)` for formatted dates. |
| **`mutableStateOf` / `mutableStateListOf`** | Observable state holders that trigger Compose UI updates automatically when modified. | `mutableStateOf` in `AlertsScreen.kt`; `mutableStateListOf` in `NewsFragment.kt` and `NotificationFragment.kt`. |
| **`by` (Property Delegate)** | Unwraps `State<T>` so you read/write the value directly instead of `.value`. | `val alertsList by viewModel.alerts.observeAsState(emptyList())` in `AlertsFragment.kt`. |
| **`LaunchedEffect(Unit)`** | Runs a coroutine side-effect once when entering composition and cancels it on exit. | Fetches `/users/{uid}/name` in `AlertsFragment.kt`, `SettingsFragment.kt`. |
| **`Scaffold` & `WindowInsets.safeDrawing`** | Material 3 screen layout slot (`topBar`, `bottomBar`, `content`) that respects system status/navigation bars. | Used in `MainTabScreen.kt` and `NoticeDetailScreen.kt` (`navigationBarsPadding()` in `FloatingPillBottomNav.kt`). |
| **`Surface`, `Box`, `Row`, `Column`** | Core Compose layout primitives (`Box` = stack/overlay, `Row` = horizontal, `Column` = vertical, `Surface` = elevation/shape/border). | Used across all redesigned tab screens with `RoundedCornerShape`, `BorderStroke`, and `Brush.horizontalGradient`. |
| **`AndroidView`** | Embeds a classic Android `View` / `FrameLayout` (for hosting `Fragment`s) inside Compose. | `FragmentContainerView` in `MainActivity.kt`. |
| **`ComposeView` & `ViewCompositionStrategy`** | Embeds Compose UI inside a `Fragment` and disposes it when the Fragment's view is destroyed. | `AlertsFragment.kt`, `NewsFragment.kt`, `NotificationFragment.kt`, `SettingsFragment.kt`. |
| **`animateColorAsState` & `animateContentSize`** | Smoothly animates color and pill width transitions on state change. | Active tab pill animation in `FloatingPillBottomNav.kt`. |
| **`combinedClickable`** | Modifier supporting both normal tap (`onClick`) and long-press (`onLongClick`). | `AlertItemCard` in `AlertsScreen.kt` to open details on tap and options menu on long-press. |
| **`@OptIn(...)`** | Opts in to experimental Compose APIs (`ExperimentalFoundationApi`, `ExperimentalMaterial3Api`). | `AlertsScreen.kt`, `NoticeDetailScreen.kt`. |
| **`@Preview`** | Renders a live design preview inside Android Studio without running the emulator. | `AlertsScreenPreview`, `NewsScreenPreview`, `NotificationsScreenPreview`, `SettingsScreenPreview`, `FloatingPillBottomNavPreview`. |

---

## 7. Room, LiveData, Android & Firebase Keywords

| Keyword / API | Meaning | Why We Used It & Exact Example |
|---|---|---|
| **`@Database`, `@Entity`, `@PrimaryKey`, `@Dao`, `@Query`, `@Insert`, `@Update`, `@Delete`** | Room SQLite annotations: `@Entity` defines the table, `@Dao` defines compile-time checked SQL queries, `@Database` exposes the DAOs. | `AppDatabase.kt`, `AlertEntity.kt`, `AlertDao.kt`, `ReminderEntity.kt`, `ReminderDao.kt`. |
| **`OnConflictStrategy.REPLACE`** | Overwrites an existing row if the same `@PrimaryKey` `id` is inserted again. | `AlertDao.kt` for idempotent cloud-to-Room sync. |
| **`LiveData`, `MutableLiveData`, `MediatorLiveData`** | Lifecycle-aware observable data holders. `MediatorLiveData` transforms Room's `AlertEntity` list into UI `AlertData` list. | `AuthViewModel.kt`, `MainViewModel.kt`. |
| **`AndroidViewModel` & `ViewModelProvider.Factory`** | `AndroidViewModel` provides `Application` context (needed for `AppDatabase` & `WorkManager`); `Factory` injects repositories into `MainViewModel`. | `MainViewModel.kt`, `MainViewModelFactory.kt`. |
| **`ChildEventListener` vs `ValueEventListener`** | Firebase RTDB listeners: `ChildEventListener` streams per-item additions/changes (`AlertsFragment`, `MainActivity`); `ValueEventListener` delivers the full snapshot (`NewsFragment`, `NotificationFragment`). | `AlertsFragment.kt`, `NewsFragment.kt`, `NotificationFragment.kt`, `MainActivity.kt`. |
| **`PendingIntent` & `FLAG_IMMUTABLE`** | Deferred `Intent` given to the Android notification tray so tapping a notification opens `AnnouncementDetailActivity` securely. | `NotificationHelper.kt`. |
| **`NotificationChannel`** | Android 8.0+ notification category (`CHANNEL_URGENT` high priority vs `CHANNEL_GENERAL`). | `NotificationHelper.createNotificationChannels()`. |
| **`SharedPreferences`** | Lightweight key-value storage for simple flags. | Stores `onboarding_completed` under `"Settings"` in `OnboardingActivity.kt` and `SettingsFragment.kt`. |
