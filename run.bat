@echo off
REM run.bat — Run Remote Desktop App

IF NOT EXIST out (
    echo Not built yet. Building first...
    call build.bat
    IF ERRORLEVEL 1 EXIT /B 1
)

java -cp out remotedesktop.Main
