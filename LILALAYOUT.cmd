@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME (
 echo JAVA_HOME is not set.
 pause
 exit /b 1
)
if not exist build\layout mkdir build\layout
"%JAVA_HOME%\bin\javac.exe" -d build\layout src\LilaLazy.java src\LilaLayoutLabor.java
if errorlevel 1 goto failed
"%JAVA_HOME%\bin\java.exe" -Xmx2g -cp build\layout LilaLayoutLabor
if errorlevel 1 goto failed
pause
exit /b 0
:failed
set "RC=%ERRORLEVEL%"
pause
exit /b %RC%
