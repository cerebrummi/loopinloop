@echo off
setlocal
cd /d "%~dp0"
set "rc=1"
if not defined JAVA_HOME goto finish
if not exist "%JAVA_HOME%\bin\javac.exe" goto finish
if not exist out-liladau mkdir out-liladau
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 -d out-liladau src\*.java
set "rc=%errorlevel%"
if not "%rc%"=="0" goto finish
"%JAVA_HOME%\bin\java.exe" -Xmx8g -cp out-liladau LilaDauerLabor test
set "rc=%errorlevel%"
if not "%rc%"=="0" goto finish
choice /C JN /M "Short test passed. Start overnight run"
if errorlevel 2 goto finish
"%JAVA_HOME%\bin\java.exe" -Xmx8g -cp out-liladau LilaDauerLabor
set "rc=%errorlevel%"
:finish
echo Exit code: %rc%
pause
exit /b %rc%
