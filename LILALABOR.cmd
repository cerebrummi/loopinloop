@echo off
setlocal
cd /d "%~dp0"
set "rc=1"
set "threads=%~1"
if not defined threads set "threads=17"
if not defined JAVA_HOME goto finish
if not exist "%JAVA_HOME%\bin\javac.exe" goto finish
if not exist out-lilalabor mkdir out-lilalabor
"%JAVA_HOME%\bin\javac.exe" -d out-lilalabor src\LilaLong.java src\LilaDecimal.java src\LilaPrimorial.java src\LilaLabor.java
set "rc=%errorlevel%"
if not "%rc%"=="0" goto finish
"%JAVA_HOME%\bin\java.exe" -cp out-lilalabor LilaLabor %threads%
set "rc=%errorlevel%"
:finish
echo Exit code: %rc%
pause
exit /b %rc%
