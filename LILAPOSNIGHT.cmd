@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME goto fail
if not exist messungen mkdir messungen
if not exist build\posnight mkdir build\posnight
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 -d build\posnight src\LilaPOSNight.java
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx24g -Djava.util.concurrent.ForkJoinPool.common.parallelism=16 -cp build\posnight LilaPOSNight 9699690
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx24g -Djava.util.concurrent.ForkJoinPool.common.parallelism=16 -cp build\posnight LilaPOSNight
set RC=%ERRORLEVEL%
echo Exit code %RC%
pause
exit /b %RC%
:fail
echo POS night laboratory failed.
pause
exit /b 1
