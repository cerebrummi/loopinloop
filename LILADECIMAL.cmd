@echo off
setlocal
cd /d "%~dp0"
if not exist out-liladecimal mkdir out-liladecimal
javac -d out-liladecimal src\LilaDecimal.java src\LilaDecimalTest.java
set "rc=%errorlevel%"
if not "%rc%"=="0" goto finish
java -cp out-liladecimal LilaDecimalTest
set "rc=%errorlevel%"
:finish
echo.
echo Exit code: %rc%
pause
exit /b %rc%
