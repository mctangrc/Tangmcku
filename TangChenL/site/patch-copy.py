#!/usr/bin/env python3
"""把只针对安卓的标语改成跨平台表述"""
import os
BASE = os.path.dirname(os.path.abspath(__file__)); os.chdir(BASE)
html = open('index.html', encoding='utf-8').read()
before = html

# ---------- 1) 标题与描述 ----------
html = html.replace(
  '<title>唐辰L启动器 · 在安卓上跑 Minecraft Java 版</title>',
  '<title>唐辰L启动器 · Android 与 Windows 都能跑 Minecraft Java 版</title>')
html = html.replace(
  'content="唐辰L启动器（TangChen L）自研启动框架，支持多版本、模组下载、自定义控制布局与鸿蒙适配。免费开源，为 Minecraft Java 版而生。"',
  'content="唐辰L启动器（TangChen L）自研启动框架，Android 与 Windows 双端同源。支持多版本、加载器安装、模组下载、自定义控制布局与鸿蒙适配。免费无广告。"')

# ---------- 2) Hero ----------
html = html.replace(
  '<h1>在安卓上，<br><span class="grad">跑真正的</span><br>Minecraft Java 版</h1>',
  '<h1>手机与电脑，<br><span class="grad">跑真正的</span><br>Minecraft Java 版</h1>')
html = html.replace(
  '<p class="lead">唐辰L启动器内置自研启动框架与完整 Java 运行时，支持 1.0 到最新版本、模组与整合包一键安装、可视化控制布局、以及针对鸿蒙设备的 SVE 适配。免费、无广告、持续更新。</p>',
  '<p class="lead">唐辰L启动器以同一套自研启动框架驱动 Android 与 Windows 两端：'
  '移动端集成完整 Java 运行时与触摸控制，桌面端支持 Fabric / Forge 一键安装与 Modrinth 模组下载。'
  '同一份产品语言，两套各自动手的实现。免费、无广告、持续更新。</p>')

# Hero 数据点：换成跨平台口径
html = html.replace('<div><b>4<em>种</em></b>渲染器可选</div>',
                    '<div><b>2<em>端</em></b>平台同源</div>')
html = html.replace('<div><b>arm64</b>原生运行</div>',
                    '<div><b>arm64<em> · </em>x86-64</b>原生运行</div>')

# ---------- 3) 特性标题区 ----------
html = html.replace('<h2 class="reveal">它不只是个启动器</h2>',
                    '<h2 class="reveal">两端共用一个内核</h2>')
html = html.replace('<p class="lead reveal" style="margin-bottom:44px">从 Java 运行时到按键布局，全部自己掌控。每一层都为移动端重新设计过。</p>',
                    '<p class="lead reveal" style="margin-bottom:44px">从 Java 运行时到加载器安装，全部自己掌控。'
                    '移动端为触摸与性能重做，桌面端为键鼠与模组生态重做。</p>')

# ---------- 4) 六张特性卡：改为跨平台能力矩阵 ----------
start = html.index('      <div class="card reveal">')
end = html.index('    </div>\n  </div>\n</section>\n\n<!-- ================= 深入介绍 =================', start)
ICON_PLAY = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M13 2 3 14h7l-1 8 10-12h-7l1-8z"/></svg>'
ICON_BOX  = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="3" width="18" height="18" rx="3"/><path d="M9 9h6v6H9z"/></svg>'
ICON_DL   = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3v12"/><path d="m7 10 5 5 5-5"/><path d="M4 21h16"/></svg>'
ICON_CPU  = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="6" y="6" width="12" height="12" rx="2"/><path d="M9 2v3M15 2v3M9 19v3M15 19v3M2 9h3M2 15h3M19 9h3M19 15h3"/></svg>'
ICON_PAD  = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="2" y="7" width="20" height="10" rx="4"/><path d="M7 12h3M8.5 10.5v3"/><circle cx="16" cy="11" r="1"/><circle cx="18.5" cy="13" r="1"/></svg>'
ICON_LINK = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2 2 7l10 5 10-5-10-5z"/><path d="m2 17 10 5 10-5"/><path d="m2 12 10 5 10-5"/></svg>'

cards = [
 ('全平台', ICON_PLAY, '自研启动框架',
  '从进程创建到参数拼装全流程可控。依赖补全带 SHA-1 校验与重试，natives 扁平解压，失败能定位到具体环节。'),
 ('Windows', ICON_BOX, '加载器一键安装',
  'Fabric / Quilt 走官方 meta 秒装；Forge 调用官方 installer 无界面安装，自带重试与完整性校验。'),
 ('全平台', ICON_DL, '模组下载中心',
  '接入 Modrinth 公开源，按游戏版本与加载器筛选，一键下载到 mods / resourcepacks / shaderpacks。'),
 ('全平台', ICON_CPU, 'Java 运行时管理',
  'Android 内置 Java 8 / 17 / 21 / 25；Windows 自动探测 PATH 与 JAVA_HOME，按版本要求匹配。'),
 ('Android', ICON_PAD, '可视化控制布局',
  '触摸按键可直接拖动摆位，宽高用滑轨调节，改完保存即生效，可导入导出分享。'),
 ('Android', ICON_LINK, '鸿蒙专属适配',
  '针对麒麟平台 SVE 检测异常，一键注入 JVM 参数，避开异常降级。'),
]
blocks = []
for tag, icon, title, desc in cards:
    blocks.append(
f'''      <div class="card reveal">
        <span class="plat-tag">{tag}</span>
        <div class="ic">{icon}</div>
        <h3>{title}</h3>
        <p>{desc}</p>
      </div>''')
html = html[:start] + '\n'.join(blocks) + '\n' + html[end:]

# ---------- 5) 深入介绍：给移动端专属的两节加标签 ----------
html = html.replace('<h2>控制布局</h2>',
                    '<h2>控制布局 <span class="deep-tag">Android</span></h2>')
html = html.replace('<h2>鸿蒙适配</h2>',
                    '<h2>鸿蒙适配 <span class="deep-tag">Android</span></h2>')
html = html.replace('<h2>渲染与性能</h2>',
                    '<h2>渲染与性能 <span class="deep-tag">双端各自最优</span></h2>')
html = html.replace(
  '<p>安卓上没有原生 OpenGL 桌面版，必须做一层转换。唐辰L启动器提供多条渲染路径，并允许单独切换 Vulkan 驱动，让不同 GPU 都能找到可用方案。</p>',
  '<p><b>移动端</b>没有原生 OpenGL 桌面版，必须做一层转换：提供 GL4ES / Zink / VirGL 多条路径，'
  '并可单独切换 Vulkan 驱动，让不同 GPU 都能找到可用方案。'
  '<b>桌面端</b>直接走系统 OpenGL / Vulkan，无需转换层。</p>')

# ---------- 6) 截图区说明 ----------
html = html.replace('<p class="lead reveal" style="margin-bottom:40px">深色与浅色主题都经过重新设计，卡片、描边、强调色统一由同一套调色板驱动。</p>',
                    '<p class="lead reveal" style="margin-bottom:40px">以下为 Android 端界面。'
                    '深色与浅色主题经过重新设计，卡片、描边、强调色统一由同一套调色板驱动。</p>')

# ---------- 7) 页脚 ----------
html = html.replace('为 Minecraft Java 版打造的安卓启动器，自研启动框架，免费无广告。',
                    '为 Minecraft Java 版打造的多平台启动器，Android 与 Windows 双端同源，自研启动框架，免费无广告。')

open('index.html','w',encoding='utf-8').write(html)
print("文案修改完成，文件变化:", len(html)-len(before), "字节")

# 检查残留安卓专属标语
import re
bad = []
for kw in ['在安卓上', '安卓启动器', '安卓上跑']:
    if kw in html: bad.append(kw)
print("仍存在的安卓限定标语:", bad if bad else "无")
