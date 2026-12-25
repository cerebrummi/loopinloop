@echo off
setlocal
cd /d "%~dp0"
if not exist build\twinfaltungen mkdir build\twinfaltungen
"%JAVA_HOME%\bin\javac.exe" -d build\twinfaltungen src\LilaTwinGenealogy.java src\LilaTwinFaltungen.java src\LilaTwinFaltungenLabor.java
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx2g -cp build\twinfaltungen LilaTwinFaltungenLabor
if errorlevel 1 goto fail
pause
exit /b 0
:fail
pause
exit /b 1
