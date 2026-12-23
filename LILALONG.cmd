@echo off
setlocal
cd /d "%~dp0"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "PATH=%JAVA_HOME%\bin;%PATH%"
if not exist out mkdir out
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -proc:none -d out src\LilaMessung.java src\LilaLong.java src\LilaFenster.java src\LilaLongTest.java src\FensterLabor.java src\Faltband.java src\Siebvergleich.java src\Zwillinge.java src\Zwillingsband.java
if errorlevel 1 goto failed
java -Xmx128m -cp out LilaLongTest
if errorlevel 1 goto failed
echo LILA prueft zehn getrennte Stichproben zwischen 10 hoch 19 und 10 hoch 20.
start "" /b /low /wait java -Xmx512m -cp out LilaMessung 8
if errorlevel 1 goto failed
pause
exit /b 0
:failed
echo Fehler. Bitte die Meldung oben aufheben.
pause
exit /b 1
