
# Overbooked App

Overbooked is a group project for CS3710.  
It’s a calendar + planner + to-do list + private mood journal.  
Each user can create an account, keep a private journal, and see tasks in the calendar.

---

## Folder Structure
```
team-project-calendar-planner/
│
├─ data
│ ├─ R-leen
│ │ └─ journal.csv
│ ├─ alex
│ │ └─ journal.csv
│ ├─ benthany
│ │ └─ journal.csv
│ ├─ breeze
│ │ └─ journal.csv
│ ├─ cody
│ │ └─ journal.csv
│ │
├─ overbooked/ ← main project folder
│ ├─ data/ ← runtime storage (created automatically)
│ │
│ ├─ lib/ <- contains the sqlite jar file
│ │
│ ├─ resources/ ← design assets (FXML, CSS, images)
│ │
│ ├─ src/ ← Java source root
│ │ └─ overbooked/ ← Java package folder (package overbooked;)
│ │    ├─ CalendarManager.java
│ │    ├─ Event.java
│ │    ├─ JournalEntry.java
│ │    ├─ JournalManager.java
│ │    ├─ .gitignore
│ │    ├─ AppContext.java
│ │    ├─ AppController.java
│ │    ├─ AuthService.java
│ │    ├─ DatabaseManager.java
│ │    ├─ DayController.java
│ │    ├─ DbTest.java
│ │    ├─ JournalController.java
│ │    ├─ JournalStore.java
│ │    ├─ LoginController.java
│ │    ├─ MonthController.java
│ │    ├─PasswordUtil.java
│ │    ├─ RegisterController.java
│ │    ├─ ResetPasswordController.java
│ │    ├─ SettingsController.java
│ │    ├─ TaskController.java
│ │    ├─ Theme.java
│ │    ├─ ThemeManager.java
│ │    ├─ UIChips.java
│ │    ├─ User.java
│ │    ├─ UserDao.java
│ │    ├─ UserStore.java
│ │    ├─ UserStoreTest.java
│ │    ├─ WeeklyController.java
│ │    ├─ Main.java
│ │    ├─ Task.java
│ │    └─ TaskManager.java
│ │
│ └─ out/ ← compiler output (created by javac -d)
│ ├─ .gitignore
│ ├─  README.md ← this file
└─ overbooked.db <- database
```

---

## Needed
- A unix/Linux based system or windows
- You need to download the sqlite-jdbc-3.51.0.0.jar for the database(users) or add the path to your compile command(Mac)
- Also download the JavaFX SDK files(jar) we used javafx-sdk-21.0.8 


## Clone the repository
```
git clone https://github.com/NMSU-CS-CS371/team-project-calendar-planner.git
 ```


## How to Compile and Run
From the repo root (`team-project-calendar-planner/`):

### 1. Compile

**Windows(powershell/CMD):**
```powershell
javac --module-path "$env:JAVAFX" --add-modules javafx.controls,javafx.fxml,javafx.graphics -d overbooked\out overbooked\src\overbooked\*.java
 ```

**Mac/Linux(Terminal):**
```linux
javac -d overbooked/out overbooked/src/overbooked/*.java
```

### 2. Run

**Windows(powershell/CMD):**
```powershell
java --module-path "$env:JAVAFX" --add-modules javafx.controls,javafx.fxml,javafx.graphics -cp "overbooked\out;overbooked\resources;overbooked\lib\*" overbooked.Main
```

**Mac/Linux(Terminal):**
```Linux
java -cp overbooked/out overbooked.Main
```

## Data Notes
The program creates files in overbooked/data/ automatically:

The applications user database"

users/<username>/journal.csv for each user’s journal.

users/<username>/tasks.csv for each user’s tasks.

You don’t need to create these files manually.

# Wiki Home Page
All of the  information about Overbooked can be found in the wiki!





















