package com.tangchen.launcher.page;

import com.tangchen.launcher.core.*;
import com.tangchen.launcher.core.LauncherCore.LaunchOptions;
import com.tangchen.launcher.ui.Theme;
import com.tangchen.launcher.ui.Icons;
import com.tangchen.launcher.ui.Modern;
import com.tangchen.launcher.ui.Select;
import com.tangchen.launcher.ui.UiKit;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.List;

/** 主页：版本选择 + 真实启动 + 实时日志 */
public class HomePage extends JPanel {

    private final Select versionBox = new Select();
    private final java.util.List<VersionInfo> versionList = new java.util.ArrayList<>();
    private final JTextArea log = new JTextArea();
    private final JLabel summary = UiKit.label("正在扫描版本…", 13);
    private final JLabel phaseLabel = UiKit.label("", 12);
    private final JLabel versionBig = UiKit.title("—", 34);
    private final JLabel typeBadge = UiKit.label("", 12);
    private final JProgressBar bar = Modern.progress();
    private final UiKit.PrimaryButton launchBtn = new UiKit.PrimaryButton("开始游戏");

    private volatile Thread worker;

    public HomePage() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.bg());
        setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(UiKit.title("开始游戏", 26), BorderLayout.WEST);
        head.add(UiKit.label("选择版本 → 一键启动", 13), BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        // ---- 版本卡片 ----
        UiKit.RoundPanel card = new UiKit.RoundPanel(16, Theme.surface(), Theme.border());
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        JLabel capLabel = UiKit.label("当前版本", 11);
        capLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(capLabel);
        card.add(Box.createVerticalStrut(2));

        JPanel bigRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bigRow.setOpaque(false);
        bigRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        bigRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        bigRow.add(versionBig);
        typeBadge.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        bigRow.add(typeBadge);
        card.add(bigRow);
        card.add(Box.createVerticalStrut(10));

        versionBox.setPreferredSize(new Dimension(380, 40));
        versionBox.setMaximumSize(new Dimension(380, 40));
        versionBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        versionBox.setOnChange(i -> {
            if (i >= 0 && i < versionList.size()) describe(versionList.get(i));
        });
        card.add(versionBox);
        card.add(Box.createVerticalStrut(8));

        summary.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(summary);
        card.add(Box.createVerticalStrut(14));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        UiKit.GhostButton refresh = new UiKit.GhostButton("刷新版本");
        refresh.setIcon(Icons.of(Icons.Kind.REFRESH, 15));
        launchBtn.setIcon(Icons.of(Icons.Kind.PLAY, 15));
        launchBtn.setPreferredSize(new Dimension(150, 42));
        launchBtn.addActionListener(e -> doLaunch());
        refresh.addActionListener(e -> reload());
        actions.add(launchBtn);
        actions.add(refresh);
        card.add(actions);

        JPanel prog = new JPanel(new BorderLayout(0, 4));
        prog.setOpaque(false);
        prog.setAlignmentX(Component.LEFT_ALIGNMENT);
        prog.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        prog.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        bar.setVisible(false);
        prog.add(bar, BorderLayout.NORTH);
        prog.add(phaseLabel, BorderLayout.SOUTH);
        card.add(prog);

        center.add(card);
        center.add(Box.createVerticalStrut(16));

        // ---- 日志 ----
        UiKit.RoundPanel logPanel = new UiKit.RoundPanel(16, Theme.surface(), Theme.border());
        logPanel.setLayout(new BorderLayout());
        logPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        logPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        logPanel.add(UiKit.label("启动日志", 12), BorderLayout.NORTH);

        log.setEditable(false);
        log.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        log.setBackground(Theme.surface());
        log.setForeground(Theme.text2());
        log.setText("[就绪] 唐辰L启动器 · Windows 版\n");
        JScrollPane sp = Modern.slim(new JScrollPane(log));
        sp.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        sp.getViewport().setBackground(Theme.surface());
        logPanel.add(sp, BorderLayout.CENTER);
        center.add(logPanel);

        add(center, BorderLayout.CENTER);
    }

    public void reload() {
        List<VersionInfo> list = VersionScanner.scan();
        versionList.clear();
        versionList.addAll(list);
        java.util.List<String> labels = new java.util.ArrayList<>();
        for (VersionInfo v : list) labels.add(v.id + "   ·   " + v.type);
        versionBox.setItems(labels);

        if (!GameDir.exists()) {
            summary.setForeground(Theme.danger());
            summary.setText("未找到 .minecraft —— 请到「设置」指定游戏目录");
            append("[提示] 当前目录：" + GameDir.get().getAbsolutePath());
            return;
        }
        summary.setForeground(Theme.muted());
        summary.setText("已找到 " + list.size() + " 个版本 · " + GameDir.get().getAbsolutePath());

        String last = Settings.lastVersion();
        int pick = 0;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id.equals(last)) { pick = i; break; }
        }
        if (!list.isEmpty()) {
            versionBox.setSelectedIndex(pick);
            describe(list.get(pick));
        }
        append("[扫描] 发现 " + list.size() + " 个已安装版本");
    }

    private void describe(VersionInfo v) {
        versionBig.setText(v.id);
        typeBadge.setText("· " + v.type);
        try {
            VersionJson j = VersionJson.load(v.json);
            summary.setForeground(Theme.muted());
            summary.setText("需要 Java " + j.requiredJava + " · 主类 " + j.mainClass);
        } catch (Exception e) {
            summary.setText("版本文件读取失败：" + e.getMessage());
            summary.setForeground(Theme.danger());
        }
    }

    private void doLaunch() {
        if (worker != null && worker.isAlive()) {
            append("[提示] 正在启动中，请稍候…");
            return;
        }
        int sel = versionBox.getSelectedIndex();
        final VersionInfo v = (sel >= 0 && sel < versionList.size()) ? versionList.get(sel) : null;
        if (v == null) { append("[错误] 没有可启动的版本"); return; }

        File json = v.json;
        int required = 8;
        try { required = VersionJson.load(json).requiredJava; }
        catch (Exception e) { append("[错误] 版本文件损坏：" + e.getMessage()); return; }

        List<JavaFinder.Java> javas = JavaFinder.findAll();
        if (javas.isEmpty()) {
            append("[错误] 没有检测到 Java，请安装 JRE 并确保在 PATH 或 JAVA_HOME 中");
            JOptionPane.showMessageDialog(this, "未检测到 Java 运行时\n请安装 JRE 17+");
            return;
        }
        String saved = Settings.javaPath();
        JavaFinder.Java chosen = null;
        for (JavaFinder.Java j : javas) if (j.path.equals(saved)) { chosen = j; break; }
        if (chosen == null) chosen = JavaFinder.pick(javas, required);
        if (chosen == null) { append("[错误] 没有可用的 Java"); return; }

        append("[Java] 使用 " + chosen);
        if (chosen.major < required) {
            append("[警告] 该版本要求 Java " + required + "，当前仅 " + chosen.major + "，可能无法启动");
        } else if (required <= 8 && chosen.major > 8) {
            append("[提示] 旧版本（如 1.8.9）建议使用 Java 8，当前 Java " + chosen.major + " 可能不兼容");
        }

        final JavaFinder.Java useJava = chosen;
        final LaunchOptions opts = new LaunchOptions();
        opts.javaPath = useJava.path;
        opts.maxMemoryMb = Settings.maxMemory();
        opts.minMemoryMb = Settings.minMemory();
        opts.jvmArgs = Settings.jvmArgs();
        opts.playerName = Settings.playerName();
        opts.downloadAssets = Settings.downloadAssets();

        Settings.setLastVersion(v.id);
        setBusy(true);
        append("[启动] " + v.id + " → " + GameDir.get().getAbsolutePath());

        worker = new Thread(() -> {
            try {
                LaunchPipeline pipeline = new LaunchPipeline(GameDir.get(), v.id, opts,
                        new LaunchPipeline.Listener() {
                            @Override public void phase(String title, int done, int total) {
                                SwingUtilities.invokeLater(() -> {
                                    phaseLabel.setText(total > 1 ? title + " " + done + "/" + total : title);
                                    if (total > 1) { bar.setIndeterminate(false); bar.setMaximum(total); bar.setValue(done); }
                                    else bar.setIndeterminate(true);
                                });
                            }

                            @Override public void log(String line) {
                                SwingUtilities.invokeLater(() -> append(line));
                            }
                        });
                Process p = pipeline.run();
                SwingUtilities.invokeLater(() -> {
                    phaseLabel.setText("游戏运行中");
                    append("[完成] 游戏已启动，退出后日志结束");
                });
                int code = p.waitFor();
                SwingUtilities.invokeLater(() -> append("[退出] 进程结束，退出码 " + code));
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    append("[失败] " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
                    Throwable c = ex.getCause();
                    if (c != null) append("      原因：" + c.getMessage());
                });
            } finally {
                SwingUtilities.invokeLater(() -> setBusy(false));
            }
        }, "launch-worker");
        worker.setDaemon(true);
        worker.start();
    }

    private void setBusy(boolean busy) {
        launchBtn.setEnabled(!busy);
        versionBox.setEnabled(!busy);
        bar.setVisible(busy);
        if (!busy) { bar.setIndeterminate(false); }
    }

    private void append(String line) {
        log.append(line + "\n");
        log.setCaretPosition(log.getDocument().getLength());
    }
}
