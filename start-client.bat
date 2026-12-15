@echo off
REM Charge//Duel - open one game window. Run it twice for two players on the same computer.
cd /d "%~dp0"
call build.bat ifneeded || exit /b 1
start "" javaw -jar target\charge-duel.jar
