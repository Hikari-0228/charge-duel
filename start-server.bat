@echo off
REM Charge//Duel - start the server.   Usage: start-server.bat [port]   (default port 5000)
cd /d "%~dp0"
if not exist target\charge-duel.jar (call build.bat || exit /b 1)
set PORT=%1
if "%PORT%"=="" set PORT=5000
echo.
echo  Other computers should enter one of these IPv4 addresses:
ipconfig | findstr /c:"IPv4"
echo.
echo  Starting server on port %PORT%. Close this window to stop the server.
echo.
java -jar target\charge-duel.jar server %PORT%
pause
