@echo off
echo ==================================================================
echo   COMPILING AND LAUNCHING DATA STRUCTURES TEST SUITE
echo ==================================================================
echo.

if not exist bin (
    mkdir bin
)

echo Compiling Java Source and Test Files...
javac -d bin src/model/*.java src/datastructures/*.java src/service/*.java src/server/*.java test/datastructures/*.java test/TestRunner.java

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Test Compilation failed!
    pause
    exit /b %ERRORLEVEL%
)

echo Compilation successful! Running Unit Tests...
echo.
java -cp bin test.TestRunner

pause
