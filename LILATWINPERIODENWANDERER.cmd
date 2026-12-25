@echo off
setlocal
cd /d "%~dp0"
if not exist build\twinwanderer mkdir build\twinwanderer
"%JAVA_HOME%\bin\javac.exe" -d build\twinwanderer src\LilaTwinFaltungen.java src\LilaTwinGenealogy.java src\LilaTwinPeriodenWanderer.java src\LilaTwinPeriodenWandererLabor.java
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx2g -cp build\twinwanderer LilaTwinPeriodenWandererLabor
if errorlevel 1 goto fail
pause
exit /b 0
:fail
pause
exit /b 1
