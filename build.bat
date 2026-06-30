@echo off
setlocal enabledelayedexpansion

set PROJECT_DIR=%~dp0
set SRC_DIR=%PROJECT_DIR%src\main\java
set RES_DIR=%PROJECT_DIR%src\main\resources
set OUT_DIR=%PROJECT_DIR%target\classes
set LIB=%PROJECT_DIR%lib\mysql-connector-j-9.2.0.jar

if not exist "%PROJECT_DIR%lib" mkdir "%PROJECT_DIR%lib"

if not exist "%LIB%" (
    echo Downloading MySQL JDBC driver...
    powershell -NoProfile -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/9.2.0/mysql-connector-j-9.2.0.jar' -OutFile '%LIB%' -UseBasicParsing"
    if errorlevel 1 (
        echo Failed to download MySQL JDBC driver.
        exit /b 1
    )
)

echo Creating output directory...
if not exist "%OUT_DIR%" mkdir "%OUT_DIR%"

echo Compiling Java sources...
javac -encoding UTF-8 -cp "%LIB%" -d "%OUT_DIR%" ^
    "%SRC_DIR%\model\LibraryEntity.java" ^
    "%SRC_DIR%\model\Book.java" ^
    "%SRC_DIR%\model\Student.java" ^
    "%SRC_DIR%\model\ActivityLog.java" ^
    "%SRC_DIR%\model\LoginLog.java" ^
    "%SRC_DIR%\model\BorrowRecord.java" ^
    "%SRC_DIR%\interfaces\BookRepository.java" ^
    "%SRC_DIR%\interfaces\StudentRepository.java" ^
    "%SRC_DIR%\interfaces\BorrowRepository.java" ^
    "%SRC_DIR%\interfaces\LogRepository.java" ^
    "%SRC_DIR%\interfaces\LibraryService.java" ^
    "%SRC_DIR%\interfaces\LibraryException.java" ^
    "%SRC_DIR%\utility\AppConstants.java" ^
    "%SRC_DIR%\utility\LogoUtil.java" ^
    "%SRC_DIR%\utility\ValidationUtil.java" ^
    "%SRC_DIR%\utility\DialogUtil.java" ^
    "%SRC_DIR%\database\DataAccessException.java" ^
    "%SRC_DIR%\database\DatabaseConnection.java" ^
    "%SRC_DIR%\database\DatabaseInitializer.java" ^
    "%SRC_DIR%\dao\AbstractDAO.java" ^
    "%SRC_DIR%\dao\BookDAO.java" ^
    "%SRC_DIR%\dao\StudentDAO.java" ^
    "%SRC_DIR%\dao\BorrowHistoryDAO.java" ^
    "%SRC_DIR%\dao\LogDAO.java" ^
    "%SRC_DIR%\service\BaseLibraryService.java" ^
    "%SRC_DIR%\service\BookService.java" ^
    "%SRC_DIR%\ui\BookTableModel.java" ^
    "%SRC_DIR%\ui\LoginFrame.java" ^
    "%SRC_DIR%\ui\RegisterDialog.java" ^
    "%SRC_DIR%\ui\LibraryManagementUI.java" ^
    "%SRC_DIR%\ui\DatabaseConfigDialog.java" ^
    "%SRC_DIR%\main\LibraryApp.java"

if errorlevel 1 (
    echo Compilation failed.
    exit /b 1
)

echo Copying resources...
xcopy /Y /Q "%RES_DIR%\*" "%OUT_DIR%\" >nul

echo Build successful.
echo Run: run.bat
