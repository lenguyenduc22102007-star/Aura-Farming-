@echo off
setlocal
cd /d "%~dp0"

if defined JAVA_HOME (
    set "JDK_BIN=%JAVA_HOME%\bin"
) else (
    for %%J in (javac.exe) do set "JDK_BIN=%%~dp$PATH:J"
)
if not exist "%JDK_BIN%\javac.exe" (
    echo JDK missing. Set JAVA_HOME to the JDK 26 folder and retry.
    exit /b 1
)
set "PATH=%JDK_BIN%;%~dp0lib\javafx\bin;%PATH%"
set "FX_LIB=%~dp0lib\javafx\lib"
set "OUT_DIR=%~dp0out\local"
"%JDK_BIN%\java.exe" --module-path "%FX_LIB%" --describe-module javafx.controls >nul
if errorlevel 1 (
    echo This JDK cannot load the bundled JavaFX. Use JDK 26.
    exit /b 1
)
if not exist "%OUT_DIR%" mkdir "%OUT_DIR%"
if errorlevel 1 exit /b 1

echo Compiling Java sources...
powershell -NoProfile -Command "$ErrorActionPreference='Stop'; $src = @(Get-ChildItem -LiteralPath Main.java,Launcher.java) + @(Get-ChildItem -LiteralPath controller,model,view,utils,exception,test -Recurse -Filter *.java -File); & (Join-Path $env:JDK_BIN 'javac.exe') --release 21 --module-path $env:FX_LIB --add-modules javafx.controls,javafx.fxml -encoding UTF-8 -d $env:OUT_DIR $src.FullName; exit $LASTEXITCODE"
if errorlevel 1 exit /b 1
robocopy "%~dp0view" "%OUT_DIR%\view" /E /XF *.java /NFL /NDL /NJH /NJS /NC /NS >nul
if errorlevel 8 exit /b 1

set "FX_ARGS=--add-modules javafx.controls,javafx.fxml --enable-native-access=javafx.graphics"
if /i "%~1"=="--test" goto tests
"%JDK_BIN%\java.exe" --module-path "%FX_LIB%" %FX_ARGS% -cp "%OUT_DIR%" Main
exit /b %errorlevel%

:tests
for %%T in (test.DemoControllerTest test.EnvironmentControllerTest test.FarmControllerTest test.GameManagerTest test.GameOverControllerTest test.PlayerControllerTest test.ShopControllerTest test.ToolStrategyTest test.FarmAnimalTest test.SaveRoundTripTest test.FishingJournalSaveTest test.FishingJournalTest test.ContinueFarmTest test.FarmSessionLifecycleTest test.IndoorClockTest test.BridgeBoatTest test.RetiredFarmTest) do (
    "%JDK_BIN%\java.exe" --module-path "%FX_LIB%" %FX_ARGS% -ea -cp "%OUT_DIR%" %%T
    if errorlevel 1 exit /b 1
)
exit /b 0
