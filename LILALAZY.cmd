@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME exit /b 1
if not exist build\lazy mkdir build\lazy
"%JAVA_HOME%\bin\javac.exe" -d build\lazy src\LilaLazy.java src\LilaLazyTest.java src\LilaLazyLabor.java
if errorlevel 1 goto failed
"%JAVA_HOME%\bin\java.exe" -Xmx2g -cp build\lazy LilaLazyTest
if errorlevel 1 goto failed
"%JAVA_HOME%\bin\java.exe" -Xmx2g -cp build\lazy LilaLazyLabor
if errorlevel 1 goto failed
pause
exit /b 0
:failed
set "RC=%ERRORLEVEL%"
pause
exit /b %RC%
