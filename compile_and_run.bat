@echo off
echo Compiling Java files for package 'com.game.clicker'...
javac -d . -sourcepath src -Xlint:unchecked src/com/game/clicker/ClickerAI.java

REM
if errorlevel 1 (
    echo Compilation failed. Please check the errors above.
    pause
    exit /b
)

echo Compilation finished successfully.
echo.
echo Running the application...
java com.game.clicker.ClickerAI

echo.
echo Application finished.