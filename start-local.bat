@echo off
REM Charge//Duel - local test: start the server and two game windows on this computer.
cd /d "%~dp0"
call build.bat ifneeded || exit /b 1
start "Charge//Duel Server" java -jar target\charge-duel.jar server
REM wait 2 seconds for the server to start
timeout /t 2 /nobreak >nul
start "" javaw -jar target\charge-duel.jar
start "" javaw -jar target\charge-duel.jar
