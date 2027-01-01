#!/usr/bin/env python3
"""生成单文件版：内联 CSS / JS / 图片。
图片优先取站点 assets/，缺失时自动回退到 /root/workspace/site-assets/，
避免 /sdcard 上的文件被外部清理后导致生成失败。"""
import re, os, base64, sys

BASE = os.path.dirname(os.path.abspath(__file__))
FALLBACK = '/root/workspace/site-assets'
os.chdir(BASE)

html = open('index.html', encoding='utf-8').read()
css  = open('assets/style.css', encoding='utf-8').read()
js   = open('assets/app.js', encoding='utf-8').read()

def resolve(path):
    if os.path.isfile(path):
        return path
    alt = os.path.join(FALLBACK, os.path.basename(path))
    return alt if os.path.isfile(alt) else None

def data_uri(path):
    ext = os.path.splitext(path)[1].lower()
    mime = {'.png':'image/png', '.jpg':'image/jpeg', '.jpeg':'image/jpeg',
            '.webp':'image/webp', '.gif':'image/gif', '.svg':'image/svg+xml'
            }.get(ext, 'application/octet-stream')
    with open(path, 'rb') as f:
        return 'data:%s;base64,%s' % (mime, base64.b64encode(f.read()).decode('ascii'))

out = html.replace('<link rel="stylesheet" href="assets/style.css">',
                   '<style>\n' + css + '\n</style>', 1)
out = out.replace('<script src="assets/app.js"></script>',
                  '<script>\n' + js + '\n</script>', 1)

IMG = re.compile(r'(src|href)="(assets/[^"]+\.(png|jpg|jpeg|webp|gif|svg))"')
n = 0
from_fb = 0
def sub(m):
    global n, from_fb
    path = m.group(2)
    real = resolve(path)
    if real is None:
        print('  [跳过] 找不到:', path)
        return m.group(0)
    if real != path:
        from_fb += 1
    n += 1
    return '%s="%s"' % (m.group(1), data_uri(real))

out = IMG.sub(sub, out)
open('index-standalone.html', 'w', encoding='utf-8').write(out)
print('内联图片: %d 张（其中 %d 张来自工作副本）' % (n, from_fb))
print('体积: %.0f KB' % (os.path.getsize('index-standalone.html') / 1024))
print('残留外部引用:', len(IMG.findall(out)))
sys.exit(0 if n > 0 and not IMG.findall(out) else 1)
