@echo off
setlocal
set "ROOT=%~dp0.."
set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
set "DEVICE=%~1"
if "%DEVICE%"=="" set "DEVICE=192.168.1.123:5555"
call "%ROOT%\gradlew.bat" -p "%ROOT%" :app:smartphone:assembleRelease --console=plain
if errorlevel 1 exit /b 1
"%ADB%" connect %DEVICE% >nul
"%ADB%" -s %DEVICE% install -r "%ROOT%\app\smartphone\build\outputs\apk\release\smartphone-release.apk"
