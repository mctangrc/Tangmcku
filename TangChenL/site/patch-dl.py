#!/usr/bin/env python3
"""下载链接改为指向本机持久服务（8100），并补充手动路径说明"""
import os, re
BASE = os.path.dirname(os.path.abspath(__file__)); os.chdir(BASE)
html = open('index.html', encoding='utf-8').read()

FILES = ['TangChenL-Android.apk', 'TangChenL-Setup-1.0.0.exe',
         'TangChenL-x64.exe', 'TangChenL-x86.exe']
HOST = 'http://127.0.0.1:8100'

n = 0
for f in FILES:
    old = f'href="download/{f}"'
    new = f'href="{HOST}/{f}"'
    if old in html:
        html = html.replace(old, new)
        n += 1

# 下载区底部加取用说明
old_foot = '''    <div class="dl-foot reveal" style="margin-top:20px">
      所有安装包均从官方渠道构建 · 如遇杀毒软件误报请添加信任
    </div>'''
new_foot = '''    <div class="dl-foot reveal" style="margin-top:20px">
      所有安装包均从官方渠道构建 · 如遇杀毒软件误报请添加信任
    </div>

    <div class="note reveal" style="margin-top:12px">
      <b>取用方式</b>：上面按钮走本机 <code>127.0.0.1:8100</code> 服务直下。
      如果按钮无响应，也可以直接用文件管理器到下面的位置拿文件：<br>
      · Android 安装包：<code>Download/DSH-Go/TCL启动器/</code><br>
      · Windows 安装包与绿色版：<code>Download/DSH-Go/TangChenL-Windows/</code>
    </div>'''
if old_foot in html:
    html = html.replace(old_foot, new_foot)
    print("已加入取用说明")

open('index.html','w',encoding='utf-8').write(html)
print(f"改写下载链接 {n}/4")
left = re.findall(r'href="download/[^"]+"', html)
print("仍指向相对路径的链接:", left if left else "无")
