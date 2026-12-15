@echo off
REM Charge//Duel - build target\charge-duel.jar
REM   build.bat            always rebuild
REM   build.bat ifneeded   rebuild only when the jar is missing or the code is newer than the jar
cd /d "%~dp0"
where java >nul 2>nul || (echo [ERROR] Java not found. Please install JDK 17 or newer. & pause & exit /b 1)
if /i "%~1"=="ifneeded" (
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$j = Get-Item 'target\charge-duel.jar' -ErrorAction SilentlyContinue; if (-not $j) { exit 1 }; $n = Get-ChildItem 'src','pom.xml' -Recurse -File | Where-Object { $_.LastWriteTime -gt $j.LastWriteTime } | Select-Object -First 1; if ($n) { exit 1 } else { exit 0 }"
  if not errorlevel 1 exit /b 0
  echo Code changed since the last build, rebuilding ...
)
echo Building Charge//Duel ... (the first build downloads Maven, please wait)
call mvnw.cmd -q package -DskipTests
if errorlevel 1 (echo [ERROR] Build failed. & pause & exit /b 1)
echo Done: target\charge-duel.jar
exit /b 0
