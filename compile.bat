@echo off
setlocal
cd /d "%~dp0"

if not exist "out" mkdir out

echo Compiling Java source files...
javac -cp "lib\mysql-connector-j-26.10.0.jar" -d out src\*.java

if %ERRORLEVEL% equ 0 (
    echo.
    echo ====================================
    echo   BUILD SUCCESSFUL
    echo ====================================
    echo Run the application using compile_and_run.bat or:
    echo java -cp "out;lib\mysql-connector-j-26.10.0.jar" Main
) else (
    echo.
    echo ====================================
    echo   BUILD FAILED
    echo ====================================
)
pause
