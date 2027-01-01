# 唐辰L启动器 · Windows 桌面版 功能规划

> 目标：把安卓版的自研启动框架搬到桌面，去掉移动端专属能力，补齐 PCL2 用户习以为常的那一批功能。
> 文档状态：v0.1 预览版骨架（界面可运行，核心待接入）

---

## 一、从安卓版移除的功能

桌面环境不需要这些，留着只会增加维护成本与理解负担。

| 原功能 | 为什么移除 |
|---|---|
| 触屏控制布局编辑器（网格画布 / 拖动摆位 / 千分比坐标） | 桌面用键鼠，输入法由系统与游戏本体处理 |
| 虚拟按键悬浮窗、手柄映射 | 同上，无触摸输入场景 |
| 游戏内悬浮菜单（MenuView） | 桌面切窗口即可，不需要覆盖层 |
| 鸿蒙 SVE 适配（`-XX:UseSVE=0`） | 仅麒麟 + 鸿蒙的 JVM 检测异常，Windows 无此问题 |
| 渲染器切换（GL4ES / Zink / VirGL / Vulkan 驱动插件） | 桌面直接走系统 OpenGL/Vulkan + LWJGL natives |
| 渲染分辨率缩放（40%–100%） | 由游戏内选项与显卡驱动控制 |
| 后台保活 / 前台服务 / 电池优化白名单 | Android 生命周期概念，桌面无对应 |
| 屏幕方向 / 沉浸模式 / 状态栏适配 | 桌面为可缩放窗口 |
| MioLibPatcher / MioLaunchWrapper 注入 | 安卓侧用于打补丁与包装启动，桌面直接进程调用 |
| APK 打包与签名链 | 桌面分发为 JAR / EXE |

**保留并重做**：版本管理、模组与整合包下载、账户登录、启动参数、主题（深/浅）。

---

## 二、新增功能（对齐 PCL2）

状态说明：`✅ 已实现` / `🟡 骨架已就位` / `⬜ 规划中`

### 1. 版本与安装
| 功能 | 说明 | 状态 |
|---|---|---|
| 扫描本地版本 | 读 `versions/*/*.json`，识别原版与加载器 | ✅ |
| 加载器识别 | Forge / NeoForge / Fabric / Quilt / LiteLoader / OptiFine | ✅ |
| 版本详情页 | 显示 libraries、主类、资源索引、Java 要求 | ⬜ |
| 安装原版 | 官方 manifest 拉取 JSON + 客户端核心 | ✅ |
| 安装 Fabric/Quilt | 官方 meta 接口 + profile JSON | ✅ |
| 安装 Forge | 调用官方 installer 无界面安装，带 3 次重试 | ✅ |
| 安装 NeoForge | 尚未接入 | ⬜ |
| 版本复制 / 重命名 / 删除 | 已实现删除与目录跳转 | 🟡 |
| 版本隔离 | 每个版本独立 `mods`/`saves`/`config` 开关 | ⬜ |
| 版本修复 | 校验缺失库文件并补齐 | ⬜ |

### 2. 下载中心
| 功能 | 说明 | 状态 |
|---|---|---|
| 分类入口 | 模组 / 资源包 / 光影 / 整合包 | ✅ |
| CurseForge 源 | 搜索、分页、版本筛选 | ⬜ |
| Modrinth 源 | 公开 API 搜索，无需密钥 | ✅ |
| 整合包一键安装 | 解析 manifest，落地 mods/config/存档 | ⬜ |
| 下载队列 | 断点续传、SHA-1 校验、失败重试 | 🟡 |
| 依赖自动解析 | Mod 前置依赖递归拉取 | ⬜ |
| 下载源镜像 | 官方 / BMCLAPI 等镜像切换 | ⬜ |

### 3. 登录
| 功能 | 说明 | 状态 |
|---|---|---|
| 离线登录 | 自定义用户名 + 固定 UUID | ⬜ |
| 微软正版登录 | OAuth 设备码流程 | ⬜ |
| 第三方外置登录 | authlib-injector，多服务器配置 | ⬜ |
| 皮肤预览 | 读取正版皮肤并本地渲染 | ⬜ |
| 多账户切换 | 账户列表与快速切换 | ⬜ |

### 4. Java 运行时管理
| 功能 | 说明 | 状态 |
|---|---|---|
| 自动探测 | 扫描 JAVA_HOME、PATH、常见安装目录 | ✅ |
| 版本匹配 | 按版本 JSON 的 javaVersion 自动匹配 | ✅ |
| 内置下载 | 一键下载并解压 JRE 到应用目录 | ⬜ |
| 多 Java 共存 | 每个版本绑定各自的 Java 路径 | ⬜ |

### 5. 启动与优化
| 功能 | 说明 | 状态 |
|---|---|---|
| 启动参数拼装 | classpath、natives、assetIndex、authlib 等，支持 inheritsFrom 合并 | ✅ |
| 内存设置 | 最大/最小内存滑轨，持久化 | ✅ |
| JVM 参数 | 自定义参数，持久化 | ✅ |
| 启动前校验 | 缺库、缺资源、Java 不匹配提前报错 | 🟡 |
| 崩溃分析 | 解析 `crash-reports`，给出可执行建议 | ⬜ |
| 启动日志 | 实时输出，可复制、可导出 | ✅ |
| 启动脚本导出 | 生成 `.bat` 便于排障 | ⬜ |

### 6. 模组与存档
| 功能 | 说明 | 状态 |
|---|---|---|
| 模组启用/禁用 | 改名 `.disabled` 切换 | ⬜ |
| 拖拽安装 | 把 jar 拖进窗口即安装 | ⬜ |
| 冲突检测 | 重复 Mod、依赖缺失、版本不兼容提示 | ⬜ |
| 存档备份 | 一键打包 `saves` 为 zip | ⬜ |
| 世界导入导出 | 从 zip 还原为世界 | ⬜ |

### 7. 联机
| 功能 | 说明 | 状态 |
|---|---|---|
| 服务器列表 | 收藏、延迟探测、快速加入 | ⬜ |
| 内网穿透联机 | 集成穿透服务，房主开房间 | ⬜ |

### 8. 界面与体验
| 功能 | 说明 | 状态 |
|---|---|---|
| 深 / 浅主题 | 立即切换，配置持久化 | ✅ |
| 自定义背景 | 图片 / 视频壁纸 | ⬜ |
| 主题色 | 强调色可选 | ⬜ |
| 托盘与最小化 | 最小化到托盘、开机自启 | ⬜ |
| 快捷键 | 全局热键快速启动 | ⬜ |
| 自动更新 | 检查新版本并静默更新 | ⬜ |

### 9. 运维
| 功能 | 说明 | 状态 |
|---|---|---|
| 日志目录 | 统一收口到 `logs/` | ⬜ |
| 一键导出诊断包 | 日志 + 配置 + 系统信息 zip | ⬜ |
| 配置导入导出 | 迁移到另一台电脑 | ⬜ |

---

## 三、技术架构

```
TangChenL-Windows
├── com.tangchen.launcher
│   ├── Main                     程序入口（Swing）
│   ├── ui/
│   │   ├── Theme                深/浅双色调色板
│   │   ├── UiKit                圆角面板、渐变按钮、导航项
│   │   └── MainFrame            侧边栏 + CardLayout 主窗口
│   ├── page/
│   │   ├── HomePage             版本卡片 + 启动 + 日志
│   │   ├── VersionsPage         版本表格 + 删除/打开目录
│   │   ├── DownloadPage         下载中心分类入口
│   │   └── SettingsPage         目录 / 内存 / Java / 主题
│   └── core/
│       ├── GameDir              游戏目录定位（偏好持久化）
│       ├── VersionInfo          版本元数据
│       ├── VersionScanner       扫描 versions 目录
│       └── LauncherCore         启动接口（Java 探测 / 启动 / 选项）
```

**技术选型**：Java 17 + Swing（零第三方依赖，单 JAR 分发，Windows 装 JRE 即可运行）。
后续若需要更现代的界面，可在保持 `core` 不变的前提下把 `ui` 换成 JavaFX。

---

## 四、里程碑

| 阶段 | 目标 | 内容 |
|---|---|---|
| M1（当前） | 可运行骨架 | 界面 + 版本扫描 + 设置 |
| M2 | 能启动原版 | 版本安装、库补全、参数拼装、离线登录 |
| M3 | 能装 Forge/Fabric | 安装器集成、加载器参数 |
| M4 | 下载中心 | CurseForge / Modrinth 搜索与安装 |
| M5 | 体验完善 | 崩溃分析、托盘、自动更新、主题扩展 |

---

## 五、与安卓版的关系

两者共享同一套产品语言（配色、卡片、命名），但**核心代码不共享**：

- 安卓版走 FCL 派生内核 + 触摸交互
- 桌面版走独立 `LauncherCore` + 键鼠交互

好处是桌面端可以放心用多线程与本地文件系统，不必迁就 Android 的生命周期与存储限制。


---

## 六、M2 启动核心 · 实现说明

### 已实现并通过真机（本机）验证

| 模块 | 说明 | 验证方式 |
|---|---|---|
| JSON 解析 | 自研零依赖解析器，支持对象/数组/转义/Unicode | 解析官方 1.20.1 元数据（35 KB） |
| 版本模型 | mainClass、assetsIndex、javaVersion、arguments、libraries | 88 个库全部解析 |
| 平台规则 | `rules` 的 os.name / os.arch 判定，allow/disallow 顺序语义 | Windows x64 = 50 个库，Linux arm64 = 52 个 |
| natives 架构分流 | 1.13+ 的 `natives-xxx` 分类器按后缀精确匹配 | Windows x64 命中 7 个，arm64 / x86 各自独立 |
| 依赖下载 | 带 SHA-1 校验、3 次重试、断点临时文件 | 实际下载 45 个库 + 21 MB 客户端 |
| natives 解压 | 扁平化释放，仅保留 `.dll/.so/.dylib/.jnilib` | 验证输出 7 个 DLL（glfw/jemalloc/OpenAL/opengl/stb/tinyfd/lwjgl） |
| 资源下载 | 资源索引解析 + objects 按哈希落盘，已存在则跳过 | 代码路径已通，未跑完整量（约 400 MB） |
| 参数拼装 | 变量替换（classpath / natives / auth / assets / resolution） | 生成 51 段命令行，`-Xmx2G -cp … Main --username …` |
| 进程拉起 | ProcessBuilder，独立线程实时转发 stdout | 无显示器环境无法实跑，逻辑已就绪 |
| Java 探测 | PATH、JAVA_HOME、常见安装目录，解析 `java -version` | 检测到 2 个 Java 21，按需求版本选择 |

### 已知限制（下一步要补）

1. **`inheritsFrom` 未合并** —— Forge / Fabric / Quilt 的版本 JSON 引用父版本，需要先合并父 JSON 的 libraries 与 arguments 才能启动。原版（无 inheritsFrom）不受影响。
2. **资源下载未做全量验证** —— 1.20.1 约 400 MB，代码逻辑与断点续传已实现，但尚未完整跑通一遍。
3. **只有离线登录** —— 微软正版与 authlib 外置登录未接入。
4. **未做旧版资源虚拟化** —— 1.6 之前需要把 objects 映射成 `assets/virtual/legacy` 目录结构。
5. **未校验 Java 主版本下限之外的能力** —— 例如 1.17+ 强制要求 16+，目前只给警告不阻断。

### 如何验证

```bash
# 1. 准备一个含版本的 .minecraft
# 2. 启动器里「设置 → 检测」确认 Java
# 3. 主页选版本 → 开始游戏
# 日志会逐行输出：读取版本 → 检查客户端 → 补全依赖库 → 解压 natives → 下载资源 → 生成参数 → 进程 PID
```


---

## 七、界面美化（第 2 步）实现说明

| 改进 | 说明 |
|---|---|
| 矢量图标系统 | `Icons` 自绘 10 种图标（播放/列表/下载/齿轮/刷新/文件夹/删除/太阳/月亮/对勾），任意缩放清晰 |
| 自绘下拉选择器 | `Select` 完全自绘，绕开 Swing L&F 在暗色下把内部涂白的问题 |
| 细滚动条 | `SlimScrollBar`，6px 圆角滑块，无箭头，透明轨道 |
| 渐变滑轨 | `SlimSlider`，绿色渐变填充 + 圆形滑块 |
| 圆角复选框 | `RoundCheckBox`，渐变勾选块 |
| 圆角进度条 | `RoundProgressUI`，渐变填充 + 不确定态流光 |
| 页面切换淡入 | `FadeGlass` 玻璃层 170ms 淡出 |
| 窗口记忆 | 关闭时保存位置尺寸，下次恢复 |
| 顶部渐变条 | 窗口顶部 2px 绿→蓝渐变 |
| 版本大字号 | 首页版本号 34px，类型徽标内联 |

调试过程中定位并修复的渲染问题：
1. Metal 边框把 JComboBox 内部涂成 `#EEEEEE` → 改用全自绘 `Select`
2. 滚动条右下角留白块出现白线 → 显式设置透明 corner
3. 主题切换后侧边栏残留深色 → 改为每次重建侧栏实例

---

## 八、下载中心（第 3 步）实现说明

### 已实现

| 能力 | 说明 |
|---|---|
| Modrinth 搜索 | `GET /v2/search`，支持类型筛选（mod / resourcepack / shader / modpack） |
| 结果列表 | 标题、描述、下载量（万/亿格式化）、加载器标签，最多 20 条 |
| 一键安装 | 按「游戏版本 + 加载器」查询 `/v2/project/{slug}/version`，取首个匹配文件 |
| 目录分流 | mod → `mods/`，resourcepack → `resourcepacks/`，shader → `shaderpacks/` |
| 下载体验 | SHA-1 校验、断点续传、百分比进度、状态栏反馈 |

### 实测

```
搜索 sodium → 20 条结果（Sodium 下载 2.6 亿）
安装 sodium / 1.20.1 / fabric
→ 已下载 sodium-fabric-0.5.13+mc1.20.1.jar  971,552 bytes  ✅
错误用例：Iris + 1.8.9 → "安装失败：没有匹配 版本 1.8.9 / 加载器 的文件" ✅
```

### 未完成

1. **CurseForge 源** —— 需要官方 API Key，接口层已预留，填入 Key 即可启用。
2. **整合包安装** —— 需要解析 `modrinth.index.json` / CF manifest，递归拉依赖。
3. **项目图标** —— 当前只显示文字，图标需异步加载（可加 `icon_url` 缓存）。
4. **依赖自动解析** —— 装 Mod 时未自动补前置依赖。


---

## 九、M3 继承合并（inheritsFrom）实现说明

Forge / Fabric / Quilt / NeoForge 的版本 JSON 都是「子版本」：只写自己新增的库和参数，
其余靠 `inheritsFrom` 指向的原版继承。不合并就启动不了。

### 已实现

| 规则 | 说明 |
|---|---|
| 递归解析 | 沿 `inheritsFrom` 逐层向上，最多 5 层，防环 |
| 库合并 | 父在前、子在后，按 `group:artifact:version[:classifier]` 去重，**子覆盖父** |
| 参数合并 | `arguments.game` / `arguments.jvm` 父在前子在后，后者可覆盖前者 |
| 主类 | 子声明则用子的（Forge 用 `BootstrapLauncher`），否则继承 |
| Java 版本 | 子未声明则继承父（如 Forge 1.20.1 继承 17） |
| 资源索引 | 子未声明则继承父（`assetsIndex` / URL / SHA1） |
| 客户端 jar | 子版本通常无 jar，自动回退取**父版本**的 `versions/<parent>/<parent>.jar` |
| Maven 仓库回退 | 库缺少 `downloads.url` 时，按 group 前缀选择仓库：`maven.minecraftforge.net` / `maven.fabricmc.net` / `maven.neoforged.net` / `optifine.net` / `libraries.minecraft.net` |

### 实测（合成 Forge 风格版本，继承 1.20.1）

```
父版本 libraries: 88
合并后 libraries: 89        （子加 2 个，重复 1 个被去重）
mainClass: cpw.mods.bootstraplauncher.BootstrapLauncher
clientVersionId: 1.20.1     （客户端核心取自父版本）
requiredJava: 17            （继承）
assetsIndex: 5              （继承）
gameArgs: 32 条（父 28 + 子 4）  含 --launchTarget / forgeclient
jvmArgs: 13 条（父 11 + 子 2）   含 forge.logging.markers
natives: 7 个 DLL 已解压
```

Maven 回退实测：合成库 `net.fabricmc:fabric-loader:0.15.0`（无 URL）
→ 自动从 `maven.fabricmc.net` 下载成功，1,196,222 bytes。

### 仍未完成

1. **安装 Forge/Fabric 本体** —— 现在只能启动「已经装好的」加载器版本。
   要自己安装需要运行官方 installer（Forge 是 jar，Fabric 是 json+库），属于 M3 第二阶段。
2. **Fabric 的 intermediary 映射** —— 部分整合包含有自定义映射，需要额外下载。
3. **NeoForge 1.20.2+ 的 module path 方式** —— 新版用 `-p` 模块路径而非 `-cp`，需单独处理。


---

## 十、安装器（第 4 步）实现说明

### 原版

`VanillaInstaller`：从 `piston-meta.mojang.com` 的 `version_manifest_v2.json` 取版本列表与
单版本 JSON，写入 `versions/<id>/<id>.json`，并按 `downloads.client` 下载客户端核心。

### Fabric / Quilt（纯 JSON，最干净）

```
GET https://meta.fabricmc.net/v2/versions/loader/{游戏版本}          → loader 版本列表
GET https://meta.fabricmc.net/v2/versions/loader/{游戏版本}/{loader}/profile/json
→ 写入 versions/fabric-loader-{loader}-{游戏版本}/<id>.json
```

Quilt 同构，接口在 `meta.quiltmc.org/v3`。

**实测**：安装 `fabric-loader-0.20.1-1.20.1` → 合并后 mainClass = `KnotClient`，
libraries 96（父 88 + Fabric 8），clientVersionId 正确继承 `1.20.1`。

### Forge（委托官方 installer）

Forge 1.13+ 的安装必须跑「二进制补丁 + 一系列处理器」，自己重写等于重做官方安装器。
因此直接调用官方 installer，但补掉它的两个坑：

| 坑 | 处理 |
|---|---|
| installer 只在**当前工作目录**找 `launcher_profiles.json` | 先创建该文件，并把进程工作目录设为游戏目录 |
| 它假设原版已由官方启动器装好（只补 jar 不写 JSON） | 安装前先用 `VanillaInstaller.ensureJson` 补原版 JSON |
| 自身不重试，网络抖动就整体失败 | 外层重试 3 次（间隔 30 秒），已下载的库会跳过 |
| 只看 JSON 会误判「已安装」 | 增加 `forge-<版本>-client.jar` 存在性校验 |

**实测（全新目录，端到端）**：

```
获取原版 1.20.1 元数据 → 已写入 1.20.1.json
下载 Forge 安装器（8.8 MB）→ 已创建 launcher_profiles.json
运行安装器 → 打补丁 1400+ 个 → "Successfully installed client into launcher"
Forge 1.20.1-47.4.28 安装完成   耗时 146 秒
合并后 mainClass: cpw.mods.bootstraplauncher.BootstrapLauncher
合并后 libraries: 117
启动命令: 77 段，含 --launchTarget，含父版本 client jar，natives 7 个
```

### UI

新增「安装游戏」页：原版版本列表（官方清单，展示最近 60 个）、
加载器类型（Fabric / Quilt / Forge）、基础版本选择、加载器版本查询、安装日志实时输出。

### 仍未完成

1. **NeoForge 安装** —— 与 Forge 类似但用 `-p` 模块路径启动，需单独适配。
2. **整合包安装** —— modrinth.index.json / CurseForge manifest 解析 + 依赖递归。
3. **CurseForge 源** —— 需要官方 API Key。
