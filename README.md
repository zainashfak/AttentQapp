# AttendIQ - Smart Attendance Application (Assignment 3 Extension)

AttendIQ is an Android application built using **Java** and **XML layouts**, extended for **Assignment 3** with custom adapters, SQLite database integration, options/context/popup menus, tab navigation, and a navigation drawer.

---

## 🌟 Newly Implemented Features (Assignment 3)

### 1. Data Source Integration (SQLite Database)
- **`DatabaseHelper.java`**: Implements `SQLiteOpenHelper` to persist attendance records in a local SQLite database (`attendiq.db`).
- **`AttendanceRecord.java`**: Data model representing attendance logs (`id`, `subject`, `date`, `time`, `status`, `remarks`).
- Full CRUD support: Create (insert record), Read (query all records/filter), Update (edit status/remarks), Delete (remove record).

### 2. Custom Adapter & Data Display
- **`AttendanceAdapter.java`**: Custom `RecyclerView.Adapter` rendering `item_attendance.xml`.
- **`item_attendance.xml`**: CardView row design displaying course icon, subject name, timestamp, colored status badge ("Present", "Late", "Absent"), custom remarks note, and a 3-dot overflow popup trigger.

### 3. Menus Implementation
- **Options Menu (`options_menu.xml`)**:
  - Located in the main toolbar.
  - Options: **Refresh Data**, **Filter Status**, **Clear All Records**, **About AttendIQ**, **Logout**.
- **Context Menu (`context_menu.xml`)**:
  - Activated via long-press on any attendance item row in the History tab.
  - Actions: **Edit Remarks**, **Change Status**, **Delete Record**.
- **Popup Menu (`popup_item_menu.xml`)**:
  - Activated by clicking the overflow 3-dot button on any item card.
  - Actions: **View Details**, **Toggle Status (Present/Late/Absent)**, **Edit Remarks**, **Delete Record**.

### 4. Navigation Components
- **Tab Navigation**:
  - Implemented using `TabLayout` + `ViewPager2` driven by `ViewPagerAdapter` across 4 tabs:
    1. **Home / Dashboard**: Overview statistics, attendance rate calculation, and quick action buttons.
    2. **Mark Attendance**: Subject selection spinner, status radio buttons (Present/Late/Absent), remarks input, and submission button.
    3. **History**: RecyclerView displaying all SQLite records, status filter dropdown, context menu, and popup menu.
    4. **Profile**: Account information, total attendance breakdown, and logout button.
- **Navigation Drawer**:
  - `DrawerLayout` with `NavigationView` side menu, custom `nav_header.xml` header showing user avatar and details, and menu items (`drawer_menu.xml`) allowing rapid access to all app modules.

---

## 🔐 Existing Assignment 2 Features Retained
- Splash screen with session check (`SplashActivity.java`).
- User authentication and session management (`SessionManager.java`, `LoginActivity.java`, `RegisterActivity.java`, `ForgotPasswordActivity.java`).
- Demo credentials: `demo@attendiq.com` / `123456`.

---

## 🚀 How to Run
1. Open the project folder in **Android Studio**.
2. Sync Gradle files (requires JDK 8 or 17).
3. Press **Run** (Shift+F10) on an emulator or Android device.
