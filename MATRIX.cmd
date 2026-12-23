@echo off
setlocal
cd /d "%~dp0"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "PATH=%JAVA_HOME%\bin;%PATH%"
java -version
if errorlevel 1 goto failed
if not exist out mkdir out
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -proc:none -d out src\LilaLong.java src\LilaFenster.java src\LilaLongTest.java src\FensterLabor.java src\Faltband.java src\Siebvergleich.java src\Zwillinge.java src\Zwillingsband.java src\LilaCache.java src\LilaCacheTest.java src\RadTest.java src\PaarRad.java src\RadVergleich.java src\MatrixTest.java
if errorlevel 1 goto failed
java -Xmx128m -cp out LilaLongTest
if errorlevel 1 goto failed
java -Xmx128m -cp out LilaCacheTest
if errorlevel 1 goto failed
java -Xmx128m -cp out RadTest
if errorlevel 1 goto failed
java -Xmx512m -cp out MatrixTest
if errorlevel 1 goto failed
start "" /b /low /wait java -Xmx512m -cp out RadVergleich matrix
if errorlevel 1 goto failed
pause
exit /b 0
:failed
echo Fehler. Bitte die Meldung oben aufheben.
pause
exit /b 1
