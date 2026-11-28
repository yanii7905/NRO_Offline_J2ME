@echo off
setlocal
if not exist "app\libs\Ngoc_Rong_Offline_Yanii_v1.0.jar" (
    echo ERROR: Copy Ngoc_Rong_Offline_Yanii_v1.0.jar to app\libs\Ngoc_Rong_Offline_Yanii_v1.0.jar first.
    exit /b 1
)
call gradlew.bat :app:assembleMidletDebug
if errorlevel 1 exit /b 1
echo APK output: app\build\outputs\apk\midlet\debug\
endlocal
