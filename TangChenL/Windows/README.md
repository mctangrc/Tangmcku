# 唐辰L启动器 · Windows 版（预览）

## 安装版（推荐）
双击 `TangChenL-Setup-1.0.0.exe` 按向导安装：写入开始菜单/桌面快捷方式、
注册「应用和功能」、自带卸载程序。

## 直接运行
1. 装 JRE 17 或以上（或用随包的 JRE 目录）
2. 双击 `run.bat`

## 从源码构建
- Windows：双击 `build.bat`
- Linux/macOS：`javac -encoding UTF-8 -d build/classes $(find src -name "*.java") && jar cfe build/TangChenL-Windows.jar com.tangchen.launcher.Main -C build/classes .`

## 当前能力
- 深/浅主题切换
- 版本扫描（识别 Forge / Fabric / Quilt / NeoForge / OptiFine）
- **完整启动核心**：依赖补全（SHA-1 校验 + 重试）、natives 解压、资源下载、参数拼装、进程拉起
- **inheritsFrom 继承合并**：已装好的 Forge / Fabric / Quilt / NeoForge 版本可正常启动
- **Maven 仓库回退**：库缺 URL 时自动按来源仓库下载
- **Java 自动检测与版本匹配**（PATH / JAVA_HOME / 常见目录）
- 实时启动日志与分阶段进度
- 设置持久化：玩家名、内存、Java 路径、JVM 参数、资源下载开关
- 版本删除、打开游戏目录

## 安装游戏
- 原版：官方 manifest 拉取版本 JSON + 客户端核心
- Fabric / Quilt：官方 meta 接口，纯 JSON 安装（秒级）
- Forge：调用官方 installer 无界面安装，自带 3 次重试
- 安装日志实时输出，进度可见

## 下载中心
- Modrinth 公开源搜索（模组 / 资源包 / 光影 / 整合包）
- 按「游戏版本 + 加载器」筛选，一键安装到 `mods` / `resourcepacks` / `shaderpacks`
- 下载带 SHA-1 校验与百分比进度

## 界面
- 深 / 浅双主题，自绘矢量图标、细滚动条、渐变滑轨与复选框
- 窗口位置尺寸记忆、切页淡入

## 启动前须知
- 需要 Java 17+（1.17 以下版本建议 Java 8）
- 原版、Fabric、Quilt、Forge 均可从零安装并启动（NeoForge 待接入）
- 详见 `SPEC.md` 的「已知限制」
