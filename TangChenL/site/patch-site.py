#!/usr/bin/env python3
"""给官网加 SHA-256 校验值与更新日志"""
import json, os, re

BASE = os.path.dirname(os.path.abspath(__file__))
os.chdir(BASE)

sums = json.load(open('download/checksums.json', encoding='utf-8'))
html = open('index.html', encoding='utf-8').read()

LABELS = {
    'TangChenL-Android.apk':       '下载 APK',
    'TangChenL-Setup-1.0.0.exe':   '下载安装包',
    'TangChenL-x64.exe':           '下载 64 位',
    'TangChenL-x86.exe':           '下载 32 位',
}

# ---------- 1) 每张平台卡插入 SHA-256 行 ----------
added = 0
for name, label in LABELS.items():
    if name not in sums:
        continue
    h = sums[name]['sha256']
    anchor = ('        <div class="acts">\n'
              f'          <a class="btn btn-primary" href="download/{name}" download>{label}</a>')
    sha_block = (
        f'        <div class="sha" data-hash="{h}">\n'
        f'          <span>SHA-256</span>\n'
        f'          <code>{h[:16]}…</code>\n'
        f'          <button class="copy" type="button">复制</button>\n'
        f'        </div>\n' + anchor)
    if anchor in html:
        html = html.replace(anchor, sha_block, 1)
        added += 1
    else:
        print('  [!] 未找到锚点:', name)

# ---------- 2) 更新日志区块 ----------
changelog = '''<!-- ================= 更新日志 ================= -->
<section class="changelog" id="changelog">
  <div class="wrap">
    <div class="eyebrow reveal">Changelog</div>
    <h2 class="reveal">更新日志</h2>
    <p class="lead reveal">从安卓版到桌面版，功能与设计一脉相承。</p>

    <div class="timeline">

      <article class="tl reveal">
        <div class="tl-dot"></div>
        <div class="tl-head">
          <h3>Windows 1.0.0</h3>
          <span class="tl-tag">桌面版 · 首个版本</span>
          <time>2026-12-06</time>
        </div>
        <ul>
          <li><b>自研启动核心</b>：依赖补全（SHA-1 校验 + 3 次重试）、natives 扁平解压、资源下载、参数拼装、进程拉起</li>
          <li><b>inheritsFrom 继承合并</b>：已安装的 Forge / Fabric / Quilt / NeoForge 版本可直接启动</li>
          <li><b>加载器安装</b>：Fabric / Quilt 走官方 meta 秒装；Forge 调用官方 installer 并自动重试</li>
          <li><b>Maven 仓库回退</b>：库缺少下载地址时按来源自动切换到对应仓库</li>
          <li><b>下载中心</b>：Modrinth 公开源搜索，一键安装到 mods / resourcepacks / shaderpacks</li>
          <li><b>Java 管理</b>：自动探测 PATH / JAVA_HOME / 常见目录，按版本要求匹配</li>
          <li><b>界面</b>：深/浅双主题、自绘矢量图标、细滚动条、渐变滑轨、窗口位置记忆</li>
          <li><b>自动更新</b>：jar 热替换，exe 无需更换；32 / 64 位双架构</li>
        </ul>
      </article>

      <article class="tl reveal">
        <div class="tl-dot"></div>
        <div class="tl-head">
          <h3>Android 1.3.4.8</h3>
          <span class="tl-tag">移动版</span>
          <time>2026-12-06</time>
        </div>
        <ul>
          <li><b>启动链路修复</b>：内置 agent / wrapper 启动前自动释放并校验，解决主类加载失败</li>
          <li><b>鸿蒙社会游玩</b>：一键注入 <code>-XX:UseSVE=0</code>，避开麒麟平台的 SVE 检测异常</li>
          <li><b>渲染分辨率</b>：40%–100% 可调，最直接有效的性能开关</li>
          <li><b>Vulkan 驱动可切换</b>：解决 Adreno 专用驱动在 Mali 设备上的错配</li>
          <li><b>游戏内深色换肤</b>：菜单配色统一到自有调色板</li>
          <li><b>悬浮图标</b>：六边形 Logo 替换默认图标</li>
          <li><b>设置页重做</b>：滑轨、开关、驱动选择全部自绘，风格统一</li>
        </ul>
      </article>

    </div>

    <div class="dl-foot reveal" style="margin-top:8px">
      版本号规则：主版本.次版本.修订号 · 桌面版与移动版独立演进
    </div>
  </div>
</section>

'''
if 'id="changelog"' not in html:
    html = html.replace('<!-- ================= FAQ ================= -->',
                        changelog + '<!-- ================= FAQ ================= -->', 1)

# ---------- 3) 导航加「更新日志」 ----------
if '#changelog' not in html.split('<nav')[1].split('</nav>')[0]:
    html = html.replace('<a href="#faq">常见问题</a>',
                        '<a href="#changelog">更新日志</a>\n    <a href="#faq">常见问题</a>', 1)

open('index.html', 'w', encoding='utf-8').write(html)
print(f"插入 SHA 行: {added}/4")
print("更新日志:", '已加入' if 'id="changelog"' in html else '失败')
print("导航项:", '已加入' if '#changelog' in html else '失败')
