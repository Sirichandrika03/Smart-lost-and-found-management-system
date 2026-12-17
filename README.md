# Smart Lost and Found Management System

A desktop application developed in **Java and Java Swing** with **MySQL Database (JDBC)**, demonstrating core **Object-Oriented Programming (OOPS)** principles for Project-Based Learning (PBL).

---

## 1. Project Overview
The **Smart Lost and Found Management System** provides an automated platform for universities, campuses, and organizations to report, search, manage, and automatically correlate lost belongings with items found and turned into security vaults.

### Key Highlights:
- **Pure Java Desktop Application**: Built natively using Java Swing (`JFrame`, `JPanel`, `JTable`, `JButton`, `CardLayout`, `JOptionPane`).
- **No Web Technologies**: Zero HTML, CSS, JavaScript, or browser rendering dependencies.
- **Smart Matching Engine**: Algorithmic similarity matcher that cross-correlates lost and found reports based on category, keyword tokens, location proximity, and reporting dates.
- **Role-Based Access Control**: Tailored dashboards and permissions for Administrators and Campus Users.
- **MySQL Database Persistence**: Complete CRUD operations executed over JDBC with automated schema generation and starter seeding.

---

## 2. Demonstration of OOPS Concepts (Crucial for PBL)

| OOPS Concept | Implementation in Project | Key Code References |
| :--- | :--- | :--- |
| **Encapsulation** | All model attributes (`User`, `Admin`, `RegularUser`, `Item`, `LostItem`, `FoundItem`, `MatchResult`) are declared `private`. Public getters and setters enforce validation checks before mutating state. | [`User.java`](file:///c:/Users/admin/Desktop/oops-pbl/src/com/lostfound/model/User.java)<br>[`Item.java`](file:///c:/Users/admin/Desktop/oops-pbl/src/com/lostfound/model/Item.java)<br>[`LostItem.java`](file:///c:/Users/admin/Desktop/oops-pbl/src/com/lostfound/model/LostItem.java) |
| **Inheritance** | **1. User Hierarchy**: Abstract base class `User` is extended by `Admin` and `RegularUser`.<br>**2. Item Hierarchy**: Abstract base class `Item` is extended by `LostItem` and `FoundItem`. Common properties are inherited, avoiding code duplication. | [`Admin.java`](file:///c:/Users/admin/Desktop/oops-pbl/src/com/lostfound/model/Admin.java)<br>[`RegularUser.java`](file:///c:/Users/admin/Desktop/oops-pbl/src/com/lostfound/model/RegularUser.java)<br>[`LostItem.java`](file:///c:/Users/admin/Desktop/oops-pbl/src/com/lostfound/model/LostItem.java)<br>[`FoundItem.java`](file:///c:/Users/admin/Desktop/oops-pbl/src/com/lostfound/model/FoundItem.java) |
| **Polymorphism** | **1. Dynamic Method Overriding (Runtime)**: Subclasses override `getRoleBadge()`, `hasAdminPrivileges()`, `getItemType()`, `getSummary()`, and `toString()`.<br>**2. Static Method Overloading (Compile-Time)**: Overloaded search and match methods in `ItemOperations` and `SmartMatcher`. | [`ItemOperations.java`](file:///c:/Users/admin/Desktop/oops-pbl/src/com/lostfound/controller/ItemOperations.java)<br>[`ItemController.java`](file:///c:/Users/admin/Desktop/oops-pbl/src/com/lostfound/controller/ItemController.java)<br>[`SmartMatcher.java`](file:///c:/Users/admin/Desktop/oops-pbl/src/com/lostfound/controller/SmartMatcher.java) |
| **Abstraction** | Abstract classes (`User`, `Item`) define mandatory contracts with abstract methods (`getItemType()`, `hasAdminPrivileges()`). Interfaces (`ItemOperations`, `UserOperations`, `SmartMatcher`) decouple GUI views from database CRUD logic. | [`Item.java`](file:///c:/Users/admin/Desktop/oops-pbl/src/com/lostfound/model/Item.java)<br>[`UserOperations.java`](file:///c:/Users/admin/Desktop/oops-pbl/src/com/lostfound/controller/UserOperations.java)<br>[`SmartMatcher.java`](file:///c:/Users/admin/Desktop/oops-pbl/src/com/lostfound/controller/SmartMatcher.java) |

---

## 3. Class & Architecture Diagram

```
                              ┌────────────────────┐
                              │  <<abstract>>      │
                              │       User         │
                              └─────────┬──────────┘
                                        │
                    ┌───────────────────┴───────────────────┐
                    │                                       │
         ┌──────────┴─────────┐                  ┌──────────┴─────────┐
         │       Admin        │                  │    RegularUser     │
         └────────────────────┘                  └────────────────────┘

                              ┌────────────────────┐
                              │  <<abstract>>      │
                              │       Item         │
                              └─────────┬──────────┘
                                        │
                    ┌───────────────────┴───────────────────┐
                    │                                       │
         ┌──────────┴─────────┐                  ┌──────────┴─────────┐
         │      LostItem      │                  │     FoundItem      │
         └────────────────────┘                  └────────────────────┘

       ┌──────────────────────┐                  ┌──────────────────────┐
       │   <<interface>>      │                  │   <<interface>>      │
       │   UserOperations     │                  │   ItemOperations     │
       └──────────┬───────────┘                  └──────────┬───────────┘
                  │                                         │
       ┌──────────┴───────────┐                  ┌──────────┴───────────┐
       │    UserController    │                  │    ItemController    │
       └──────────────────────┘                  └──────────────────────┘
```

---

## 4. Package Structure

```
c:\Users\admin\Desktop\oops-pbl\
├── .vscode\
│   ├── launch.json                   # Antigravity run/debug configurations
│   └── settings.json                 # Classpath & source directory mapping
├── bin\                              # Compiled Java bytecode (.class files)
├── db\
│   └── schema.sql                    # MySQL DDL & Starter Seed Data
├── lib\
│   └── mysql-connector-j-8.3.0.jar   # MySQL JDBC Driver
├── src\
│   └── com\lostfound\
│       ├── Main.java                 # Application entry point & L&F setup
│       ├── TestRunner.java           # Headless Integration Test Suite (10 Tests)
│       ├── model\
│       │   ├── Item.java             # [Abstraction] Abstract base item
│       │   ├── LostItem.java         # [Inheritance] Lost item specialization
│       │   ├── FoundItem.java        # [Inheritance] Found item specialization
│       │   ├── User.java             # [Abstraction] Abstract base user
│       │   ├── Admin.java            # [Inheritance] Admin role specialization
│       │   ├── RegularUser.java      # [Inheritance] Standard campus user
│       │   ├── MatchResult.java      # [Encapsulation] Paired similarity score
│       │   └── ItemStatus.java       # Type-safe item status enum
│       ├── database\
│       │   ├── DatabaseConnection.java # JDBC connection manager with fallback
│       │   └── DatabaseInitializer.java# Auto-generates DB schema & seed data
│       ├── controller\
│       │   ├── UserOperations.java   # [Abstraction] User contract interface
│       │   ├── UserController.java   # Auth & user CRUD implementation
│       │   ├── ItemOperations.java   # [Abstraction] Item contract interface
│       │   ├── ItemController.java   # Item CRUD & overloaded search methods
│       │   ├── SmartMatcher.java     # [Abstraction] Matching engine interface
│       │   └── SmartMatchController.java # Algorithmic scoring logic
│       └── view\
│           ├── UITheme.java          # Modern color tokens, fonts & renderers
│           ├── MainFrame.java        # Main window coordinator (CardLayout)
│           ├── LoginPanel.java       # Authentication screen & quick demo fills
│           ├── RegisterDialog.java   # Account creation modal
│           ├── UserDashboardPanel.java # User KPI summary & quick actions
│           ├── ReportLostItemPanel.java# Lost item reporting form
│           ├── ReportFoundItemPanel.java# Found item reporting form
│           ├── ViewItemsPanel.java   # JTable browser with multi-filter search
│           ├── SmartMatchPanel.java  # Flagship match correlate & pair screen
│           └── AdminDashboardPanel.java# Admin management, status updates & users
├── config.properties                 # Database connection settings
├── compile.bat                       # One-click compiler script
├── run.bat                           # One-click execution script
├── setup_db.bat                      # Database reset script
└── README.md                         # Documentation
```

---

## 5. Database Schema (`lost_found_db`)

The application automatically connects to MySQL and creates tables if they do not exist:

1. **`users` Table**:
   - `user_id` (INT, PK, AUTO_INCREMENT)
   - `username` (VARCHAR(50), UNIQUE)
   - `password` (VARCHAR(100))
   - `full_name` (VARCHAR(100))
   - `email` (VARCHAR(100))
   - `phone` (VARCHAR(20))
   - `role` (ENUM: `'ADMIN'`, `'USER'`)
   - `created_at` (TIMESTAMP)

2. **`lost_items` Table**:
   - `lost_id` (INT, PK, AUTO_INCREMENT)
   - `user_id` (INT, FK -> users.user_id)
   - `item_name` (VARCHAR(100))
   - `category` (VARCHAR(50))
   - `description` (TEXT)
   - `lost_location` (VARCHAR(150))
   - `lost_date` (DATE)
   - `contact_info` (VARCHAR(100))
   - `reward` (VARCHAR(50))
   - `status` (VARCHAR(20): `'Lost'`, `'Matched'`, `'Returned'`, `'Cancelled'`)
   - `created_at` (TIMESTAMP)

3. **`found_items` Table**:
   - `found_id` (INT, PK, AUTO_INCREMENT)
   - `user_id` (INT, FK -> users.user_id)
   - `item_name` (VARCHAR(100))
   - `category` (VARCHAR(50))
   - `description` (TEXT)
   - `found_location` (VARCHAR(150))
   - `found_date` (DATE)
   - `contact_info` (VARCHAR(100))
   - `storage_location` (VARCHAR(150))
   - `status` (VARCHAR(20): `'Found'`, `'Matched'`, `'Returned'`, `'Disposed'`)
   - `created_at` (TIMESTAMP)

---

## 6. How to Run in Antigravity IDE

### Method 1: Running from Antigravity IDE
1. Open the project folder `c:\Users\admin\Desktop\oops-pbl` in Antigravity.
2. Open [`Main.java`](file:///c:/Users/admin/Desktop/oops-pbl/src/com/lostfound/Main.java).
3. Press **`F5`** or navigate to the **Run & Debug** pane on the left side.
4. Select **`Launch Lost & Found System (GUI)`** and click **Start Debugging / Run**.
5. The Java Swing desktop window will launch immediately!

### Method 2: Running via Command Line / Terminal
Open PowerShell or Command Prompt inside the project root:
```powershell
# Step 1: Compile all Java sources
javac -cp "lib/*;bin" -d bin src/com/lostfound/*.java src/com/lostfound/model/*.java src/com/lostfound/database/*.java src/com/lostfound/controller/*.java src/com/lostfound/view/*.java

# Step 2: Run the Desktop GUI
java -cp "lib/*;bin" com.lostfound.Main
```

### Method 3: Using the Windows Batch Scripts
- Double-click **`compile.bat`** to compile the project.
- Double-click **`run.bat`** to start the desktop GUI.

---

## 7. Pre-Configured Test Accounts

The database comes pre-seeded with sample users and records for instant evaluation:

| Role | Username | Password | Full Name | Access Level |
| :--- | :--- | :--- | :--- | :--- |
| **Administrator** | `admin` | `admin123` | System Administrator | Full access: Admin Console, Item Lifecycle Management, User Directory, Global Metrics |
| **Regular User** | `john_doe` | `user123` | John Doe | User Dashboard, Report Lost Item, Report Found Item, Smart Match Finder |
| **Regular User** | `alice_smith` | `user123` | Alice Smith | User Dashboard, Report Lost Item, Report Found Item, Smart Match Finder |

*(Quick-fill demo buttons are provided directly on the Login screen for instant one-click login).*

---

## 8. Smart Matching Algorithm Details

The `SmartMatchController` analyzes unreturned items and scores each pair between **0% and 100%**:
1. **Category Exact Match (35%)**: Guarantees items belong to the same functional group.
2. **Item Name Token Similarity (35%)**: Evaluates token overlap and substring containment (e.g. *"Dell XPS 15 Laptop"* and *"Dell Laptop (Silver)"* match on `"dell"` and `"laptop"`).
3. **Location Proximity (20%)**: Checks if items were lost and found in the same campus area (e.g. *"Central Library 2nd Floor"*).
4. **Date Consistency (10%)**: Confirms the item was found on or after the date it was reported lost (within a 14-day window).

When two items match with confidence $\ge 40\%$, they appear in the **Smart Match Finder**, with side-by-side dossiers and a button to verify and pair them as `Matched`.

---

## 9. Verification & Automated Test Suite

A headless integration test suite is included in [`TestRunner.java`](file:///c:/Users/admin/Desktop/oops-pbl/src/com/lostfound/TestRunner.java).
To run all 10 automated test cases:
```powershell
java -ea -cp "lib/*;bin" com.lostfound.TestRunner
```
**Test Results:**
```
====================================================
  STARTING INTEGRATION TEST SUITE
====================================================
[TEST 1] Testing Database Connection... PASSED!
[TEST 2] Running Database Initializer... PASSED!
[TEST 3] Testing Authentication & Polymorphic Roles... PASSED!
[TEST 4] Testing User Registration & Encapsulation... PASSED!
[TEST 5] Testing Lost Item Reporting (CREATE & READ)... PASSED!
[TEST 6] Testing Found Item Reporting (CREATE & READ)... PASSED!
[TEST 7] Testing Overloaded Search Operations... PASSED!
[TEST 8] Testing Smart Matching Engine... PASSED!
[TEST 9] Testing Status Update Lifecycle (UPDATE)... PASSED!
[TEST 10] Testing Record Cleanup (DELETE)... PASSED!
====================================================
  ALL 10 INTEGRATION TESTS COMPLETED SUCCESSFULLY!
====================================================
```

