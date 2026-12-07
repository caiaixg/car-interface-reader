#!/bin/bash
# 车机接口地址读取工具 (ADB 方式) - Linux/macOS 版
# 适用: Android 4.2.2 (掌讯SD8227)

echo "============================================"
echo "   车机接口地址读取工具 (ADB 方式)"
echo "   适用: Android 4.2.2 (掌讯SD8227)"
echo "============================================"
echo

# 检查 ADB
if ! command -v adb &> /dev/null; then
    echo "[错误] 未找到 ADB，请先安装 Android SDK Platform Tools"
    exit 1
fi

echo "[1/5] 检查设备连接..."
adb devices
echo

echo "[2/5] 读取 WiFi MAC 地址..."
echo "--------------------------------------------"
adb shell cat /sys/class/net/wlan0/address
echo

echo "[3/5] 读取蓝牙 MAC 地址..."
echo "--------------------------------------------"
adb shell settings get secure bluetooth_address
echo

echo "[4/5] 读取所有网络接口信息..."
echo "--------------------------------------------"
adb shell netcfg
echo
adb shell ifconfig
echo

echo "[5/5] 读取 WiFi 状态信息..."
echo "--------------------------------------------"
adb shell dumpsys wifi | grep -i "MAC\|address\|interface"
echo
adb shell ip addr
echo

echo "============================================"
echo "   读取完成"
echo "============================================"
