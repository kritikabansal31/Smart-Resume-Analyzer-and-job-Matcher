@echo off
setlocal enabledelayedexpansion

echo ============================================================
echo   Smart Resume Analyzer - Web Server Setup
echo ============================================================
echo.

REM ── Check Java ────────────────────────────────────────────────
java -version >nul 2>&1
if errorlevel 1 (
  echo ERROR: Java is not installed or not on PATH.
  echo Please install Java 17+ from https://adoptium.net
  pause & exit /b 1
)
echo [OK] Java found.

REM ── Locate or download Maven ───────────────────────────────────
set MVN_DIR=%~dp0.mvn\apache-maven
set MVN_EXE=%MVN_DIR%\bin\mvn.cmd

if not exist "%MVN_EXE%" (
  echo.
  echo Maven not found. Downloading Apache Maven 3.9.6...
  echo This is a one-time download (~10 MB).
  echo.

  set MVN_ZIP=%~dp0.mvn\apache-maven-3.9.6-bin.zip
  set MVN_URL=https://dlcdn.apache.org/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip

  REM Use PowerShell to download
  powershell -Command "Invoke-WebRequest -Uri '!MVN_URL!' -OutFile '!MVN_ZIP!'" 
  if errorlevel 1 (
    echo ERROR: Failed to download Maven. Check your internet connection.
    pause & exit /b 1
  )

  REM Extract
  powershell -Command "Expand-Archive -Path '!MVN_ZIP!' -DestinationPath '%~dp0.mvn\'" 
  if errorlevel 1 (
    echo ERROR: Failed to extract Maven.
    pause & exit /b 1
  )

  REM Rename extracted folder to 'apache-maven'
  for /d %%i in ("%~dp0.mvn\apache-maven-*") do (
    if not "%%i"=="%MVN_DIR%" rename "%%i" "apache-maven" 2>nul
  )

  del /q "!MVN_ZIP!" 2>nul
  echo [OK] Maven downloaded and ready.
)

echo [OK] Maven found at %MVN_EXE%
echo.

REM ── Build ──────────────────────────────────────────────────────
echo Building the web project...
cd /d "%~dp0"
call "%MVN_EXE%" package -q -DskipTests
if errorlevel 1 (
  echo.
  echo ERROR: Build failed. Check the output above for details.
  pause & exit /b 1
)
echo [OK] Build successful.
echo.

REM ── Run ────────────────────────────────────────────────────────
echo Starting Smart Resume Analyzer Web Server...
echo.
echo  Open your browser at:  http://localhost:8080
echo.
echo  Press Ctrl+C to stop the server.
echo ============================================================
echo.

java -jar "%~dp0target\resume-analyzer-web-1.0.0.jar"

pause
