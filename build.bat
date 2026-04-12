@echo off
setlocal enabledelayedexpansion
REM build.bat — Build Remote Desktop App on Windows

echo ======================================
echo   Building Remote Desktop App
echo ======================================

where javac >nul 2>&1
IF ERRORLEVEL 1 (
    echo ERROR: javac not found. Please install JDK 8 or higher.
    echo Download from: https://adoptium.net
    exit /b 1
)

echo Java version:
java -version

mkdir out 2>nul

break > out\sources.txt
for /r src %%f in (*.java) do (
    set "srcPath=%%f"
    set "srcPath=!srcPath:\=/!"
    echo "!srcPath!" >> out\sources.txt
)

echo Compiling...
javac -d out @out\sources.txt

IF ERRORLEVEL 1 (
    echo Build FAILED!
    exit /b 1
) ELSE (
    echo.
    echo Build successful!
    echo.
    echo Run the app:
    echo   run.bat
    echo   or: java -cp out remotedesktop.Main
)
