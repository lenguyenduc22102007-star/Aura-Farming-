@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

echo ========================================================
echo   ONE PIECE FARM - BUILD WINDOWS STANDALONE EXE (.exe)
echo ========================================================

REM --- 1. Tu dong tim JDK co jpackage.exe ---
set "JDK_BIN="
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\jpackage.exe" set "JDK_BIN=%JAVA_HOME%\bin"
)
if not defined JDK_BIN (
    for /d %%D in ("C:\Program Files\Java\jdk-*") do (
        if exist "%%~fD\bin\jpackage.exe" set "JDK_BIN=%%~fD\bin"
    )
)
if not defined JDK_BIN (
    where jpackage >nul 2>&1
    if !errorlevel! equ 0 (
        for /f "delims=" %%J in ('where jpackage') do set "JDK_BIN=%%~dpJ"
        if "!JDK_BIN:~-1!"=="\" set "JDK_BIN=!JDK_BIN:~0,-1!"
    )
)
if not defined JDK_BIN (
    echo [ERROR] Khong tim thay jpackage.exe! Hay cai JDK 26 va dat bien JAVA_HOME.
    pause
    exit /b 1
)

set "PATH_TO_FX=%~dp0lib\javafx\lib"
set "FX_BIN=%~dp0lib\javafx\bin"
if not exist "%PATH_TO_FX%" (
    echo [ERROR] Khong tim thay thu muc JavaFX tai: %PATH_TO_FX%
    pause
    exit /b 1
)

REM Kiem tra danh sach module JavaFX thuc te co trong lib\javafx\lib
set "FX_MODULES=javafx.controls,javafx.fxml"
if exist "%PATH_TO_FX%\javafx.media.jar" (
    set "FX_MODULES=%FX_MODULES%,javafx.media"
)
set "PKG_MODULES=%FX_MODULES%,java.logging,java.desktop,java.xml"

echo [INFO] JDK_BIN     = %JDK_BIN%
echo [INFO] PATH_TO_FX  = %PATH_TO_FX%
echo [INFO] PKG_MODULES = %PKG_MODULES%

REM --- BUOC 1: Xoa sach thu muc tam cu ---
echo.
echo [1/5] Dang don dep build_out, dist_jar, release...
if exist "build_out" rmdir /s /q "build_out"
if exist "dist_jar"  rmdir /s /q "dist_jar"
if exist "release"   rmdir /s /q "release"
mkdir "build_out"
mkdir "dist_jar"

REM --- BUOC 2: Bien dich toan bo file .java vao build_out ---
echo [2/5] Dang bien dich ma nguon Java...
powershell -NoProfile -Command "$files = Get-ChildItem -Recurse -Filter *.java | Where-Object { $_.FullName -notmatch '\\(out|build_out|dist_jar|release|lib|test)\\' } | Select-Object -ExpandProperty FullName; & '%JDK_BIN%\javac.exe' --release 21 --module-path '%PATH_TO_FX%' --add-modules '%FX_MODULES%' -encoding UTF-8 -d '%~dp0build_out' $files; exit $LASTEXITCODE"
if errorlevel 1 (
    echo [ERROR] Bien dich that bai!
    pause
    exit /b 1
)

REM --- BUOC 3: Copy toan bo tai nguyen (view/assets, fxml, css, level1.tmx...) vao build_out ---
echo [3/5] Dang copy tai nguyen (view/assets, FXML, CSS, TMX) vao build_out...
robocopy "%~dp0view" "%~dp0build_out\view" /E /XF *.java /NFL /NDL /NJH /NJS /NC /NS >nul

REM --- BUOC 4: Dong goi dist_jar\OnePieceFarm.jar voi Main-Class la Launcher ---
echo [4/5] Dang dong goi dist_jar\OnePieceFarm.jar...
"%JDK_BIN%\jar.exe" --create --file "%~dp0dist_jar\OnePieceFarm.jar" --main-class Launcher -C "%~dp0build_out" .
if errorlevel 1 (
    echo [ERROR] Dong goi JAR that bai!
    pause
    exit /b 1
)

REM --- BUOC 5: Dong goi app-image Windows (.exe) doc lap bang jpackage ---
echo [5/5] Dang chay jpackage xuat release\OnePieceFarm...
set "ICON_ARG="
if exist "%~dp0game_icon.ico" set "ICON_ARG=--icon "%~dp0game_icon.ico""

"%JDK_BIN%\jpackage.exe" --type app-image ^
  --name "OnePieceFarm" ^
  --app-version "1.0.0" ^
  --input "%~dp0dist_jar" ^
  --main-jar OnePieceFarm.jar ^
  --main-class Launcher ^
  --module-path "%PATH_TO_FX%" ^
  --add-modules "%PKG_MODULES%" ^
  %ICON_ARG% ^
  --dest "%~dp0release"

if errorlevel 1 (
    echo [ERROR] jpackage that bai!
    pause
    exit /b 1
)

REM Copy them cac DLL native cua JavaFX (prism_d3d, glass, javafx_font...) vao runtime\bin de chay doc lap tren moi may Windows
if exist "%FX_BIN%" (
    if exist "%~dp0release\OnePieceFarm\runtime\bin" (
        xcopy /Y /Q "%FX_BIN%\*.dll" "%~dp0release\OnePieceFarm\runtime\bin\" >nul
    )
)

REM Don thu muc tam sau khi dong goi xong de khong gay xung dot voi IDE Java Language Server
if exist "build_out" rmdir /s /q "build_out"
if exist "dist_jar"  rmdir /s /q "dist_jar"

echo.
echo ========================================================
echo   HOAN TAT! File chay game tai:
echo   %~dp0release\OnePieceFarm\OnePieceFarm.exe
echo ========================================================
endlocal
