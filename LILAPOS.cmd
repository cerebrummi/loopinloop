@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME goto fail
if not exist messungen mkdir messungen
if not exist build\pos mkdir build\pos
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 -d build\pos src\LilaPOSLabor.java
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx4g -cp build\pos LilaPOSLabor 31
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx4g -cp build\pos LilaPOSLabor
if errorlevel 1 goto fail
pause
exit /b 0
:fail
echo POS laboratory failed.
pause
exit /b 1
