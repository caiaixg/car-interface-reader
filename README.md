# 车机接口读取器 (Car Interface Reader)

## 适用设备
- **掌讯 SD8227** 车机
- **Android 4.2.2** (API 17)

## 功能
读取车机的真实接口地址：
- ✅ WiFi MAC 地址（真实地址）
- ✅ WiFi IP 地址
- ✅ 蓝牙 MAC 地址（真实地址）
- ✅ 所有网络接口详情

## 为什么 Android 4.2.2 能读到真实地址？
- Android 6.0 开始：`WifiInfo.getMacAddress()` 返回固定地址 `02:00:00:00:00:00`
- Android 10 进一步限制：完全屏蔽 MAC 读取权限
- Android 4.2.2（你的车机）：无限制，直接读取真实 MAC

---

## 方案一：ADB 命令（推荐，无需编译）

### Windows
```bash
read_interfaces.bat
```

### Linux/macOS
```bash
chmod +x read_interfaces.sh
./read_interfaces.sh
```

### 手动 ADB 命令
```bash
# 1. 连接车机（开启 USB 调试）
adb devices

# 2. 读取 WiFi MAC（最直接的方法）
adb shell cat /sys/class/net/wlan0/address

# 3. 读取蓝牙 MAC
adb shell settings get secure bluetooth_address

# 4. 查看所有网络接口
adb shell netcfg
adb shell ifconfig

# 5. 详细 WiFi 信息
adb shell dumpsys wifi
adb shell ip addr
```

---

## 方案二：Android 应用（编译安装）

### 编译步骤

#### 方式 A：使用 Android Studio
1. 打开 Android Studio
2. File → Open → 选择 `CarInterfaceReader` 文件夹
3. 修改 `build.gradle` 设置 compileSdkVersion 17
4. Build → Build APK
5. 将生成的 APK 传到车机安装

#### 方式 B：使用命令行（无需 Android Studio）

需要安装 Android SDK 和 Gradle：

```bash
# 1. 进入项目目录
cd CarInterfaceReader

# 2. 生成 Gradle Wrapper（首次）
gradle wrapper --gradle-version 4.10.3

# 3. 编译 APK
./gradlew assembleDebug

# 4. 安装到车机
adb install app/build/outputs/apk/app-debug.apk
```

### 手动编译（最轻量）

如果你有 Android SDK 的 `aapt`、`dx`、`apkbuilder` 工具：

```bash
# 1. 编译资源
aapt package -f -M AndroidManifest.xml -S res -I $ANDROID_HOME/platforms/android-17/android.jar -F bin/resources.ap_

# 2. 编译 Java
javac -source 1.7 -target 1.7 -classpath $ANDROID_HOME/platforms/android-17/android.jar -d bin src/com/carreader/*.java

# 3. 生成 classes.dex
dx --dex --output=bin/classes.dex bin/com/carreader/*.class

# 4. 打包 APK
apkbuilder bin/CarInterfaceReader.apk -u -z bin/resources.ap_ -f bin/classes.dex

# 5. 签名（debug 签名即可）
zipalign -f 4 bin/CarInterfaceReader.apk bin/CarInterfaceReader-aligned.apk
apksigner sign --ks debug.keystore --ks-pass pass:android bin/CarInterfaceReader-aligned.apk

# 6. 安装
adb install bin/CarInterfaceReader-aligned.apk
```

---

## GitHub Actions 自动化构建

本项目已配置 CI/CD 流水线，代码推送到 GitHub 后自动执行：

- ✅ **代码构建** — Gradle 自动编译 Debug 和 Release APK
- ✅ **单元测试** — 运行所有单元测试
- ✅ **打包上传** — APK 作为 artifact 上传，可下载安装

### 工作流文件
`.github/workflows/build.yml`

### 触发方式
- 推送到 `master` / `main` 分支
- 创建 Pull Request
- 手动触发（workflow_dispatch）

### 查看构建状态
https://github.com/caiaixg/car-interface-reader/actions

### 下载 APK
构建完成后，在 Actions 页面点击对应 run → **Artifacts** → 下载 `app-debug-apk` 或 `app-release-apk`

---

## 文件结构

```
CarInterfaceReader/
├── .github/workflows/build.yml  # GitHub Actions CI/CD
├── README.md                    # 本文件
├── read_interfaces.bat          # Windows ADB 脚本
├── read_interfaces.sh           # Linux/macOS ADB 脚本
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml  # 应用清单
│       ├── java/com/carreader/
│       │   └── MainActivity.java # 主程序（读取所有接口）
│       └── res/
│           ├── layout/
│           │   └── activity_main.xml  # 界面布局
│           └── values/
│               └── strings.xml
```

---

## 输出示例

应用运行后显示：

```
========== 车机接口地址读取 ==========

【WiFi 接口】
真实 MAC 地址: A4:50:46:XX:XX:XX
WiFi IP 地址:  192.168.1.105

【蓝牙接口】
蓝牙 MAC 地址: A4:50:46:XX:XX:XX
蓝牙状态:     已开启

【所有网络接口】
接口: lo
  MAC: 00:00:00:00:00:00
  IP:  127.0.0.1

接口: wlan0
  MAC: A4:50:46:XX:XX:XX
  IP:  192.168.1.105

======================================
```

---

## 注意事项

1. **USB 调试**：连接车机前需在车机设置中开启 USB 调试
2. **驱动**：Windows 可能需要安装车机专用 USB 驱动
3. **权限**：Android 4.2.2 无需额外权限即可读取 MAC 地址
4. **蓝牙地址**：部分车机可能未启用蓝牙，返回"蓝牙不可用"
5. **WiFi 未连接**：如果车机未连接 WiFi，IP 可能显示为 0.0.0.0

---

## 常见问题

**Q: ADB 连接不上车机？**
A: 检查 USB 线是否支持数据传输，尝试换 USB 接口，安装车机厂商驱动。

**Q: 读到的 MAC 是 02:00:00:00:00:00？**
A: 说明你的车机系统实际上不是 Android 4.2.2，而是被厂商改过的版本。尝试 `/sys/class/net/` 路径。

**Q: 蓝牙 MAC 是 null？**
A: 车机的蓝牙模块可能未初始化，或厂家屏蔽了蓝牙接口。尝试重启车机。
