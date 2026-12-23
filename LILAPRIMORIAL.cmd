@echo off
setlocal
cd /d "%~dp0"
set "rc=1"
if not defined JAVA_HOME goto finish
if not exist "%JAVA_HOME%\bin\javac.exe" goto finish
if not exist "%JAVA_HOME%\bin\java.exe" goto finish
"%JAVA_HOME%\bin\java.exe" -version
if not exist out-lilaprimorial mkdir out-lilaprimorial
"%JAVA_HOME%\bin\javac.exe" -d out-lilaprimorial src\LilaDecimal.java src\LilaPrimorial.java src\LilaPrimorialTest.java
set "rc=%errorlevel%"
if not "%rc%"=="0" goto finish
"%JAVA_HOME%\bin\java.exe" -cp out-lilaprimorial LilaPrimorialTest
set "rc=%errorlevel%"
:finish
echo Exit code: %rc%
pause
exit /b %rc%
