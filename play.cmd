@echo off
cd /d "%~dp0"
set "build=%TEMP%\zuul-light-%RANDOM%"
mkdir "%build%" || exit /b 1
javac -encoding UTF-8 -d "%build%" src\cn\edu\whut\sept\zuul\*.java
if errorlevel 1 goto fail
java -cp "%build%" cn.edu.whut.sept.zuul.Lantern
if errorlevel 1 goto fail
exit /b 0
:fail
echo Please check Java 8 JDK and the assets folder.
pause
exit /b 1
