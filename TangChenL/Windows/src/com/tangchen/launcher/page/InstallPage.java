package com.tangchen.launcher.page;

import com.tangchen.launcher.core.*;
import com.tangchen.launcher.ui.Icons;
import com.tangchen.launcher.ui.Modern;
import com.tangchen.launcher.ui.Select;
import com.tangchen.launcher.ui.Theme;
import com.tangchen.launcher.ui.UiKit;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** 安装游戏：原版 + Fabric / Quilt / Forge 加载器 */
public class InstallPage extends JPanel {

    private static final String[] LOADERS = {"Fabric", "Quilt", "Forge", "NeoForge"};

    private final Select vanillaSelect = new Select();
    private final Select baseSelect = new Select();
    private final Select loaderSelect = new Select();
    private final Select loaderVersionSelect = new Select();
    private final UiKit.GhostButton loadBtn = new UiKit.GhostButton("加载版本");
    private final UiKit.PrimaryButton installVanillaBtn = new UiKit.PrimaryButton("安装原版");
    private final UiKit.PrimaryButton installLoaderBtn = new UiKit.PrimaryButton("安装加载器");

    private final JTextArea logArea = new JTextArea();
    private final JLabel status = UiKit.label("就绪", 12);
    private final JProgressBar bar = Modern.progress();

    private List<VanillaInstaller.RemoteVersion> vanillaList = new ArrayList<>();
    private volatile boolean busy;

    public InstallPage() {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.bg());
        setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(UiKit.title("安装游戏", 26), BorderLayout.WEST);
        head.add(UiKit.label("原版 · Fabric · Quilt · Forge", 12), BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        // ---- 原版 ----
        UiKit.RoundPanel vanillaCard = card();
        vanillaCard.add(UiKit.label("原版 Minecraft", 13), BorderLayout.NORTH);
        JPanel vRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        vRow.setOpaque(false);
        vanillaSelect.setPreferredSize(new Dimension(300, 38));
        vanillaSelect.setPlaceholder("点击加载版本列表");
        loadBtn.setPreferredSize(new Dimension(110, 38));
        loadBtn.addActionListener(e -> loadManifest());
        installVanillaBtn.setPreferredSize(new Dimension(130, 38));
        installVanillaBtn.addActionListener(e -> doInstallVanilla());
        vRow.add(vanillaSelect);
        vRow.add(loadBtn);
        vRow.add(installVanillaBtn);
        vanillaCard.add(vRow, BorderLayout.CENTER);
        top.add(vanillaCard);
        top.add(Box.createVerticalStrut(12));

        // ---- 加载器 ----
        UiKit.RoundPanel loaderCard = card();
        loaderCard.add(UiKit.label("加载器（需先有对应原版版本）", 13), BorderLayout.NORTH);
        JPanel lRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        lRow.setOpaque(false);
        baseSelect.setPreferredSize(new Dimension(180, 38));
        baseSelect.setPlaceholder("基础版本");
        loaderSelect.setItems(Arrays.asList(LOADERS));
        loaderSelect.setSelectedIndex(0);
        loaderSelect.setPreferredSize(new Dimension(130, 38));
        loaderVersionSelect.setPreferredSize(new Dimension(180, 38));
        loaderVersionSelect.setPlaceholder("加载器版本");
        UiKit.GhostButton queryBtn = new UiKit.GhostButton("查询");
        queryBtn.setPreferredSize(new Dimension(90, 38));
        queryBtn.addActionListener(e -> queryLoaderVersions());
        installLoaderBtn.setPreferredSize(new Dimension(140, 38));
        installLoaderBtn.addActionListener(e -> doInstallLoader());

        lRow.add(baseSelect);
        lRow.add(loaderSelect);
        lRow.add(loaderVersionSelect);
        lRow.add(queryBtn);
        lRow.add(installLoaderBtn);
        loaderCard.add(lRow, BorderLayout.CENTER);
        top.add(loaderCard);

        add(top, BorderLayout.NORTH);

        // ---- 日志 ----
        UiKit.RoundPanel logPanel = new UiKit.RoundPanel(14, Theme.surface(), Theme.border());
        logPanel.setLayout(new BorderLayout());
        logPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        logPanel.add(UiKit.label("安装日志", 12), BorderLayout.NORTH);
        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        logArea.setBackground(Theme.surface());
        logArea.setForeground(Theme.text2());
        logArea.setText("[就绪] 选择版本后点安装\n");
        JScrollPane sp = Modern.slim(new JScrollPane(logArea));
        logPanel.add(sp, BorderLayout.CENTER);
        add(logPanel, BorderLayout.CENTER);

        // ---- 状态 ----
        JPanel bottom = new JPanel(new BorderLayout(10, 6));
        bottom.setOpaque(false);
        bar.setVisible(false);
        bar.setPreferredSize(new Dimension(0, 5));
        bottom.add(bar, BorderLayout.NORTH);
        bottom.add(status, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refreshBaseVersions();
    }

    private UiKit.RoundPanel card() {
        UiKit.RoundPanel p = new UiKit.RoundPanel(16, Theme.surface(), Theme.border());
        p.setLayout(new BorderLayout(0, 10));
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
        return p;
    }

    public void refreshBaseVersions() {
        List<String> ids = new ArrayList<>();
        for (VersionInfo v : VersionScanner.scan()) ids.add(v.id);
        baseSelect.setItems(ids);
        if (!ids.isEmpty()) baseSelect.setSelectedIndex(0);
    }

    private void loadManifest() {
        if (busy) return;
        busy = true;
        setStatus("正在获取官方版本列表…", false);
        bar.setVisible(true);
        bar.setIndeterminate(true);
        new Thread(() -> {
            try {
                List<VanillaInstaller.RemoteVersion> list = VanillaInstaller.manifest("release");
                vanillaList = list;
                List<String> labels = new ArrayList<>();
                for (int i = 0; i < Math.min(60, list.size()); i++) {
                    labels.add(list.get(i).id);
                }
                SwingUtilities.invokeLater(() -> {
                    vanillaSelect.setItems(labels);
                    if (!labels.isEmpty()) vanillaSelect.setSelectedIndex(0);
                    setStatus("已获取 " + list.size() + " 个正式版本（显示最近 60 个）", true);
                });
            } catch (Exception ex) {
                setStatus("获取失败：" + ex.getMessage(), false);
            } finally {
                busy = false;
                SwingUtilities.invokeLater(() -> { bar.setVisible(false); bar.setIndeterminate(false); });
            }
        }, "manifest").start();
    }

    private void doInstallVanilla() {
        String id = vanillaSelect.getSelectedItem();
        if (id == null) { setStatus("请先点「加载版本」并选择版本", false); return; }
        runInstalling("安装原版 " + id, () -> {
            VanillaInstaller.install(GameDir.get(), id, this::append);
            logArea.append("完成：" + id + "\n");
            SwingUtilities.invokeLater(this::refreshBaseVersions);
        });
    }

    private void queryLoaderVersions() {
        String base = baseSelect.getSelectedItem();
        int li = loaderSelect.getSelectedIndex();
        if (base == null) { setStatus("请先选择一个基础版本", false); return; }
        String loader = LOADERS[Math.max(li, 0)];
        setStatus("正在查询 " + loader + " 版本…", false);
        new Thread(() -> {
            try {
                List<String> vs = new ArrayList<>();
                if ("Fabric".equals(loader)) {
                    for (LoaderInstaller.FabricVersion v : LoaderInstaller.fabricVersions(base)) {
                        vs.add(v.loader);
                    }
                } else if ("Quilt".equals(loader)) {
                    vs = LoaderInstaller.quiltLoaders(base);
                } else if ("Forge".equals(loader)) {
                    for (ForgeInstaller.ForgeVersion v : ForgeInstaller.versions(base)) {
                        vs.add(v.forge);
                    }
                } else {
                    SwingUtilities.invokeLater(() ->
                            setStatus("NeoForge 安装尚未接入", false));
                    return;
                }
                final List<String> result = vs;
                SwingUtilities.invokeLater(() -> {
                    if (result.isEmpty()) {
                        setStatus(loader + " 没有支持 " + base + " 的版本", false);
                        return;
                    }
                    loaderVersionSelect.setItems(result);
                    loaderVersionSelect.setSelectedIndex(0);
                    setStatus(loader + " 可用 " + result.size() + " 个版本", true);
                });
            } catch (Exception ex) {
                setStatus("查询失败：" + ex.getMessage(), false);
            }
        }, "loader-query").start();
    }

    private void doInstallLoader() {
        String base = baseSelect.getSelectedItem();
        String loaderVer = loaderVersionSelect.getSelectedItem();
        int li = loaderSelect.getSelectedIndex();
        if (base == null || loaderVer == null) {
            setStatus("请先选择基础版本并查询加载器版本", false);
            return;
        }
        final String loader = LOADERS[Math.max(li, 0)];
        runInstalling("安装 " + loader + " " + loaderVer, () -> {
            String javaPath = pickJava();
            if (javaPath == null) throw new IllegalStateException("找不到可用的 Java");
            String id;
            if ("Fabric".equals(loader)) {
                id = LoaderInstaller.installFabric(GameDir.get(), base, loaderVer,
                        s -> append(s), this::append);
            } else if ("Quilt".equals(loader)) {
                id = LoaderInstaller.installQuilt(GameDir.get(), base, loaderVer,
                        s -> append(s), this::append);
            } else if ("Forge".equals(loader)) {
                id = ForgeInstaller.install(GameDir.get(), base, loaderVer, javaPath,
                        this::append);
            } else {
                throw new IllegalStateException("NeoForge 尚未接入");
            }
            append("完成：" + id);
            SwingUtilities.invokeLater(() -> {
                refreshBaseVersions();
                JOptionPane.showMessageDialog(this,
                        "安装完成：" + id + "\n可到「开始游戏」里选择并启动");
            });
        });
    }

    private String pickJava() {
        List<JavaFinder.Java> all = JavaFinder.findAll();
        JavaFinder.Java j = JavaFinder.pick(all, 17);
        return j == null ? null : j.path;
    }

    private interface Task { void run() throws Exception; }

    private void runInstalling(String title, Task task) {
        if (busy) return;
        busy = true;
        installVanillaBtn.setEnabled(false);
        installLoaderBtn.setEnabled(false);
        setStatus(title + " 进行中…", false);
        bar.setVisible(true);
        bar.setIndeterminate(true);
        append("==== " + title + " ====");
        new Thread(() -> {
            try {
                task.run();
                setStatus(title + " 完成", true);
            } catch (Exception ex) {
                append("[失败] " + ex.getMessage());
                setStatus("失败：" + ex.getMessage(), false);
            } finally {
                busy = false;
                SwingUtilities.invokeLater(() -> {
                    installVanillaBtn.setEnabled(true);
                    installLoaderBtn.setEnabled(true);
                    bar.setVisible(false);
                    bar.setIndeterminate(false);
                });
            }
        }, "install-task").start();
    }

    private void setStatus(String text, boolean ok) {
        SwingUtilities.invokeLater(() -> {
            status.setText(text);
            status.setForeground(ok ? Theme.ACCENT : Theme.muted());
        });
    }

    private void append(String line) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(line + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
}
