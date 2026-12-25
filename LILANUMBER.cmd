@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME (
 echo JAVA_HOME is not set.
 pause
 exit /b 1
)
if not exist build\number mkdir build\number
"%JAVA_HOME%\bin\javac.exe" -d build\number src\LilaDecimal.java src\LilaLazy.java src\LilaNumberLabor.java
if errorlevel 1 goto failed
for %%F in (1 2 3) do (
 "%JAVA_HOME%\bin\java.exe" -Xmx2g -cp build\number LilaNumberLabor %%F
 if errorlevel 1 goto failed
)
echo PASS all three JVM runs
pause
exit /b 0
:failed
set "RC=%ERRORLEVEL%"
pause
exit /b %RC%
