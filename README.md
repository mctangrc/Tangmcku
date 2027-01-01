# 唐辰L启动器（TangChenL Launcher）

一个在 **Android / Windows** 上运行 Minecraft Java 版的启动器，支持版本管理、Forge / Fabric / Quilt 等加载器、模组下载、Java 运行时管理与启动参数配置。界面与文档均为中文，免费、无广告。

> 大体积安装包统一放在 **Releases**，仓库只保留源码、脚本和文档。  
> 当前 Release：**[v1.3.4.8](https://github.com/mctangrc/Tangmcku/releases/tag/v1.3.4.8)**（Android 完整版 1.3.4.8 / Windows 1.0.0）。

## 下载

### Android

| 产物 | 说明 |
|---|---|
| `TangChenL-Android-1.3.4.8-full.apk` | 完整版，约 162 MB，内置全部 Java 运行时，支持 1.0–最新版 |
| `TangChenL-Android-1.3.4.8-slim.apk` | 瘦身版，约 86 MB，内置 Java 8，可玩 1.16 及更早 |
| `TangChenL-Android-1.3.4.8-jre17.zip` | Java 17 运行时，供瘦身版补装，支持 1.17–1.20.x |
| `TangChenL-Android-1.3.4.8-jre21.zip` | Java 21 运行时，供瘦身版补装，支持 1.20.5–1.21.x |
| `TangChenL-Android-1.3.4.8-jre25.zip` | Java 25 运行时 |
| `TangChenL-Android-Installer-1.2.apk` | 安装器（约 65 KB），联网下载完整版后调起系统安装 |

运行时补装：解压运行包得到 `app_runtime/`，放到手机 `/sdcard/FCL/runtime/`，再在 App「运行环境」里点安装。详见 [Android 说明](TangChenL/Android/安装说明.txt)、[瘦身版说明](TangChenL/Android/瘦身版说明.md)、[安装器说明](TangChenL/Android/安装器说明.md)。

### Windows

| 产物 | 说明 |
|---|---|
| `TangChenL-Windows-Setup-1.0.0-x64.exe` | 64 位安装版，向导式安装，带卸载器 |
| `TangChenL-Windows-Setup-1.0.0-x86.exe` | 32 位安装版 |
| `TangChenL-Windows-Portable-1.0.0-x64.zip` | 64 位便携版，自带 JRE |
| `TangChenL-Windows-Portable-1.0.0-x86.zip` | 32 位便携版，自带 JRE |
| `TangChenL-x64.exe` / `TangChenL-x86.exe` | 小型绿色引导器，需系统安装 JRE 17+ |

### iOS

`TangChenL-iOS-PWA.zip` 是 iOS 端 PWA 源码，Safari「添加到主屏幕」即可离线查看版本、模组和 JVM 参数；**受 iOS 限制，不能启动 Minecraft Java 版**。详见 [iOS 移植方案](TangChenL/iOS/iOS移植方案.md)。

## 目录结构

```
TangChenL/
├── Android/    Android 安装、瘦身版、安装器说明（Android 包为 FCL/Pojav 内核改 smali 重打包，无 Gradle 工程）
├── Windows/    Java 17 + Swing 源码（src/）、C 引导器与 NSIS 安装脚本（exe-src/）、构建脚本
├── iOS/        PWA 源码（index.html / manifest.webmanifest / sw.js）
└── site/       官网源码与部署指南（不包含 download/ 大文件）
```

## 从源码构建

- Android：当前仓库只含说明与发布包；APK 基于 FCL/Pojav 内核改 smali 后，用 aapt2 + d8 + zipalign + apksigner 手工打包，没有 Gradle 工程。
- Windows：需要 JDK 17+。Windows 下运行 `build.bat`，或执行：
  ```bash
  javac -encoding UTF-8 -d build/classes $(find src -name "*.java")
  jar cfe build/TangChenL-Windows.jar com.tangchen.launcher.Main -C build/classes .
  ```
- iOS：PWA 为静态文件，可直接用 `python3 -m http.server` 预览。

## 当前状态与已知限制

- Android 主版本 1.3.4.8；另有 1.6.4 测试包未纳入本仓库。**瘦身版未在真机验证**；仓库中的启动日志仍记录过 `NullPointerException`、`Choreographer` 线程 Looper 和 `currentDisplayMetrics` 初始化报错，Android 启动链路稳定性尚未完整验证。
- Windows 1.0.0：原版 / Fabric / Quilt / Forge 启动与安装已接入，**NeoForge 安装未接入**；仅支持离线登录；资源全量下载未完成端到端验证。`SPEC.md` 中部分限制为早期描述，以 `README.md` 为准。
- iOS 仅提供 PWA 控制台，无法在 iPhone 上原生启动游戏；真正运行需另行走 PojavLauncher iOS + 自签 JIT 路线。
- 官网按钮目前仍使用 `download/` 相对路径，上 GitHub Pages 前需按 [部署指南](TangChenL/site/部署指南.md) 改为 Releases 绝对地址。
