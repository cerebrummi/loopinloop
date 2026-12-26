@echo off
setlocal
cd /d "%~dp0"
if not exist build\twinmaximum mkdir build\twinmaximum
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 -d build\twinmaximum src\LilaTwinGenealogy.java src\LilaTwinFaltungen.java src\LilaTwinPeriodenWanderer.java src\LilaTwinTiefenExpedition.java src\LilaTwinExpedition2000.java src\LilaTwinMaximumLabor.java src\LilaTwinMaximumTest.java
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx8g -cp build\twinmaximum LilaTwinMaximumLabor %*
if errorlevel 1 goto fail
pause
exit /b 0
:fail
pause
exit /b 1
