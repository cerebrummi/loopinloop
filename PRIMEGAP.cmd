@echo off
setlocal
cd /d "%~dp0"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "PATH=%JAVA_HOME%\bin;%PATH%"
java -version
if errorlevel 1 goto failed
if not exist out mkdir out
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -proc:none -d out src\LilaLong.java src\LilaFenster.java src\FensterLabor.java src\Faltband.java src\LilaCache.java src\PaarRad.java src\RadVergleich.java src\LilaPrimeGap.java src\PrimeGapTest.java src\PrimeGapLauf.java
if errorlevel 1 goto failed
java -Xmx512m -cp out PrimeGapTest
if errorlevel 1 goto failed
start "" /b /low /wait java -Xmx8g -cp out PrimeGapLauf
if errorlevel 1 goto failed
pause
exit /b 0
:failed
echo Fehler. Bitte die Meldung oben aufheben.
pause
exit /b 1
