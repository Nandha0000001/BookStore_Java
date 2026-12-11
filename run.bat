@echo off
setlocal enabledelayedexpansion

set "JAVA_HOME=C:\Users\DHAARINI\.tools\jdk-17.0.20.1+1"
set "MAVEN_HOME=C:\Users\DHAARINI\.tools\apache-maven-3.9.9"
set "MYSQL_HOME=C:\Program Files\MySQL\MySQL Server 8.0"
set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%MYSQL_HOME%\bin;%PATH%"

set DB_URL=jdbc:mysql://localhost:3306/bookstore_db?serverTimezone=UTC
set DB_USER=root
set DB_PASSWORD=bookstore@123
set PORT=8080

echo ==============================================
echo  Book Store Management System Launcher
echo ==============================================

:: Check if port 3306 is listening
netstat -ano | findstr /R /C:":3306 .*LISTENING" >nul
if %ERRORLEVEL% neq 0 (
    echo Starting local MySQL Server...
    start /B "" "%MYSQL_HOME%\bin\mysqld.exe" --defaults-file="C:\ProgramData\MySQL\MySQL Server 8.0\my.ini" >nul 2>&1
    timeout /t 3 /nobreak >nul
)

echo Starting web server on http://localhost:8080 ...
cd book-store-management
mvn -q exec:java
pause
