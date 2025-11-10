
# Overbooked App

Overbooked is a group project for CS3710.  
It’s a calendar + planner + to-do list + private mood journal.  
Each user can create an account, keep a private journal, and share calendar events with others.

Target Java runtime
-------------------

This project targets Java 21 (LTS). If your system uses an older Java runtime, install JDK 21 and ensure `java` and `javac` on your PATH point to that JDK before building or running.

See the "How to upgrade to Java 21 (Windows)" section below for quick PowerShell steps.

---

## Folder Structure
```
team-project-calendar-planner/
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
│
└─ README.md ← this file
```

---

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

## How to upgrade to Java 21 (Windows)

If you need to upgrade your local Java runtime to Java 21 (LTS) on Windows, here are quick steps you can run in PowerShell.

1) Check current versions:

```powershell
java -version
javac -version
```

2) Install a JDK 21 distribution (Adoptium Temurin is recommended). Either download and install from https://adoptium.net or use a package manager (e.g., Chocolatey) if you have it:

```powershell
# With Chocolatey (requires admin PowerShell):
choco install temurin21 -y
```

3) Ensure JAVA_HOME and PATH are set to the JDK 21 installation. Example PowerShell (replace the path with your JDK install folder):

```powershell
$jdkPath = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.0.35-hotspot' # adjust to your install
setx JAVA_HOME $jdkPath
$env:PATH = "$jdkPath\bin;" + $env:PATH
```

4) Re-open PowerShell and verify:

```powershell
java -version
javac -version
```

After installing JDK 21, the existing compile and run instructions in this README should work unchanged (the project uses plain javac/java).

## Data Notes
The program creates files in overbooked/data/ automatically:

users.csv for login/registration.

users/<username>/journal.csv for each user’s journal.

users/<username>/tasks.csv and users/<username>/events.csv can be added later.


You don’t need to create these files manually.










