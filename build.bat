@echo off
REM =============================================================================
REM build.bat – Compile and package the BlueJ AI Assistant extension (Windows)
REM
REM Prerequisites:
REM   - Java 17+ JDK  (javac must be on PATH)
REM   - bluej-extensions2.jar in the lib\ directory
REM
REM Usage:  build.bat
REM Output: dist\BlueJAIAssistant.jar
REM =============================================================================

setlocal

SET EXTENSIONS_JAR=lib\bluej-extensions2.jar
SET BLUEJ_LIB=D:\BlueJ\lib
SET JAVAFX_CP=%BLUEJ_LIB%\javafx-base-23.0.2-win.jar;%BLUEJ_LIB%\javafx-controls-23.0.2-win.jar;%BLUEJ_LIB%\javafx-graphics-23.0.2-win.jar
SET COMPILE_CP=%EXTENSIONS_JAR%;%JAVAFX_CP%

REM ---------------------------------------------------------------------------
REM 0. Verify javac is available
REM ---------------------------------------------------------------------------
where javac >nul 2>&1
IF ERRORLEVEL 1 (
    echo [ERROR] javac not found. Please install Java 17+ JDK and add it to PATH.
    exit /b 1
)
FOR /F "tokens=*" %%v IN ('javac -version 2^>^&1') DO echo [INFO] Using %%v

REM ---------------------------------------------------------------------------
REM 1. Verify BlueJ Extensions API jar
REM ---------------------------------------------------------------------------
IF NOT EXIST "%EXTENSIONS_JAR%" (
    echo [ERROR] %EXTENSIONS_JAR% not found.
    echo.
    echo   Copy it from your BlueJ installation:
    echo     C:\Program Files\BlueJ\lib\extensions2\bluej-extensions2.jar
    echo   to lib\bluej-extensions2.jar and re-run this script.
    exit /b 1
)

REM ---------------------------------------------------------------------------
REM 2. Prepare output directories
REM ---------------------------------------------------------------------------
echo [INFO] Cleaning previous build...
IF EXIST build\classes rmdir /s /q build\classes
IF EXIST dist          rmdir /s /q dist
mkdir build\classes
mkdir dist

REM ---------------------------------------------------------------------------
REM 3. Compile
REM ---------------------------------------------------------------------------
echo [INFO] Compiling sources...
javac --release 17 ^
  -cp "%COMPILE_CP%" ^
  -d build\classes ^
  src\extension\util\ConfigLoader.java ^
  src\extension\util\RateLimiter.java ^
  src\extension\ai\OpenRouterClient.java ^
  src\extension\ui\ResultDialog.java ^
  src\extension\ui\BaseAIDialog.java ^
  src\extension\ui\ExplainDialog.java ^
  src\extension\ui\GenerateMethodDialog.java ^
  src\extension\ui\GenerateJavaDocDialog.java ^
  src\extension\ui\GenerateClassDialog.java ^
  src\extension\ui\GenerateProjectDialog.java ^
  src\extension\BlueJAIAssistant.java

IF ERRORLEVEL 1 (
    echo [ERROR] Compilation failed.
    exit /b 1
)
echo [INFO] Compilation successful.

REM ---------------------------------------------------------------------------
REM 4. Service descriptor
REM ---------------------------------------------------------------------------
mkdir build\classes\META-INF\services
echo extension.BlueJAIAssistant> build\classes\META-INF\services\bluej.extensions2.Extension

REM ---------------------------------------------------------------------------
REM 5. Bundle config.properties
REM ---------------------------------------------------------------------------
copy config.properties build\classes\config.properties >nul

REM ---------------------------------------------------------------------------
REM 6. Write manifest (BlueJ uses Main-Class to find the extension entry point)
REM ---------------------------------------------------------------------------
echo Main-Class: extension.BlueJAIAssistant> build\manifest.txt

REM ---------------------------------------------------------------------------
REM 7. Package JAR
REM ---------------------------------------------------------------------------
echo [INFO] Packaging JAR...
jar cfm dist\BlueJAIAssistant.jar build\manifest.txt -C build\classes .

echo.
echo ============================================================
echo   Build complete!
echo   Output: dist\BlueJAIAssistant.jar
echo.
echo   Installation:
echo     1. Copy dist\BlueJAIAssistant.jar to:
echo          %%APPDATA%%\BlueJ\extensions2\
echo     2. Copy config.properties to the same directory
echo     3. Restart BlueJ
echo     4. Use menu: Tools ^> AI Assistant
echo ============================================================

endlocal
