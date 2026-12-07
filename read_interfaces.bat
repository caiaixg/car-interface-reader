@echo off
chcp 65001 >nul
echo ============================================
echo    车机接口地址读取工具 (ADB 方式)
echo    适用: Android 4.2.2 (掌讯SD8227)
echo ============================================
echo.

REM 检查 ADB 是否可用
adb version >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到 ADB，请先安装 Android SDK Platform Tools
    echo 下载地址: https://developer.android.com/studio/releases/platform-tools
    pause
    exit /b 1
)

echo [1/4] 检查设备连接...
adb devices
echo.

echo [2/4] 读取 WiFi MAC 地址...
echo --------------------------------------------
adb shell cat /sys/class/net/wlan0/address
echo.

echo [3/4] 读取蓝牙 MAC 地址...
echo --------------------------------------------
adb shell settings get secure bluetooth_address
echo.

echo [4/4] 读取所有网络接口信息...
echo --------------------------------------------
adb shell netcfg
echo.
adb shell ifconfig
echo.

echo [5/5] 读取 WiFi 状态信息...
echo --------------------------------------------
adb shell dumpsys wifi | findstr "MAC\|address\|interface"
echo.
adb shell ip addr
echo.

echo ============================================
echo    读取完成
echo ============================================
pause
