@echo off
setlocal
cd /d "%~dp0"
if not exist out-liladecimal mkdir out-liladecimal
javac -d out-liladecimal src\LilaDecimal.java src\LilaDecimalTest.java
if errorlevel 1 exit /b 1
java -cp out-liladecimal LilaDecimalTest
exit /b %errorlevel%
