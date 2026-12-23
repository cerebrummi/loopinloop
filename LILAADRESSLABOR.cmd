@echo off
setlocal
cd /d "%~dp0"
set "rc=1"
if not defined JAVA_HOME goto finish
if not exist "%JAVA_HOME%\bin\javac.exe" goto finish
if not exist out-lilaadresslabor mkdir out-lilaadresslabor
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 -d out-lilaadresslabor src\*.java
set "rc=%errorlevel%"
if not "%rc%"=="0" goto finish
"%JAVA_HOME%\bin\java.exe" -Xmx8g -cp out-lilaadresslabor LilaAdressLabor
set "rc=%errorlevel%"
:finish
echo Exit code: %rc%
pause
exit /b %rc%
