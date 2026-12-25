@echo off
setlocal
cd /d "%~dp0"
if not exist build\twinexpedition mkdir build\twinexpedition
"%JAVA_HOME%\bin\javac.exe" -d build\twinexpedition src\LilaTwinGenealogy.java src\LilaTwinFaltungen.java src\LilaTwinPeriodenWanderer.java src\LilaTwinTiefenExpedition.java
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx2g -cp build\twinexpedition LilaTwinTiefenExpedition
if errorlevel 1 goto fail
pause
exit /b 0
:fail
pause
exit /b 1
