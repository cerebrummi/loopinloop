@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME (
 echo JAVA_HOME is not set.
 pause
 exit /b 1
)
if not exist build\partner mkdir build\partner
"%JAVA_HOME%\bin\javac.exe" -d build\partner src\LilaDecimal.java src\LilaLatisses.java src\LilaModuloLabor.java src\LilaPartnerLabor.java
if errorlevel 1 goto failed
"%JAVA_HOME%\bin\java.exe" -Xmx2g -cp build\partner LilaPartnerLabor
if errorlevel 1 goto failed
pause
exit /b 0
:failed
set "RC=%ERRORLEVEL%"
echo FAILED with exit code %RC%
pause
exit /b %RC%
