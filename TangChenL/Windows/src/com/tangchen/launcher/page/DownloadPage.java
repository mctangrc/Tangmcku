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

/** 下载中心：Modrinth 搜索 + 一键安装到对应目录 */
public class DownloadPage extends JPanel {

    private static final String[] TYPES = {"mod", "resourcepack", "shader", "modpack"};
    private static final String[] TYPE_LABELS = {"模组 Mod", "资源包", "光影", "整合包"};
    private static final String[] LOADERS = {"", "fabric", "forge", "quilt", "neoforge"};
    private static final String[] LOADER_LABELS = {"不限加载器", "Fabric", "Forge", "Quilt", "NeoForge"};

    private final JTextField searchField = new JTextField();
    private final Select typeSelect = new Select();
    private final Select versionSelect = new Select();
    private final Select loaderSelect = new Select();
    private final JPanel resultList = new JPanel();
    private final JLabel status = UiKit.label("输入关键词后点「搜索」", 12);
    private final JProgressBar bar = Modern.progress();
    private final UiKit.GhostButton searchBtn = new UiKit.GhostButton("搜索");

    private volatile boolean busy;

    public DownloadPage() {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.bg());
        setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(UiKit.title("下载中心", 26), BorderLayout.WEST);
        head.add(UiKit.label("Modrinth 公开源 · CommonJS 无密钥", 12), BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        // ---------- 搜索区 ----------
        JPanel searchCard = new JPanel();
        searchCard.setOpaque(false);
        searchCard.setLayout(new BoxLayout(searchCard, BoxLayout.Y_AXIS));

        UiKit.RoundPanel row1 = new UiKit.RoundPanel(16, Theme.surface(), Theme.border());
        row1.setLayout(new BorderLayout(10, 0));
        row1.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        row1.setAlignmentX(Component.LEFT_ALIGNMENT);
        row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

        searchField.setFont(UiKit.font(14));
        searchField.setBackground(Theme.surface2());
        searchField.setForeground(Theme.text());
        searchField.setCaretColor(Theme.ACCENT);
        searchField.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        searchField.addActionListener(e -> doSearch());

        typeSelect.setItems(Arrays.asList(TYPE_LABELS));
        typeSelect.setSelectedIndex(0);
        typeSelect.setPreferredSize(new Dimension(150, 38));
        typeSelect.setMaximumSize(new Dimension(150, 38));

        searchBtn.setIcon(Icons.of(Icons.Kind.DOWNLOAD, 15));
        searchBtn.setPreferredSize(new Dimension(96, 38));
        searchBtn.addActionListener(e -> doSearch());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(typeSelect);
        right.add(searchBtn);

        row1.add(searchField, BorderLayout.CENTER);
        row1.add(right, BorderLayout.EAST);
        searchCard.add(row1);
        searchCard.add(Box.createVerticalStrut(10));

        UiKit.RoundPanel row2 = new UiKit.RoundPanel(16, Theme.surface(), Theme.border());
        row2.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 10));
        row2.setBorder(BorderFactory.createEmptyBorder(4, 18, 4, 18));
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        versionSelect.setItems(versionLabels());
        versionSelect.setSelectedIndex(0);
        versionSelect.setPreferredSize(new Dimension(200, 36));
        loaderSelect.setItems(Arrays.asList(LOADER_LABELS));
        loaderSelect.setSelectedIndex(0);
        loaderSelect.setPreferredSize(new Dimension(150, 36));

        row2.add(UiKit.label("游戏版本", 13));
        row2.add(versionSelect);
        row2.add(UiKit.label("加载器", 13));
        row2.add(loaderSelect);
        searchCard.add(row2);

        add(searchCard, BorderLayout.NORTH);

        // ---------- 结果区 ----------
        resultList.setOpaque(false);
        resultList.setLayout(new BoxLayout(resultList, BoxLayout.Y_AXIS));
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(resultList, BorderLayout.NORTH);

        JScrollPane sp = Modern.slim(new JScrollPane(holder));
        sp.getViewport().setBackground(Theme.bg());
        add(sp, BorderLayout.CENTER);

        // ---------- 状态栏 ----------
        JPanel bottom = new JPanel(new BorderLayout(12, 6));
        bottom.setOpaque(false);
        bar.setVisible(false);
        bar.setPreferredSize(new Dimension(0, 5));
        bottom.add(bar, BorderLayout.NORTH);
        bottom.add(status, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private List<String> versionLabels() {
        List<String> out = new ArrayList<>();
        for (VersionInfo v : VersionScanner.scan()) out.add(v.id);
        if (out.isEmpty()) out.add("（未安装版本）");
        return out;
    }

    private String selectedType() {
        int i = typeSelect.getSelectedIndex();
        return (i >= 0 && i < TYPES.length) ? TYPES[i] : "mod";
    }

    private String selectedLoader() {
        int i = loaderSelect.getSelectedIndex();
        return (i >= 0 && i < LOADERS.length) ? LOADERS[i] : "";
    }

    private String selectedVersion() {
        String v = versionSelect.getSelectedItem();
        return v == null || v.startsWith("（") ? "" : v;
    }

    private File targetDir() {
        String type = selectedType();
        String sub;
        switch (type) {
            case "resourcepack": sub = "resourcepacks"; break;
            case "shader": sub = "shaderpacks"; break;
            case "modpack": sub = "modpacks"; break;
            default: sub = "mods";
        }
        return new File(GameDir.get(), sub);
    }

    private void doSearch() {
        if (busy) return;
        final String query = searchField.getText().trim();
        final String type = selectedType();
        busy = true;
        searchBtn.setEnabled(false);
        bar.setVisible(true);
        bar.setIndeterminate(true);
        status.setForeground(Theme.muted());
        status.setText("正在搜索「" + (query.isEmpty() ? "热门" : query) + "」…");

        new Thread(() -> {
            try {
                List<ModrinthApi.Project> list = ModrinthApi.search(query, type, 20);
                SwingUtilities.invokeLater(() -> render(list));
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    status.setForeground(Theme.danger());
                    status.setText("搜索失败：" + ex.getMessage());
                });
            } finally {
                SwingUtilities.invokeLater(() -> {
                    busy = false;
                    searchBtn.setEnabled(true);
                    bar.setVisible(false);
                    bar.setIndeterminate(false);
                });
            }
        }, "modrinth-search").start();
    }

    private void render(List<ModrinthApi.Project> list) {
        resultList.removeAll();
        if (list.isEmpty()) {
            status.setText("没有找到结果，换个关键词试试");
            resultList.revalidate();
            resultList.repaint();
            return;
        }
        status.setForeground(Theme.muted());
        status.setText("找到 " + list.size() + " 个结果 · 点「安装」直接下载到游戏目录");
        for (ModrinthApi.Project p : list) resultList.add(row(p));
        resultList.revalidate();
        resultList.repaint();
    }

    private JPanel row(ModrinthApi.Project p) {
        UiKit.RoundPanel card = new UiKit.RoundPanel(14, Theme.surface(), Theme.border());
        card.setLayout(new BorderLayout(14, 0));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        JLabel title = UiKit.title(p.title, 15);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel desc = UiKit.label(trim(p.description, 90), 12);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        String meta = "下载 " + fmt(p.downloads);
        if (!p.loaders.isEmpty()) meta += "  ·  " + String.join(" / ", head(p.loaders, 3));
        JLabel metaLabel = UiKit.label(meta, 11);
        metaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        text.add(title);
        text.add(Box.createVerticalStrut(3));
        text.add(desc);
        text.add(Box.createVerticalStrut(4));
        text.add(metaLabel);

        UiKit.GhostButton install = new UiKit.GhostButton("安装");
        install.setPreferredSize(new Dimension(84, 34));
        install.addActionListener(e -> doInstall(p, install));

        card.add(text, BorderLayout.CENTER);
        card.add(install, BorderLayout.EAST);
        return card;
    }

    private void doInstall(ModrinthApi.Project p, JButton btn) {
        if (busy) return;
        if ("modpack".equals(selectedType())) {
            status.setForeground(Theme.muted());
            status.setText("整合包安装需要解析 manifest，下一步接入");
            return;
        }
        busy = true;
        btn.setEnabled(false);
        bar.setVisible(true);
        bar.setIndeterminate(true);
        status.setForeground(Theme.muted());
        status.setText("正在安装 " + p.title + " …");

        final String ver = selectedVersion();
        final String loader = selectedLoader();
        final File dir = targetDir();

        new Thread(() -> {
            try {
                File out = ModrinthApi.install(p.slug, ver, loader, dir,
                        (done, total) -> SwingUtilities.invokeLater(() -> {
                            if (total > 0) {
                                bar.setIndeterminate(false);
                                bar.setMaximum((int) total);
                                bar.setValue((int) done);
                                status.setText("下载中 " + (done * 100 / total) + "%");
                            }
                        }),
                        line -> SwingUtilities.invokeLater(() -> status.setText(line)));
                SwingUtilities.invokeLater(() -> {
                    status.setForeground(Theme.ACCENT);
                    status.setText("已安装到 " + out.getParentFile().getName() + "/" + out.getName());
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    status.setForeground(Theme.danger());
                    status.setText("安装失败：" + ex.getMessage());
                });
            } finally {
                SwingUtilities.invokeLater(() -> {
                    busy = false;
                    btn.setEnabled(true);
                    bar.setVisible(false);
                    bar.setIndeterminate(false);
                });
            }
        }, "modrinth-install").start();
    }

    private static String trim(String s, int n) {
        if (s == null) return "";
        return s.length() <= n ? s : s.substring(0, n) + "…";
    }

    private static List<String> head(List<String> list, int n) {
        return list.size() <= n ? list : list.subList(0, n);
    }

    private static String fmt(long n) {
        if (n >= 100_000_000) return String.format("%.1f亿", n / 100_000_000.0);
        if (n >= 10_000) return String.format("%.1f万", n / 10_000.0);
        return String.valueOf(n);
    }
}
