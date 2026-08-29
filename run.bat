@echo off
echo ==================================================================
echo   COMPILING AND LAUNCHING MINI HOSPITAL EMS (JAVA DS ENGINE)
echo ==================================================================
echo.

if not exist bin (
    mkdir bin
)

echo Compiling Java Source Files...
javac -d bin src/model/*.java src/datastructures/*.java src/service/*.java src/server/*.java src/Main.java

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compilation failed! Please check Java installation.
    pause
    exit /b %ERRORLEVEL%
)

echo Compilation successful! Launching Server & Command Center...
echo.
java -cp bin Main

pause
