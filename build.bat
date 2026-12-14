@echo off
REM Charge//Duel - rebuild target\charge-duel.jar (run this after changing the code)
cd /d "%~dp0"
where java >nul 2>nul || (echo [ERROR] Java not found. Please install JDK 17 or newer. & pause & exit /b 1)
echo Building Charge//Duel ... (the first build downloads Maven, please wait)
call mvnw.cmd -q package -DskipTests
if errorlevel 1 (echo [ERROR] Build failed. & pause & exit /b 1)
echo Done: target\charge-duel.jar
