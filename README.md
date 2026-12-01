# SZABIST Student Portal — Android Application

An Android mobile application for the **SZABIST Student Portal** built with **Java** and **XML**. The app provides student authentication, a tabbed dashboard with a navigation drawer, dynamic course management with `RecyclerView`, options/context/popup menus, academic results, attendance tracking, a student profile, settings, and a digital student identity card.

---

## 📱 Implemented Screens & Features

| # | Screen / Component | Description |
|---|--------------------|-------------|
| 1 | **Splash Screen** (`SplashActivity`) | Displays the SZABIST logo, app name, and tagline. Automatically navigates to Login after 2.5 seconds. |
| 2 | **Login Screen** (`MainActivity`) | Username and password authentication with input validation and session state tracking. |
| 3 | **Registration Screen** (`RegisterActivity`) | New student registration with Full Name, Student ID, Email, Password, and Confirm Password validation. |
| 4 | **Forgot Password Screen** (`ForgotPasswordActivity`) | Accepts an email address, validates format, and navigates to Reset Password. |
| 5 | **Reset Password Screen** (`ResetPasswordActivity`) | New Password and Confirm Password validation, returning to Login on success. |
| 6 | **Dashboard** (`DashboardActivity`) | Hosts `TabLayout` + `ViewPager2` (Home, Courses, Results), a `NavigationView` drawer, and a `MaterialToolbar` with an Options Menu. |
| 7 | **Student Profile** (`ProfileActivity`) | Displays student information with an Edit Contact Info dialog, Back to Dashboard, and Logout. |
| 8 | **Student ID Card** (`CardActivity`) | Digital student identity card showing photo, university branding, and personal details. |
| 9 | **Attendance** (`AttendanceActivity`) | Displays overall attendance and per-course attendance records derived from `CourseData`. |
| 10 | **Settings** (`SettingsActivity`) | Dark Mode toggle, academic notification preferences, and course list reset. |

### Demo Credentials

| Username | Password |
|----------|----------|
| `Aleeya Fatima` | `aleeya27` |

---

## 🧩 Architecture Highlights

- **Data Source (`Course` & `CourseData`)**: `Course` holds `courseName`, `courseCode`, `instructorName`, `creditHours`, and `courseDescription`. `CourseData` provides an `ArrayList<Course>` with the 9 Fall 2026 BSAI 5 - Section A courses (*Artificial Neural Networks*, *Knowledge Representation and Reasoning*, *Machine Learning*, *Mobile Application Development*, *Lab: Artificial Neural Networks*, *Lab: Machine Learning*, *Operating Systems*, *Entrepreneurship*, and *Lab: Operating Systems*).
- **RecyclerView & `CourseAdapter`**: Displays courses dynamically in Material cards (`item_course.xml`) with `CourseViewHolder`, live search filtering, Add Course FAB, Undo Snackbar on deletion, `updateCourse()`, and `removeCourse()`.
- **Menus**:
  - **Options Menu (`menu_options.xml`)**: Settings, About dialog, and Logout.
  - **Context Menu (`menu_course_context.xml`)**: Long-press on any course card for View Details, Edit Course, or Delete Course (with confirmation).
  - **Popup Menu (`menu_course_popup.xml`)**: Tap the three-dot icon on any course card for View Details, Edit, or Delete.
- **Tab Navigation (`DashboardPagerAdapter`)**: Smooth switching between `HomeFragment`, `CoursesFragment`, and `ResultsFragment`.
- **Navigation Drawer (`menu_drawer.xml`, `nav_header.xml`)**: Displays student photo, name, and email, and navigates across Dashboard, My Courses, Attendance, Results, Student Profile, Student ID Card, Settings, and Logout.

---

## 🔧 Setup & Execution Instructions

1. Open the project folder in **Android Studio**.
2. In **Settings → Build, Execution, Deployment → Build Tools → Gradle**, ensure **Gradle JDK** is set to **JDK 17** (e.g., Temurin 17), as AGP `8.3.2` / Gradle `8.4` requires JDK 17.
3. Wait for Gradle sync to complete (`compileSdk = 34`, `minSdk = 24`).
4. Connect an Android device or start an Android Emulator (API 24+).
5. Click **Run** (`▶`) or press `Shift + F10`.
6. Log in with `Aleeya Fatima` / `aleeya27`.
