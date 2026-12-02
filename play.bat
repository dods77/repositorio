@echo off
cd /d "%~dp0"
where javac >nul 2>&1
if errorlevel 1 goto missing
where java >nul 2>&1
if errorlevel 1 goto missing
if not exist out mkdir out
javac -d out src\main\java\game\*.java
if errorlevel 1 goto failed
xcopy /e /i /y src\main\resources\* out\ >nul
if errorlevel 1 goto failed
java -cp out game.Main
if errorlevel 1 goto failed
exit /b 0
:missing
echo A JDK 17 or newer is required. Install it and add it to PATH.
pause
exit /b 1
:failed
echo The game could not be compiled or started. See the message above.
pause
exit /b 1
