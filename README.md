# 小雅影视 (AList TV)

一个 Android TV 应用，用于浏览和播放 AList V3 媒体服务器（[小雅魔改版](https://github.com/monkey-wenjun/AListTvBox)）上的视频内容。支持遥控器操作。

## 功能

- 登录 AList 媒体服务器（默认地址 `http://192.168.1.90:5678/`，可在登录页修改）
- 浏览根目录分类（电影、电视剧、动漫、纪录片、综艺等）
- 进入子文件夹查看视频列表
- 全屏播放视频，支持 MP4 / MKV
- **自动加载同名字幕**（.srt / .ass / .ssa / .vtt）
- **播放进度保存与恢复**：每 10 秒自动保存，下次进入提示"继续播放"
- **退出登录**：首页顶栏入口
- 遥控器控制：方向键导航、确认键打开、返回键退出/上级、快进/快退 10 秒

## 技术栈

| 类别 | 选型 |
|------|------|
| 语言 | Kotlin 2.1.0 |
| UI | Jetpack Compose for TV (tv-material3 1.0.0) |
| 播放器 | Media3 ExoPlayer 1.5.1 |
| 网络 | Retrofit 2.11 + OkHttp 4.12 |
| 序列化 | Kotlinx Serialization |
| DI | Hilt 2.52 |
| 存储 | DataStore Preferences |
| 图片 | Coil 3 |

最低支持 Android 11 (API 30)，编译目标 API 35。

## 项目结构

```
app/src/main/java/com/xiaoya/alisttv/
├── AListApp.kt              # Application
├── MainActivity.kt          # 单 Activity
├── di/                      # Hilt 模块
├── data/
│   ├── api/AListApi.kt      # Retrofit 接口
│   ├── api/AuthInterceptor  # JWT 拦截器
│   ├── model/               # 数据模型
│   ├── repository/          # 仓库层
│   └── local/TokenStorage   # Token 持久化
├── ui/
│   ├── theme/               # 主题
│   ├── navigation/          # 导航图
│   ├── login/               # 登录
│   ├── home/                # 首页
│   ├── browse/              # 浏览
│   └── player/              # 播放器
└── util/                    # 工具
```

## 构建

### 准备

#### 方案 A：命令行手动构建（无 Android Studio）

**1. 安装 JDK 17**

```bash
# Debian/Ubuntu
sudo apt update && sudo apt install -y openjdk-17-jdk-headless

# macOS
brew install openjdk@17

# 或者手动下载 Temurin 17：
# https://adoptium.net/temurin/releases/?version=17
```

**2. 下载 Android SDK 命令行工具**

```bash
mkdir -p ~/android-sdk/cmdline-tools
cd ~/android-sdk/cmdline-tools
# Linux
curl -L -o cmdline-tools.zip https://dl.google.com/android/repository/commandlinetools-linux-13114758_latest.zip
# macOS: 把上面的 linux 换成 mac

unzip cmdline-tools.zip
mv cmdline-tools latest
rm cmdline-tools.zip
```

**3. 安装 SDK 平台和构建工具**

```bash
export JAVA_HOME=/path/to/jdk-17           # 替换为实际路径
export ANDROID_HOME=$HOME/android-sdk
export PATH=$JAVA_HOME/bin:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH

yes | sdkmanager --licenses
sdkmanager "platforms;android-35" "build-tools;35.0.0" "platform-tools"
```

**4. 配置 local.properties**

```bash
echo "sdk.dir=$ANDROID_HOME" > local.properties
```

**5. 构建 APK**

```bash
cd /path/to/project
./gradlew :app:assembleDebug
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

**6. 安装到 TV 设备**

```bash
adb connect <TV_IP>:5555
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## 模拟器

无 Android TV 硬件时，可以用命令行模拟器在 Linux/macOS 上跑出真实 TV 体验。

### 1. 装模拟器和系统镜像

需要 CPU 支持硬件虚拟化（Intel VT-x / AMD-V）和可访问的 `/dev/kvm`。

```bash
export JAVA_HOME="$HOME/.local/jdk"
export ANDROID_HOME="$HOME/.local/android-sdk"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"

# 接受许可
yes | sdkmanager --licenses

# 装模拟器和 Android TV 系统镜像（API 30 与项目 minSdk 一致）
sdkmanager "emulator" "system-images;android-30;android-tv;x86"
```

> macOS 把 `x86` 改成 `x86_64`（Apple Silicon 走 arm64 镜像，但 Android TV 没有 arm64 镜像，需 Rosetta）。

### 2. 创建 AVD

```bash
echo "no" | avdmanager create avd \
  --name tv_avd \
  --package "system-images;android-30;android-tv;x86" \
  --device "tv_1080p" \
  --force
```

### 3. 启动模拟器

**无窗口模式（适合无显示器服务器）**：

```bash
emulator -avd tv_avd \
  -no-window \
  -no-audio \
  -no-snapshot \
  -no-boot-anim \
  -gpu swiftshader_indirect \
  -accel auto \
  -netdelay none \
  -netspeed full
```

**带窗口模式（桌面环境）**：去掉 `-no-window`，会弹出 1920×1080 窗口。

**首次启动需 1-3 分钟**。完成后检查：

```bash
adb start-server
adb devices                 # 应看到 emulator-5554
adb -s emulator-5554 shell getprop sys.boot_completed   # 输出 1 表示完成
```

### 4. 安装并启动 App

```bash
adb -s emulator-5554 install -r app/build/outputs/apk/debug/app-debug.apk
adb -s emulator-5554 shell am start -n com.xiaoya.alisttv/.MainActivity
```

### 5. 常用调试命令

```bash
# 截图当前画面（PNG 输出到 stdout）
adb -s emulator-5554 exec-out screencap -p > screen.png

# 实时日志（只看本 app）
adb -s emulator-5554 logcat --pid=$(adb -s emulator-5554 shell pidof com.xiaoya.alisttv)

# 模拟遥控器按键
adb -s emulator-5554 shell input keyevent KEYCODE_DPAD_UP      # 方向上
adb -s emulator-5554 shell input keyevent KEYCODE_DPAD_DOWN    # 方向下
adb -s emulator-5554 shell input keyevent KEYCODE_DPAD_LEFT    # 方向左
adb -s emulator-5554 shell input keyevent KEYCODE_DPAD_RIGHT   # 方向右
adb -s emulator-5554 shell input keyevent KEYCODE_DPAD_CENTER  # 确认
adb -s emulator-5554 shell input keyevent KEYCODE_BACK         # 返回

# 输入文字
adb -s emulator-5554 shell input text "username"

# 关闭模拟器
adb -s emulator-5554 emu kill
```

### 6. 改完代码一键重装

```bash
cd /home/wz/source/android
export PATH=$JAVA_HOME/bin:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$HOME/.local/gradle/gradle-8.10.2/bin:$PATH
gradle :app:installDebug    # 自动 build + install 到运行中的模拟器
```

### 7. 常见问题

| 现象 | 原因 | 解决 |
|------|------|------|
| `KVM is not available` | CPU 不支持虚拟化或 `/dev/kvm` 不可读 | `ls -la /dev/kvm`；BIOS 开启 VT-x；用户加入 `kvm` 组 |
| 启动后无网络 | 模拟器默认网络配置异常 | 加 `-dns-server 8.8.8.8` |
| 画面卡顿 | 软件渲染慢 | `-gpu swiftshader_indirect`（无显卡）或 `-gpu host`（有显卡） |
| `adb` 找不到设备 | adb server 没起 | `adb start-server` |

## 使用说明

1. 启动 App，输入服务器地址（默认 `http://192.168.1.90:5678`）和账号密码
2. 登录成功后进入首页，显示根目录的所有分类
3. 使用方向键浏览，按确认键进入文件夹
4. 在视频列表上按确认键开始播放
5. 播放时按任意键显示/隐藏控制栏
6. 播放控制：方向键左右切按钮，确认键触发，播放/暂停按钮居中

## API 端点

应用通过以下 AList V3 REST API 与服务器通信：

| 端点 | 说明 |
|------|------|
| `POST /api/auth/login` | 登录 |
| `GET /api/me` | 当前用户信息 |
| `POST /api/fs/list` | 目录列表 |
| `POST /api/fs/get` | 文件详情（含播放地址） |

认证方式：`Authorization: <token>` header（无 Bearer 前缀）。

## 已知限制

- 字幕自动加载仅依赖 `FileDetail.related` 字段中与视频同主名的文件，目录外的字幕不会自动发现
- 进度仅在单设备本地存储（DataStore），不同设备不共享

## 许可

仅供学习和个人使用。
