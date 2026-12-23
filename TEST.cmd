@echo off
setlocal
cd /d "%~dp0"
echo LILA - Vergleich der Primzahlsiebe
echo JDK 21 oder neuer erforderlich. Die Messungen laufen mit niedriger Prioritaet.
set "J=java.exe"
where java.exe >nul 2>nul
if errorlevel 1 if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "J=%JAVA_HOME%\bin\java.exe"
"%J%" -version
if errorlevel 1 goto fehler
if not exist "out" mkdir "out"
"%J%" -m jdk.compiler/com.sun.tools.javac.Main -proc:none -encoding UTF-8 -d out src\Faltband.java src\FensterLabor.java src\Vergleichssiebe.java src\Siebvergleich.java src\WindowsVergleich.java
if errorlevel 1 goto fehler
echo.
echo 1  Kurztest bis 100 Millionen
echo 2  Probe bis 1 Milliarde
echo 3  Standard bis 100 Milliarden
echo 4  Lang bis 1 Billion
choice /c 1234 /n /m "Profil [1-4]? "
if errorlevel 5 goto fehler
if errorlevel 1 set "PROFIL=kurz"
if errorlevel 2 set "PROFIL=probe"
if errorlevel 3 set "PROFIL=standard"
if errorlevel 4 set "PROFIL=lang"
choice /c 248S /n /m "Rechenthreads [2,4,8,S fuer 16]? "
if errorlevel 5 goto fehler
if errorlevel 1 set "T=2"
if errorlevel 2 set "T=4"
if errorlevel 3 set "T=8"
if errorlevel 4 set "T=16"
echo.
echo J = zusaetzlich primesieve 13.0 von GitHub herunterladen, SHA-256 pruefen und ausfuehren.
echo N = drei Java-Siebe, ohne Download.
choice /c JN /n /m "primesieve einbeziehen [J/N]? "
if errorlevel 3 goto fehler
if errorlevel 2 goto offline
start "" /b /low /wait "%J%" -Xmx128m -cp out WindowsVergleich %PROFIL% %T% mit-primesieve
goto fertig
:offline
start "" /b /low /wait "%J%" -Xmx128m -cp out Siebvergleich %PROFIL% %T%
:fertig
if errorlevel 1 goto fehler
pause
exit /b 0
:fehler
echo Test nicht abgeschlossen. Bitte die Meldung oben aufheben.
pause
exit /b 1
