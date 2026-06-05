@echo off
subst Z: /D >nul 2>&1
subst Z: "C:\Users\Thanos Baba\Desktop\app\Update1"
Z:
call gradlew clean
call gradlew assembleRelease
subst Z: /D
