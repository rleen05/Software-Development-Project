
# Overbooked App

Overbooked is a group project for CS3710.  
It’s a calendar + planner + to-do list + private mood journal.  
Each user can create an account, keep a private journal, and share calendar events with others.

---

## Folder Structure
```
team-project-calendar-planner/
├─ .vscode
│ ├─ settings.json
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
│ ├─ resources/ ← design assets (FXML, CSS, images)
│ │
│ ├─ src/ ← Java source root
│ │ └─ overbooked/ ← Java package folder (package overbooked;)
│ │    ├─ CalendarManager.java
│ │    ├─ Event.java
│ │    ├─ JournalEntry.java
│ │    ├─ JournalManager.java
│ │    ├─ Main.java
│ │    ├─ Task.java
│ │    └─ TaskManager.java
│ │
│ └─ out/ ← compiler output (created by javac -d)
│ ├─ -d
│ ├─ .DS_Store
│ ├─ .gitignore
│ ├─  README.md ← this file
└─ overbooked.db <- 
```

---
## Clone


## How to Compile and Run
From the repo root (`team-project-calendar-planner/`):

### 1. Compile

**Windows(powershell/CMD):**
```powershell
javac -d overbooked\out overbooked\src\overbooked\*.java
 ```

**Mac/Linux(Terminal):**
```linux
javac -d overbooked/out overbooked/src/overbooked/*.java
```

### 2. Run

**Windows(powershell/CMD):**
```powershell
java -cp overbooked\out overbooked.Main
```

**Mac/Linux(Terminal):**
```Linux
java -cp overbooked/out overbooked.Main
```

## Data Notes
The program creates files in overbooked/data/ automatically:

users.csv for login/registration.

users/<username>/journal.csv for each user’s journal.

users/<username>/tasks.csv and users/<username>/events.csv can be added later.


You don’t need to create these files manually.











