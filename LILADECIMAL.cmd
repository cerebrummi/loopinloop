@echo off
setlocal
cd /d "%~dp0"
set "rc=1"
if not defined JAVA_HOME (
  echo ERROR: JAVA_HOME is not defined.
  goto finish
)
if not exist "%JAVA_HOME%\bin\javac.exe" (
  echo ERROR: javac.exe not found under JAVA_HOME.
  goto finish
)
if not exist "%JAVA_HOME%\bin\java.exe" (
  echo ERROR: java.exe not found under JAVA_HOME.
  goto finish
)
echo JAVA_HOME=%JAVA_HOME%
"%JAVA_HOME%\bin\java.exe" -version
if not exist out-liladecimal mkdir out-liladecimal
"%JAVA_HOME%\bin\javac.exe" -d out-liladecimal src\LilaDecimal.java src\LilaDecimalTest.java
set "rc=%errorlevel%"
if not "%rc%"=="0" goto finish
"%JAVA_HOME%\bin\java.exe" -cp out-liladecimal LilaDecimalTest
set "rc=%errorlevel%"
:finish
echo.
echo Exit code: %rc%
pause
exit /b %rc%
