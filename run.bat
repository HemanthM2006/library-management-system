@echo off
set PROJECT_DIR=%~dp0
set OUT_DIR=%PROJECT_DIR%target\classes
set LIB=%PROJECT_DIR%lib\mysql-connector-j-9.2.0.jar

if not exist "%OUT_DIR%\main\LibraryApp.class" (
    echo Classes not found. Running build.bat first...
    call "%PROJECT_DIR%build.bat"
    if errorlevel 1 exit /b 1
)

java -cp "%OUT_DIR%;%LIB%" main.LibraryApp
