@echo off
setlocal
cd /d "%~dp0"
if not exist build\twin2000 mkdir build\twin2000
"%JAVA_HOME%\bin\javac.exe" -d build\twin2000 src\LilaTwinGenealogy.java src\LilaTwinFaltungen.java src\LilaTwinPeriodenWanderer.java src\LilaTwinTiefenExpedition.java src\LilaTwinExpedition2000.java
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx8g -cp build\twin2000 LilaTwinExpedition2000 %*
if errorlevel 1 goto fail
pause
exit /b 0
:fail
pause
exit /b 1
