@echo off
REM Usage: setup-db.bat [mysql_password]
REM Creates database: library_management

set MYSQL="C:\Program Files\MySQL\MySQL Server 9.7\bin\mysql.exe"
set SQL_FILE=%~dp0sql\library_management.sql

if not exist %MYSQL% (
    echo MySQL client not found at %MYSQL%
    echo Update the MYSQL path in setup-db.bat or run sql\library_management.sql manually.
    exit /b 1
)

if "%~1"=="" (
    echo Running database setup with root and no password...
    %MYSQL% -u root < "%SQL_FILE%"
) else (
    echo Running database setup with root password...
    %MYSQL% -u root -p"%~1" < "%SQL_FILE%"
)

if errorlevel 1 (
    echo.
    echo Database setup failed.
    echo 1. Verify MySQL Server is running
    echo 2. Update src\main\resources\database.properties with your credentials
    echo 3. Or set DB_PASSWORD environment variable before running the app
    exit /b 1
)

echo Database 'library_management' setup completed successfully.
