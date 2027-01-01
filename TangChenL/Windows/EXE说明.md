# 唐辰L启动器 · Windows 安装与使用

## 安装版（推荐）

双击 **`TangChenL-Setup-1.0.0.exe`**，向导式安装。

- **自动识别系统架构**：64 位系统装 64 位程序，32 位系统装 32 位程序
- 安装到 `C:\Program Files\TangChenL`（32 位系统为 `Program Files (x86)`）
- 创建**开始菜单**与**桌面**快捷方式
- 登记到「应用和功能」，显示图标/版本/发布者
- 自带卸载程序，清理程序目录、快捷方式、注册表、临时文件
- 完成后可选「立即启动」
- 未检测到 Java 时会提示并给出下载地址

## 绿色免安装版

| 文件 | 适用 |
|---|---|
| `TangChenL-x64.exe` | 64 位 Windows（推荐）|
| `TangChenL-x86.exe` | 32 位 Windows / 老机器 |
| `TangChenL-Windows.jar` | 应用本体，供 `run.bat` 或调试 |

两个 exe 都**已内嵌应用**，单独拷走就能用。

## 关于 Java

需要 **JRE 17 或以上**（32 位系统需 32 位 JRE）。查找顺序：

1. 程序目录下的 `jre\bin\javaw.exe`
2. 环境变量 `JAVA_HOME\bin\javaw.exe`
3. 系统 `PATH` 中的 `javaw.exe`

**做成完全免 Java 的便携版**：下载 Windows JRE 17+，解压后文件夹改名 `jre`，放到程序同目录。

下载：https://adoptium.net/temurin/releases/?version=17

---

## 自动更新

程序启动时会检查更新（可在「设置 → 自动更新」关闭或改地址）。

### 更新服务器只需返回一个 JSON

```json
{
  "version": "1.1.0",
  "url":     "https://你的域名/TangChenL-Windows.jar",
  "notes":   "1. 修复 Forge 安装重试\n2. 界面优化"
}
```

`version` 支持 `1.2.3`、`v1.2.3`、`1.2.3-beta` 等写法；比当前版本新才会提示。
`url` 指向新版 **jar**（不是 exe），文件大小约 130 KB。

### 更新流程

```
启动器检查 updateUrl
   → 发现新版本，弹窗询问
   → 下载到「安装目录\TangChenL-Windows.jar.new」
   → 提示重启
   → 下次启动时，TangChenL.exe 检测到 .new 文件，
     自动备份旧 jar 并替换，然后启动新版本
```

因为引导器**优先使用程序目录里的外部 jar**，所以更新只需要换这个文件，
exe 本身不用动，也不会出现「正在运行的文件无法覆盖」的问题。

### 自己搭更新服务器

把 `update.json` 和 `TangChenL-Windows.jar` 放到任意静态站点（Nginx / GitHub Pages /
对象存储都行），然后在启动器「设置 → 更新地址」里填入 `update.json` 的完整 URL 即可。

---

## 文件清单

| 文件 | 作用 |
|---|---|
| `TangChenL-Setup-1.0.0.exe` | 安装包（32/64 位自适应，含卸载器）|
| `TangChenL-x64.exe` | 64 位绿色版 |
| `TangChenL-x86.exe` | 32 位绿色版 |
| `TangChenL-Windows.jar` | 应用本体 |
| `run.bat` | 备用启动方式 |
| `exe-src/` | 引导器 C 源码、资源脚本、NSIS 安装脚本、图标 |

## 自行重新编译

### 引导程序（Linux 交叉编译）
```bash
# 32 位
i686-w64-mingw32-windres res.rc -O coff -o res32.o
i686-w64-mingw32-gcc launcher.c res32.o -o TangChenL-x86.exe -mwindows -O2 -s
# 64 位
x86_64-w64-mingw32-windres res.rc -O coff -o res64.o
x86_64-w64-mingw32-gcc launcher.c res64.o -o TangChenL-x64.exe -mwindows -O2 -s
```
依赖：`gcc-mingw-w64-i686`、`gcc-mingw-w64-x86-64`

### 安装包
```bash
makensis installer.nsi
```
依赖：`nsis`。构建目录里放一个 `jre/` 文件夹，安装包会自动包含它。
