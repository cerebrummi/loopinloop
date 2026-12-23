@echo off
setlocal
cd /d "%~dp0"
set "rc=1"
if not defined JAVA_HOME goto finish
if not exist "%JAVA_HOME%\bin\javac.exe" goto finish
if not exist out-lilatwingap mkdir out-lilatwingap
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 -d out-lilatwingap src\*.java
set "rc=%errorlevel%"
if not "%rc%"=="0" goto finish
"%JAVA_HOME%\bin\java.exe" -cp out-lilatwingap LilaTwinGapTest
set "rc=%errorlevel%"
:finish
echo Exit code: %rc%
pause
exit /b %rc%
