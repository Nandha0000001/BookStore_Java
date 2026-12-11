@echo off
set "MYSQL_BIN=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
if not exist "%MYSQL_BIN%" (
    set "MYSQL_BIN=mysql"
)

echo ==============================================
echo  Setting up Book Store Database...
echo ==============================================

echo [1/2] Applying schema.sql...
"%MYSQL_BIN%" -u root -pbookstore@123 < "book-store-management\database\schema.sql"
if %ERRORLEVEL% neq 0 (
    echo Error applying schema.sql
    pause
    exit /b %ERRORLEVEL%
)

echo [2/2] Applying sample_data.sql...
"%MYSQL_BIN%" -u root -pbookstore@123 < "book-store-management\database\sample_data.sql"
if %ERRORLEVEL% neq 0 (
    echo Error applying sample_data.sql
    pause
    exit /b %ERRORLEVEL%
)

echo.
echo Database setup completed successfully!
pause
