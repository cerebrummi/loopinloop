@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -proc:none -d out src\LilaLong.java src\LilaFenster.java src\LilaLongTest.java src\FensterLabor.java src\Faltband.java src\Siebvergleich.java src\Zwillinge.java src\Zwillingsband.java
if errorlevel 1 goto failed
java -Xmx128m -cp out LilaLongTest
if errorlevel 1 goto failed
echo Pruefe die letzten 100000 Zahlen bis 10 hoch 20. Bitte warten.
start "" /b /low /wait java -Xmx128m -cp out LilaFenster 99999999999999900001 100000
if errorlevel 1 goto failed
pause
exit /b 0
:failed
echo Fehler. Bitte die Meldung oben aufheben.
pause
exit /b 1
