@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME goto fail
if not exist messungen mkdir messungen
if not exist build\blox mkdir build\blox
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 -d build\blox src\LilaBloxLabor.java
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx4g -cp build\blox LilaBloxLabor
if errorlevel 1 goto fail
pause
exit /b 0
:fail
echo BLOX laboratory failed.
pause
exit /b 1
