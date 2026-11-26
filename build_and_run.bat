@echo off
chcp 65001 >nul
title Coffee Shop POS - Build & Run
echo ========================================================
echo   Coffee Shop Management System (Java Desktop POS)
echo ========================================================

if not exist "bin" mkdir "bin"

echo Compiling Java source files...
javac -encoding UTF-8 -sourcepath src -cp "lib/*" -d bin src/com/coffeeshop/App.java

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compilation failed!
    pause
    exit /b %ERRORLEVEL%
)

echo Compilation successful! Launching application...
java -Dfile.encoding=UTF-8 -cp "bin;lib/*" com.coffeeshop.App

pause
