# 唐辰L启动器 · iOS 版移植方案

## 一、先说结论

**iOS 上跑 Minecraft Java 版，技术上只有一条路：侧载一个自带 JVM 的 App。**

App Store 上永远不会有——苹果明确禁止下载并执行代码，也禁止 JIT。

| 硬性限制 | 后果 |
|---|---|
| 没有系统级 JVM | Java 版无法直接执行 |
| 禁止 JIT 编译 | 纯解释器执行，帧率个位数 |
| 沙盒禁止读取任意路径 | 不能像桌面那样管理 `.minecraft` 目录 |
| 上架审核禁止执行外部代码 | 无法作为正式 App 发布 |
| 需要 Apple 签名 | 每个 IPA 都必须是自签或企业签 |

**本次交付环境没有 macOS / Xcode / iOS SDK，无法编译出 IPA。**
以下是可以在有 Apple 工具链的机器上执行的完整步骤。

---

## 二、三条可行路线

### 路线 A：侧载 PojavLauncher iOS（唯一能真正玩）
| 项目 | 说明 |
|---|---|
| 基础工程 | [PojavLauncher iOS](https://github.com/PojavLauncherTeam/PojavLauncher_iOS)（GPLv3）|
| 能跑的原因 | 自带交叉编译的 OpenJDK mobile + GL4ES 桥接 |
| 关键前提 | **必须启用 JIT**（`get-task-allow` 调试权限），否则卡到不可用 |
| 安装方式 | AltStore / Sideloadly / TrollStore（仅限特定系统版本）|
| 有效期 | 免费 Apple ID 签名 7 天，开发者账号 1 年 |
| 合规 | GPLv3，二次分发必须开源 |

### 路线 B：串流（体验最好、最稳）
Windows 上跑我们的启动器（已支持 Forge/Fabric + 模组），
用 **Moonlight / Steam Link / Parsec** 串流到 iPhone。
- 模组、整合包 100% 兼容
- 延迟取决于局域网，5GHz Wi-Fi 下手柄手感可接受
- iPhone 端只需要装一个串流客户端

### 路线 C：云 Windows
租一台带 GPU 的云主机，装我们的 Windows 版，浏览器或客户端远程连。
不想折腾本地环境的人最省事，缺点是持续成本。

---

## 三、若要做真正的 iOS 版：完整步骤

### 环境要求
| 项目 | 要求 |
|---|---|
| 系统 | macOS 13+ （必须，Linux 无法编译 iOS）|
| 工具 | Xcode 15+、Command Line Tools |
| 账号 | Apple ID（免费即可自签，7 天有效期）|
| 设备 | 一台 iOS 14+ 的 iPhone/iPad |
| 存储 | 工程约 6 GB，含 JVM 与依赖 |

### 步骤

1. **准备工程**
   ```bash
   git clone --recursive https://github.com/PojavLauncherTeam/PojavLauncher_iOS
   cd PojavLauncher_iOS
   ```
   子模块包含 OpenJDK 构建产物、LWJGL 补丁、GL4ES——体积较大。

2. **改 Bundle ID 与签名**
   - Xcode → Target → Signing & Capabilities
   - Bundle Identifier 改成 `com.tangchen.launcher`
   - Team 选自己的 Apple ID
   - **必须勾选 `Allow JIT`**（工程里已有 entitlements，注意不要被清理）

3. **替换品牌资源**
   - `AppIcon.appiconset`：用我们的六边形图标（提供 1024 母版即可自动生成全套）
   - 启动图、关于页文案、默认主题色（`#3DDC84`）
   - 版本号 `CFBundleShortVersionString` = 1.0.0

4. **对齐功能裁剪**（与 Windows 版保持一致的产品语言）
   - 保留：版本管理、模组下载、Java 管理、控制布局（触摸）、离线登录
   - 去掉：鸿蒙 SVE 适配、Vulkan 驱动切换（iOS 无对应实现）

5. **构建与安装**
   ```bash
   xcodebuild -workspace PojavLauncher.xcworkspace \
     -scheme PojavLauncher \
     -configuration Release \
     -derivedDataPath build \
     CODE_SIGN_IDENTITY="Apple Development" \
     DEVELOPMENT_TEAM=<你的 Team ID> \
     -allowProvisioningUpdates
   ```
   产物在 `build/Build/Products/Release-iphoneos/PojavLauncher.app`，
   打包成 IPA：
   ```bash
   mkdir Payload && cp -r PojavLauncher.app Payload/
   zip -r TangChenL-iOS.ipa Payload
   ```

6. **安装到手机**
   - AltStore：手机装 AltStore，电脑装 AltServer，通过 Wi-Fi 推送 IPA
   - Sideloadly：数据线连电脑，拖入 IPA 输入 Apple ID 自签
   - 首次启动需要在「设置 → 通用 → VPN与设备管理」信任证书

7. **验证清单**
   - [ ] 图标与启动图正确显示
   - [ ] 能创建离线账户并进入游戏
   - [ ] 帧率在 30 FPS 以上（低于 15 说明 JIT 没开）
   - [ ] 模组下载能写入 `games/com.mojang/...`（沙盒路径）
   - [ ] 退出重进后设置保留

### 工作量与风险

| 阶段 | 预估 |
|---|---|
| 环境搭建 + 首次跑通 | 1–2 天 |
| 品牌替换 + 功能裁剪 | 2–3 天 |
| 触摸操作调优 | 3–5 天 |
| **合计** | **约 1–2 周**（熟悉 Xcode 的前提下）|

风险点：
1. **JIT 权限**：没有它帧率不可用，而它依赖签名方式
2. **7 天过期**：免费账号签名每次过期都要重装
3. **GPL 传染**：基于 PojavLauncher 分发必须开源，且要保留原作者署名
4. **系统版本限制**：部分 JIT 方案只在特定 iOS 版本可用

---

## 四、本控制台（已交付）能做什么

`index.html` 是一个 **PWA**，iOS Safari 打开后可「添加到主屏幕」，像 App 一样全屏运行：

| 能力 | 说明 |
|---|---|
| 版本浏览 | 拉取官方 manifest，显示最新正式版与 12 个历史版本 |
| 模组搜索 | Modrinth 公开接口，支持模组 / 资源包 / 光影 |
| 参数速查 | 基础 / 低配 / 多模组 / Forge 四套 JVM 参数 |
| 移植指南 | 三条路线的说明 |
| 离线可用 | Service Worker 缓存外壳，断网也能打开 |

**它不能启动游戏**——这是平台限制，不是功能裁剪。

### 怎么用
```bash
# 任意静态服务器，或直接用手机浏览器打开本目录
python3 -m http.server 8200
```
手机访问 `http://<电脑IP>:8200`，Safari 分享菜单 →「添加到主屏幕」。

> 注意：Service Worker 需要 HTTPS 或 localhost 才会激活。
> 部署到正式域名（配好 HTTPS）后离线缓存才会生效。

---

## 五、我能继续帮的部分

在没有 macOS 的环境里，我能产出：

- ✅ 全套品牌资源（1024 App Icon、启动图、色彩规范）
- ✅ 文案与界面设计（与桌面版同一套设计语言）
- ✅ 功能裁剪清单与验收标准
- ✅ 构建脚本与 IPA 打包脚本
- ❌ 无法编译、签名、真机验证（需要 Apple 工具链）

如果你有一台 Mac，把上面的步骤走一遍，我可以在每一步帮你排查报错。
