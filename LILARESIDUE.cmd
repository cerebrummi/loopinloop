@echo off
setlocal
cd /d "%~dp0"
set "rc=1"
if not defined JAVA_HOME goto finish
if not exist "%JAVA_HOME%\bin\javac.exe" goto finish
if not exist out-lilaresidue mkdir out-lilaresidue
"%JAVA_HOME%\bin\javac.exe" -d out-lilaresidue src\LilaDecimal.java src\LilaResidue.java src\LilaResidueTest.java
set "rc=%errorlevel%"
if not "%rc%"=="0" goto finish
"%JAVA_HOME%\bin\java.exe" -cp out-lilaresidue LilaResidueTest
set "rc=%errorlevel%"
:finish
echo Exit code: %rc%
pause
exit /b %rc%
