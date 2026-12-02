@echo off
setlocal
if not exist "app\libs\Ngoc_Rong_Offline_Yanii_v1.0.jar" (
    echo ERROR: Copy Ngoc_Rong_Offline_Yanii_v1.0.jar to app\libs\Ngoc_Rong_Offline_Yanii_v1.0.jar first.
    exit /b 1
)
if not defined ANDROID_HOME (
    if defined ANDROID_SDK_ROOT (
        set "ANDROID_HOME=%ANDROID_SDK_ROOT%"
    ) else if exist "%LOCALAPPDATA%\Android\Sdk" (
        set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
    ) else (
        echo ERROR: Android SDK not found. Set ANDROID_HOME or ANDROID_SDK_ROOT.
        exit /b 1
    )
)
call gradlew.bat :app:assembleMidletDebug
if errorlevel 1 exit /b 1
echo APK output: app\build\outputs\apk\midlet\debug\
endlocal
