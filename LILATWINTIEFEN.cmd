@echo off
setlocal
cd /d "%~dp0"
if not exist build\twintiefen mkdir build\twintiefen
"%JAVA_HOME%\bin\javac.exe" -d build\twintiefen src\LilaTwinGenealogy.java src\LilaTwinFaltungen.java src\LilaTwinPeriodenWanderer.java src\LilaTwinTiefenLabor.java
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx2g -cp build\twintiefen LilaTwinTiefenLabor
if errorlevel 1 goto fail
pause
exit /b 0
:fail
pause
exit /b 1
