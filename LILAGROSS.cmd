@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME goto fail
if not exist messungen mkdir messungen
if not exist build\latisses mkdir build\latisses
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 -d build\latisses src\LilaDecimal.java src\LilaLatisses.java src\LilaModuloLabor.java src\LilaGrossLabor.java
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx8g -cp build\latisses LilaGrossLabor test
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx8g -cp build\latisses LilaGrossLabor
if errorlevel 1 goto fail
pause
exit /b 0
:fail
echo Large laboratory failed. Check diagnostics.
pause
exit /b 1
