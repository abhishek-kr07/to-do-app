@echo off
REM ============================================================
REM  TaskFlow To-Do Manager — Build & Run Script
REM  Requires:  Java JDK 11 or higher
REM ============================================================

SET JAVAC="C:\Program Files\Java\jdk-26\bin\javac.exe"
SET JAVA="C:\Program Files\Java\jdk-26\bin\java.exe"
SET SRC_DIR=src
SET OUT_DIR=out

echo [1/2] Compiling sources...
if not exist %OUT_DIR% mkdir %OUT_DIR%

%JAVAC% -d %OUT_DIR% ^
    %SRC_DIR%\model\*.java ^
    %SRC_DIR%\manager\*.java ^
    %SRC_DIR%\ui\*.java ^
    %SRC_DIR%\Main.java

if %ERRORLEVEL% neq 0 (
    echo.
    echo ERROR: Compilation failed. Please check the error messages above.
    pause
    exit /b 1
)

echo [2/2] Launching TaskFlow...
%JAVA% -cp %OUT_DIR% Main

pause
