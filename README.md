# HMS CRM Advanced - Android App

Android application version of the HMS CRM project, built with **Kotlin + Jetpack Compose + Room (SQLite)**.

## Modules
- Dashboard (KPIs, revenue, occupancy, profit)
- Reservations (booking, check-in/out status, history)
- Customers (profiles, segments, loyalty, preferences)
- Rooms (inventory, pricing, status)
- Billing (invoices, paid/pending status)
- Restaurant (menu, orders)
- Staff (employees, departments, shifts)
- Housekeeping & Maintenance (tasks, status)
- Marketing & Loyalty (campaigns, segments)
- Reports & Analytics (revenue/expense/profit summary, expense entry)

## Tech Stack
- Kotlin
- Jetpack Compose + Material 3
- Navigation Compose
- Room Database (SQLite)
- ViewModel / Flow

## Demo Logins
- `admin` / `admin123`
- `reception` / `reception123`
- `manager` / `manager123`

## Open & Run
1. Open this folder in **Android Studio** (latest stable recommended).
2. Let Gradle sync. If wrapper jar is missing, Android Studio will prompt to use/download Gradle.
3. Run on an emulator or Android device (min SDK 24).

## Build APK (Android Studio)
- In Android Studio: **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
- Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Build APK (GitHub Actions)
- Push this project to a GitHub repo.
- The included workflow `.github/workflows/android-build.yml` builds a debug APK on push/manual run.
- Download the `hms-crm-debug-apk` artifact from the Actions run.

## Project Structure
```text
app/src/main/java/com/hmscrm/app/
  MainActivity.kt
  data/
    entity/Entities.kt
    dao/Daos.kt
    db/HmsDatabase.kt
  ui/
    theme/Theme.kt
    screens/Screens.kt
  viewmodel/HmsViewModel.kt
```

## Notes
- Local Room database auto-seeds demo data on first launch.
- This is a complete, extensible foundation; for production add validation, role-based permissions, API sync, exports, and hardened auth.
