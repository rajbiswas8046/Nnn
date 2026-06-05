@echo off
title KUXL X A4HX - APK Builder
color 0b

echo =======================================================
echo          KUXL X A4HX - APK Release Build Script
echo =======================================================
echo.

set "PROJECT_DIR=C:\Users\Thanos Baba\Desktop\app\Update1"

echo [1/3] Mapping virtual drive Z: to bypass NDK space-in-path errors...
C:
cd "%PROJECT_DIR%"
subst Z: /d >nul 2>&1
subst Z: "%PROJECT_DIR%"
Z:
cd \

echo.
echo [2/3] Cleaning previous build files...
call gradlew.bat clean

echo.
echo [3/3] Compiling new Release APK...
call gradlew.bat assembleRelease

echo.
echo Cleaning up virtual drive mapping...
C:
cd "%PROJECT_DIR%"
subst Z: /d >nul 2>&1

echo.
echo =======================================================
echo Build process finished! 
echo If successful, your signed APK is here:
echo %PROJECT_DIR%\app\build\outputs\apk\release\app-release.apk
echo =======================================================
pause
