@echo off
REM Charge//Duel - open one game window. Run it twice for two players on the same computer.
cd /d "%~dp0"
if not exist target\charge-duel.jar (call build.bat || exit /b 1)
start "" javaw -jar target\charge-duel.jar
