@echo off
setlocal
cd /d "%~dp0"
echo LILA - Primzwillinge auf der JVM
set "J=java.exe"
where java.exe >nul 2>nul
if errorlevel 1 if defined JAVA_HOME set "J=%JAVA_HOME%\bin\java.exe"
"%J%" -version
if errorlevel 1 goto fehler
echo JDK 21 oder neuer erforderlich. Bitte die oben angezeigte Version pruefen.
echo 1  10 Milliarden
echo 2  100 Milliarden
echo 3  1 Billion
echo 4  10 Billionen
echo 5  100 Billionen
choice /c 12345 /n /m "Bis zu welcher Grenze [1-5]? "
set "WAHL=%errorlevel%"
if %WAHL% LSS 1 goto fehler
if %WAHL% GTR 5 goto fehler
set /a E=9+WAHL
choice /c 48S /n /m "Rechenthreads [4,8,S fuer 16]? "
set "WAHL=%errorlevel%"
if %WAHL% EQU 1 set "T=4"
if %WAHL% EQU 2 set "T=8"
if %WAHL% EQU 3 set "T=16"
if %WAHL% LSS 1 goto fehler
if %WAHL% GTR 3 goto fehler
if not exist "out" mkdir "out"
"%J%" -m jdk.compiler/com.sun.tools.javac.Main -proc:none -encoding UTF-8 -d out src\Faltband.java src\FensterLabor.java src\Siebvergleich.java src\Zwillinge.java src\Zwillingsband.java
if errorlevel 1 goto fehler
echo Niedrige Prioritaet. PAUSE.cmd zum Unterbrechen. Zum Fortsetzen dieselbe Grenze waehlen.
start "" /b /low /wait "%J%" -Xmx256m -cp out Zwillinge %E% %T%
if errorlevel 1 goto fehler
pause
exit /b 0
:fehler
echo Abbruch. Bitte die Meldung oben aufheben.
pause
exit /b 1
