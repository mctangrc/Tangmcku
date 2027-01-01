#!/usr/bin/env python3
import os
BASE = os.path.dirname(os.path.abspath(__file__)); os.chdir(BASE)
html = open('index.html', encoding='utf-8').read()

start = html.index('<!-- ================= FAQ ================= -->')
end   = html.index('<footer>')

faq = '''<!-- ================= FAQ ================= -->
<section class="faq" id="faq">
  <div class="wrap">
    <div class="eyebrow reveal">FAQ</div>
    <h2 class="reveal" style="margin-bottom:36px">常见问题</h2>

    <details class="reveal"><summary>Android 和 Windows 版有什么区别？</summary>
      <p>同一个内核，两种外壳。<b>Android 端</b>内置完整 Java 运行时与触摸控制布局，装完即玩；
      <b>Windows 端</b>面向键鼠与模组生态，支持 Fabric / Forge 一键安装、Modrinth 下载中心与 jar 热替换自动更新。
      两端的界面配色、卡片与命名保持一致。</p></details>

    <details class="reveal"><summary>需要自己安装 Java 吗？</summary>
      <p><b>Android：</b>不需要，安装包内置 Java 8 / 17 / 21 / 25，首次启动自动释放并按版本选择。<br>
      <b>Windows：</b>需要 <b>JRE 17 或以上</b>。也可以下载任意 Windows JRE，把文件夹改名 <code>jre</code> 放到程序目录，之后就不再依赖系统 Java。</p></details>

    <details class="reveal"><summary>游戏很卡怎么办？</summary>
      <p><b>Android：</b>优先把「渲染分辨率」从 100% 降到 70% 或 50%，这是最有效的提速手段；
      其次检查 Vulkan 驱动是否与 GPU 匹配（Adreno 才用 freedreno，麒麟/Mali 选系统驱动）。<br>
      <b>Windows：</b>先确认内存设置不超过物理内存的一半，再试 <code>-XX:+UseG1GC</code>；
      显卡驱动与渲染距离的影响通常比 JVM 参数更大。</p></details>

    <details class="reveal"><summary>为什么鸿蒙设备要开「鸿蒙社会游玩」？（Android）</summary>
      <p>麒麟平台在检测 SVE 向量长度时会返回 0，JVM 会进行降级处理并可能引发异常。
      开启该选项后会自动注入 <code>-XX:UseSVE=0</code> 与 <code>-XX:+UnlockExperimentalVMOptions</code>，
      让运行时直接跳过 SVE 路径。</p></details>

    <details class="reveal"><summary>支持哪些游戏版本？</summary>
      <p>Minecraft Java Edition 1.0 及之后版本，包含 Forge、Fabric、Quilt、NeoForge 等加载器。
      老版本会自动匹配 Java 8；1.17 以后需要 Java 17 或更高。</p></details>

    <details class="reveal"><summary>怎么自定义按键布局？（Android）</summary>
      <p>设置 → 游戏与工具 → 控制布局 → 编辑。画布上可直接拖动按钮，下方用滑轨调宽高，按键码按 keycode 填写，
      保存后应用到任意版本。Windows 端使用键鼠，不需要虚拟按键。</p></details>

    <details class="reveal"><summary>Windows 版怎么更新？</summary>
      <p>程序启动时会检查更新（可在设置里改地址或关闭）。下载完成后写入
      <code>TangChenL-Windows.jar.new</code>，下次启动由引导器自动替换旧 jar —— 因此 exe 本身不需要重新安装。</p></details>

    <details class="reveal"><summary>存档会丢吗？</summary>
      <p>存档保存在本地。<b>卸载应用或清除数据会丢失</b>，建议定期把世界文件夹备份到其它目录。
      Windows 端的存档位于游戏目录的 <code>saves</code> 下，直接复制文件夹即可备份。</p></details>
  </div>
</section>

'''
html = html[:start] + faq + html[end:]
open('index.html','w',encoding='utf-8').write(html)
print("FAQ 已按平台重写，条目数:", html.count('<details class="reveal">'))
