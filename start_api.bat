@echo off
cd /d "%~dp0"

echo =========================================
echo   Smart Resume Analyzer — API Server
echo =========================================

if not exist "out" mkdir out

echo Compiling...
javac -cp "lib\mysql-connector-j-26.10.0.jar" -d out src\*.java
if %ERRORLEVEL% neq 0 (
    echo COMPILE FAILED. See errors above.
    pause
    exit /b 1
)

echo Compile OK. Starting API server on http://localhost:8080
echo Open index.html in your browser after this window shows "Listening".
echo Press Ctrl+C to stop the server.
echo.

java -cp "out;lib\mysql-connector-j-26.10.0.jar" ApiServer
pause
