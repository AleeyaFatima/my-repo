# SZABIST Student Portal — Android Application

An Android mobile application for the **SZABIST Student Portal** built with **Java** and **XML**. The app provides student authentication, a tabbed dashboard with a navigation drawer, SQLite-backed course management with `RecyclerView`, options/context/popup menus, REST API integration with offline-first sync, an in-app `WebView` browser, campus location directions, local notifications, and on-device Google ML Kit OCR document scanning.

---

## 📱 Implemented Screens & Features

| # | Screen / Component | Description |
|---|--------------------|-------------|
| 1 | **Splash Screen** (`SplashActivity`) | Displays the SZABIST logo, applies saved Dark Mode, and auto-routes to Dashboard (if Remember Me is active) or Login. |
| 2 | **Login Screen** (`MainActivity`) | Username/password authentication with **Remember Me** persistence via `SessionManager` (`SharedPreferences`). |
| 3 | **Registration & Password Recovery** (`RegisterActivity`, `ForgotPasswordActivity`, `ResetPasswordActivity`) | Input-validated registration and password recovery flows. |
| 4 | **Dashboard** (`DashboardActivity`) | `TabLayout` + `ViewPager2` (Home, Courses, Results), `DrawerLayout` + `NavigationView`, and `MaterialToolbar` Options Menu. |
| 5 | **Courses** (`CoursesFragment`, `CourseAdapter`, `DatabaseHelper`) | SQLite-backed `RecyclerView` (`INSERT`, `SELECT`, `UPDATE`, `DELETE`) with live search, Add Course FAB, Context Menu, Popup Menu, and Undo Snackbar. |
| 6 | **Announcements & Cloud Sync** (`AnnouncementsActivity`, `ApiClient`) | REST API `GET` & `POST` JSON integration (`HttpURLConnection` + `org.json`) with offline-first SQLite caching. |
| 7 | **SZABIST Website** (`WebPortalActivity`) | In-app `WebView` mini browser with URL bar, loading progress bar, error handling, and back-history navigation. |
| 8 | **Campus Location** (`CampusLocationActivity`) | Displays SZABIST Islamabad Campus coordinates, map preview, and Google Maps directions launcher. |
| 9 | **Document Scanner (OCR)** (`OcrScannerActivity`) | Uses **Google ML Kit Text Recognition** (`com.google.mlkit:text-recognition`) to extract text from gallery, camera, or sample document images. |
| 10 | **Profile, ID Card, Attendance & Settings** (`ProfileActivity`, `CardActivity`, `AttendanceActivity`, `SettingsActivity`) | Persisted contact edits, digital student ID card, per-course attendance, Dark Mode toggle, and **Send Demo Notification** (`NotificationHelper`). |

### Demo Credentials

| Username | Password |
|----------|----------|
| `Aleeya Fatima` | `aleeya27` |

---

## 🌐 REST API Endpoints (Tested in Postman & Android)

1. **Fetch Campus Announcements (`GET`)**
   - URL: `https://jsonplaceholder.typicode.com/posts?_limit=6`
   - Header: `Accept: application/json`
   - Response: `200 OK` JSON array cached into SQLite `announcements` table.
2. **Send Portal Feedback (`POST`)**
   - URL: `https://jsonplaceholder.typicode.com/posts`
   - Header: `Content-Type: application/json`
   - Body: `{"title": "Course Sync Check", "body": "Aleeya Fatima - BSAI 5A", "userId": 1}`
   - Response: `201 Created` JSON object.

---

## 🔧 Setup & Execution Instructions

1. Open the project folder in **Android Studio**.
2. In **Settings → Build, Execution, Deployment → Build Tools → Gradle**, set **Gradle JDK** to **JDK 17** (`jbr-17` or `temurin-17`).
3. Sync Gradle (`compileSdk = 34`, `minSdk = 24`) and run on an emulator or physical device (API 24+).
4. Log in with `Aleeya Fatima` / `aleeya27`.
