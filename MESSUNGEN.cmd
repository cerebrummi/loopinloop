@echo off
setlocal
cd /d "%~dp0" || exit /b 1
where git.exe >nul 2>nul
if errorlevel 1 if exist "%LOCALAPPDATA%\Atlassian\SourceTree\git_local\bin\git.exe" set "PATH=%LOCALAPPDATA%\Atlassian\SourceTree\git_local\bin;%PATH%"
git --version || goto failed
git lfs version || goto failed
git branch --show-current | findstr /x "lilalong" >nul
if errorlevel 1 goto failed
if not exist "messungen\" goto failed
git lfs install --local || goto failed
echo Bitte alle laufenden LILA-Messungen vorher beenden.
echo Der gesamte Inhalt von messungen wird zum Commit vorgemerkt.
echo Grosse Dateien werden auch im lokalen LFS-Speicher abgelegt.
echo Bitte freien Speicherplatz und GitHub-LFS-Kontingent pruefen.
powershell.exe -NoProfile -Command "$f=Get-ChildItem -LiteralPath '.\messungen' -Recurse -File -Force -ErrorAction Stop; $n=($f | Measure-Object Length -Sum).Sum; '{0} Dateien, {1:N2} GiB insgesamt' -f $f.Count,($n/1GB); if ($f | Where-Object Length -ge 2000000000) { Write-Host 'Datei ab 2 GB gefunden. Bitte vor dem Upload das Dateilimit pruefen.' }"
if errorlevel 1 goto failed
choice /c JN /m "Dateien lokal vormerken"
if errorlevel 2 exit /b 0
if errorlevel 1 goto stage
exit /b 0
:stage
git add -f -- messungen/ || goto failed
git diff --cached --stat -- messungen/ || goto failed
git lfs status || goto failed
echo In Sourcetree die Liste einschliesslich eventueller Loeschungen pruefen.
echo Dann Commit und Push auf lilalong ausfuehren. Noch nichts hochgeladen.
pause
exit /b 0
:failed
echo Abbruch. Git, Git LFS, Branch lilalong und Ordner messungen pruefen.
echo Bitte die Meldung oben aufheben. Kein automatischer Push.
pause
exit /b 1
