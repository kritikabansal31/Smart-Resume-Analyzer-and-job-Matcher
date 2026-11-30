@echo off
setlocal
cd /d "%~dp0"

echo ==============================================
echo   Database Health Check (resume_analyzer)
echo ==============================================
echo.

mysql -u root -p -e "USE resume_analyzer; SHOW TABLES; SELECT 'Database connection verified' AS Status;"

pause
