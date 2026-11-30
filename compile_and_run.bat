@echo off
setlocal
cd /d "%~dp0"

echo =============================================
echo   Smart Resume Analyzer - Build and Run
echo =============================================

if not exist "out" mkdir out

echo.
echo Compiling Java source files...
echo.

javac -cp "lib\mysql-connector-j-26.10.0.jar" -d out src\*.java

if %ERRORLEVEL% neq 0 (
    echo.
    echo COMPILATION FAILED. Please review the compilation errors above.
    pause
    exit /b 1
)

echo.
echo Compilation completed successfully!
echo Launching the application...
echo.

java -cp "out;lib\mysql-connector-j-26.10.0.jar" Main

pause
