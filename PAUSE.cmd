@echo off
cd /d "%~dp0"
if not exist messungen mkdir messungen
echo Pause>messungen\PAUSE
echo Pausensignal gesendet. Bitte das Ende im Testfenster abwarten.
echo Fortsetzen mit TEST.cmd und derselben Auswahl.
pause
