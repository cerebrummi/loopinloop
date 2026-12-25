@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME (
  echo JAVA_HOME is not set.
  pause
  exit /b 1
)
if not exist build\hybrid mkdir build\hybrid
"%JAVA_HOME%\bin\javac.exe" -d build\hybrid src\LilaDecimal.java src\LilaLatisses.java src\LilaHybrid.java src\LilaHybridTest.java src\LilaHybridLabor.java
if errorlevel 1 goto failed
"%JAVA_HOME%\bin\java.exe" -Xmx2g -cp build\hybrid LilaHybridTest
if errorlevel 1 goto failed
"%JAVA_HOME%\bin\java.exe" -Xmx2g -cp build\hybrid LilaHybridLabor
if errorlevel 1 goto failed
pause
exit /b 0
:failed
set "RC=%ERRORLEVEL%"
echo FAILED with exit code %RC%
pause
exit /b %RC%
