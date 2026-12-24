@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME (
 echo JAVA_HOME is not set.
 pause
 exit /b 1
)
if not exist build mkdir build
"%JAVA_HOME%\bin\javac.exe" -d build src\LilaPOSAll.java
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx2g -Djava.util.concurrent.ForkJoinPool.common.parallelism=16 -cp build LilaPOSAll 2310
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx24g -Djava.util.concurrent.ForkJoinPool.common.parallelism=16 -cp build LilaPOSAll %*
if errorlevel 1 goto fail
echo Completed. Inspect messungen and Status.txt.
pause
exit /b 0
:fail
set "RC=%ERRORLEVEL%"
echo Failed with exit code %RC%.
pause
exit /b %RC%
