# build-and-run.ps1
# Usage: run from project root (team-project-calendar-planner)
# It compiles, copies resources (preserving folders), and runs the JavaFX app.

# ---------------- CONFIG ----------------
# Adjust this path if your JavaFX SDK is somewhere else
$fxLib = "C:\Users\manbe\Tools\javafx-sdk-25\lib"

# Java source and out folders
$srcDir = Join-Path (Get-Location) "overbooked\src"
$outDir = Join-Path (Get-Location) "overbooked\out"
$projectRoot = Get-Location

# file types to copy (preserve folder structure)
$resourcePatterns = @("*.fxml","*.css","*.png","*.jpg","*.jpeg","*.svg","*.gif","*.properties")

# ---------------- helper functions ----------------
function Ensure-Dir($path) {
    if (-not (Test-Path $path)) {
        New-Item -ItemType Directory -Path $path | Out-Null
    }
}

function Copy-ResourcePreserve($fileFullPath, $baseRoot, $destRoot) {
    # copy fileFullPath to destRoot\<relative path from baseRoot>
    $rel = $fileFullPath.Substring($baseRoot.Length).TrimStart('\','/')
    $destFull = Join-Path $destRoot $rel
    $destDir = Split-Path $destFull -Parent
    Ensure-Dir $destDir
    Copy-Item -Path $fileFullPath -Destination $destFull -Force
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
# compile all java sources in package folder (change if needed)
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

# ---------------- copy resources (preserve structure) ----------------
Write-Host "Copying resource files (preserving folder structure) ..."

# We'll scan the entire 'overbooked' folder for resource files and copy them into out preserving the path relative to 'overbooked'
$resourceRoot = Join-Path (Get-Location) "overbooked"
foreach ($pattern in $resourcePatterns) {
    Get-ChildItem -Path $resourceRoot -Filter $pattern -Recurse -File -ErrorAction SilentlyContinue |
        ForEach-Object {
            Copy-ResourcePreserve $_.FullName $resourceRoot $outDir
        }
}

# Additionally, ensure top-level copies of login.fxml and application.css exist in classpath root
# (This keeps existing Main.getResource("/login.fxml") working.)
$maybeLogin = Get-ChildItem -Path $resourceRoot -Filter "login.fxml" -Recurse -File -ErrorAction SilentlyContinue | Select-Object -First 1
if ($maybeLogin) {
    Copy-Item -Path $maybeLogin.FullName -Destination (Join-Path $outDir "login.fxml") -Force
    Write-Host "Copied login.fxml to classpath root."
}
$maybeCss = Get-ChildItem -Path $resourceRoot -Filter "application.css" -Recurse -File -ErrorAction SilentlyContinue | Select-Object -First 1
if ($maybeCss) {
    Copy-Item -Path $maybeCss.FullName -Destination (Join-Path $outDir "application.css") -Force
    Write-Host "Copied application.css to classpath root."
}

Write-Host "Resource copy finished."

# ---------------- run the app ----------------
Write-Host "Running the application..."
$javaArgs = @(
    "--module-path", $fxLib,
    "--add-modules", "javafx.controls,javafx.fxml",
    "--enable-native-access=javafx.graphics",
    "-cp", $outDir,
    "overbooked.Main"
)
Start-Process -FilePath "java" -ArgumentList $javaArgs -NoNewWindow -Wait

# exit
Write-Host "Application exited."
