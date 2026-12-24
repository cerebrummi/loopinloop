@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME goto fail
if not exist messungen mkdir messungen
if not exist build\genealogy mkdir build\genealogy
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 -d build\genealogy src\LilaHolesGenealogy.java
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx4g -cp build\genealogy LilaHolesGenealogy 31
if errorlevel 1 goto fail
"%JAVA_HOME%\bin\java.exe" -Xmx4g -cp build\genealogy LilaHolesGenealogy
if errorlevel 1 goto fail
pause
exit /b 0
:fail
echo Genealogy laboratory failed.
pause
exit /b 1
