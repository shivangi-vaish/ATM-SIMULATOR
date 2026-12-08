@echo off
REM ============================================================
REM  ATM Simulator - compile and run WITHOUT Maven (Windows)
REM  Double-click this file, or type  .\run.bat  in a terminal.
REM ============================================================
cd /d "%~dp0"

if not exist lib\mysql-connector-j-*.jar (
    echo [ERROR] MySQL driver not found.
    echo Download mysql-connector-j-8.4.0.jar and put it inside the "lib" folder.
    pause
    exit /b 1
)

echo Compiling...
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -d out -cp "lib\*" src\com\atm\*.java src\com\atm\db\*.java src\com\atm\model\*.java src\com\atm\dao\*.java src\com\atm\service\*.java src\com\atm\util\*.java src\com\atm\ui\*.java
if errorlevel 1 (
    echo [ERROR] Compilation failed. See messages above.
    pause
    exit /b 1
)
copy /y src\db.properties out\ >nul

echo Starting ATM Simulator...
java -cp "out;lib\*" com.atm.Main
