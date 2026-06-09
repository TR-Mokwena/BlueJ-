@echo off
REM =============================================================================
REM install.bat – Build and install the BlueJ AI Assistant in one step
REM =============================================================================

setlocal

SET BLUEJ_EXE=D:\BlueJ\BlueJ.exe
SET BLUEJ_EXT=D:\BlueJ\lib\extensions2
SET USER_EXT=%APPDATA%\BlueJ\extensions2

REM ---------------------------------------------------------------------------
REM 1. Build
REM ---------------------------------------------------------------------------
call build.bat
IF ERRORLEVEL 1 (
    echo [ERROR] Build failed. Installation aborted.
    pause
    exit /b 1
)

REM ---------------------------------------------------------------------------
REM 2. Install JAR to both locations
REM ---------------------------------------------------------------------------
echo [INFO] Installing extension...
IF NOT EXIST "%USER_EXT%" mkdir "%USER_EXT%"

copy /Y dist\BlueJAIAssistant.jar "%BLUEJ_EXT%\" >nul
copy /Y dist\BlueJAIAssistant.jar "%USER_EXT%\"  >nul
copy /Y config.properties         "%USER_EXT%\"  >nul
copy /Y config.properties         "%BLUEJ_EXT%\" >nul

echo [INFO] Installed to:
echo         %BLUEJ_EXT%\
echo         %USER_EXT%\

REM ---------------------------------------------------------------------------
REM 3. Launch BlueJ
REM ---------------------------------------------------------------------------
echo.
echo [INFO] Launching BlueJ...
start "" "%BLUEJ_EXE%"

echo.
echo ============================================================
echo   Done! Look for Tools ^> AI Assistant in BlueJ.
echo ============================================================
pause
endlocal
