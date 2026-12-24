@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME goto fail
if not exist messungen mkdir messungen
if not exist build\latisses mkdir build\latisses
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 -d build\latisses src\LilaLatisses.java src\LilaConversionBoard.java src\LilaConversionBoardLabor.java
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx4g -cp build\latisses LilaConversionBoardLabor
if errorlevel 1 goto fail
pause
exit /b 0
:fail
echo Conversion board laboratory failed. Check JAVA_HOME and diagnostics.
pause
exit /b 1
