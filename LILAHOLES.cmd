@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME goto fail
if not exist messungen mkdir messungen
if not exist build\holes mkdir build\holes
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 -d build\holes src\LilaHolesLabor.java
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx4g -cp build\holes LilaHolesLabor 30030
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx4g -cp build\holes LilaHolesLabor
if errorlevel 1 goto fail
pause
exit /b 0
:fail
echo Holes laboratory failed. Check diagnostics.
pause
exit /b 1
