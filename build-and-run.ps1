# build-and-run.ps1
# Usage: run from project root (team-project-calendar-planner)
# It compiles, copies resources (preserving folders), and runs the JavaFX app.

# ---------------- CONFIG ----------------
# Adjust this path if your JavaFX SDK is somewhere else
$fxLib = "C:\Users\manbe\Tools\javafx-sdk-25\lib"

# Java source and out folders
$srcDir = Join-Path (Get-Location) "overbooked\src"
$outDir = Join-Path (Get-Location) "overbooked\out"

# --- This is the path to your FXML, CSS, and images ---
$resourceSrcDir = Join-Path (Get-Location) "overbooked\resources"
$resourceDestDir = Join-Path $outDir "resources"
# ---

# ---------------- helper functions ----------------
function Ensure-Dir($path) {
    if (-not (Test-Path $path)) {
        New-Item -ItemType Directory -Path $path | Out-Null
    }
}

# ---------------- clean and compile ----------------
Write-Host "Using JavaFX libs at: $fxLib"

# remove old out folder to avoid stale files (safe)
if (Test-Path $outDir) {
    Write-Host "Cleaning old output folder: $outDir"
    Remove-Item -Recurse -Force $outDir
}
Ensure-Dir $outDir

# compile .java files
Write-Host "Compiling Java sources..."
$javaFiles = Get-ChildItem -Path $srcDir -Filter *.java -Recurse -File | ForEach-Object FullName
if ($javaFiles.Count -eq 0) {
    Write-Error "No Java sources found under $srcDir"
    exit 1
}

$javacCmd = @(
    'javac',
    "--module-path", $fxLib,
    "--add-modules", "javafx.controls,javafx.fxml",
    "-d", $outDir
) + $javaFiles

# Run javac
$proc = Start-Process -FilePath $javacCmd[0] -ArgumentList $javacCmd[1..($javacCmd.Length-1)] -NoNewWindow -Wait -PassThru
if ($proc.ExitCode -ne 0) {
    Write-Error "Compilation failed (javac exit code $($proc.ExitCode))."
    exit $proc.ExitCode
}
Write-Host "Compilation succeeded."

# ---------------- copy resources (THE FIX) ----------------
Write-Host "Copying resource files..."
if (Test-Path $resourceSrcDir) {
    # This copies C:\...\overbooked\resources\*
    # to C:\...\overbooked\out\resources\
    # This is exactly what /resources/month.fxml needs.
    Write-Host "Found source: $resourceSrcDir"
    Write-Host "Copying all FXML, CSS, PNG files to: $resourceDestDir"
    Ensure-Dir $resourceDestDir
    # This command copies all files *inside* $resourceSrcDir to $resourceDestDir
    Copy-Item -Path (Join-Path $resourceSrcDir "*") -Destination $resourceDestDir -Recurse -Force
    
    # We still need login.fxml at the root for your LoginController
    $loginFile = Join-Path $resourceSrcDir "login.fxml"
    if (Test-Path $loginFile) {
        Copy-Item -Path $loginFile -Destination (Join-Path $outDir "login.fxml") -Force
        Write-Host "Copied login.fxml to classpath root."
    }
    
    # --- ADDED: Copy Register.fxml to root ---
    $registerFile = Join-Path $resourceSrcDir "Register.fxml"
    if (Test-Path $registerFile) {
        Copy-Item -Path $registerFile -Destination (Join-Path $outDir "Register.fxml") -Force
        Write-Host "Copied Register.fxml to classpath root."
    }
    
    # --- ADDED: Copy appShell.fxml to root ---
    $shellFile = Join-Path $resourceSrcDir "appShell.fxml"
    if (Test-Path $shellFile) {
        Copy-Item -Path $shellFile -Destination (Join-Path $outDir "appShell.fxml") -Force
        Write-Host "Copied appShell.fxml to classpath root."
    }

} else {
    Write-Warning "Resource folder not found at: $resourceSrcDir"
}
Write-Host "Resource copy finished."


# ---------------- run the app ----------------
Write-Host "Running the application..."
$javaArgs = @(
    "--module-path", $fxLib,
    "--add-modules", "javafx.controls,javafx.fxml",
    "--enable-native-access=javafx.graphics",
    "-cp", $outDir, # The output directory is the classpath
    "overbooked.Main"
)
Start-Process -FilePath "java" -ArgumentList $javaArgs -NoNewWindow -Wait

# exit
Write-Host "Application exited."