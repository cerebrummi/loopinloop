@echo off
setlocal
cd /d "%~dp0"
if not exist build\twinfaltungen mkdir build\twinfaltungen
"%JAVA_HOME%\bin\javac.exe" -d build\twinfaltungen src\LilaTwinGenealogy.java src\LilaTwinFaltungen.java
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -cp build\twinfaltungen LilaTwinGenealogy
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -cp build\twinfaltungen LilaTwinFaltungen
if errorlevel 1 goto fail
pause
exit /b 0
:fail
pause
exit /b 1
