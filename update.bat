@echo off
REM Charge//Duel - download the newest code from GitHub (git pull) and rebuild.
cd /d "%~dp0"
where git >nul 2>nul || (echo [ERROR] Git not found. Install Git, or download the ZIP from GitHub again. & pause & exit /b 1)
if not exist .git (echo [ERROR] This folder is not a git clone. Use "git clone https://github.com/Hikari-0228/charge-duel.git" or download the ZIP again. & pause & exit /b 1)
echo Downloading the newest code ...
git pull --ff-only
if errorlevel 1 (echo [ERROR] git pull failed. If you changed files yourself, commit or discard them first. & pause & exit /b 1)
call build.bat || exit /b 1
echo Updated. Now run start-local.bat (or start-server.bat / start-client.bat).
pause
