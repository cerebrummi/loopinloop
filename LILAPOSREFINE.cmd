@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME goto fail
if not exist messungen mkdir messungen
if not exist build\posrefine mkdir build\posrefine
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 -d build\posrefine src\LilaPOSRefine.java
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx8g -cp build\posrefine LilaPOSRefine
if errorlevel 1 goto fail
pause
exit /b 0
:fail
echo POS refinement failed.
pause
exit /b 1
