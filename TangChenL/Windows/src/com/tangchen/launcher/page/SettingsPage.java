package com.tangchen.launcher.page;

import com.tangchen.launcher.core.GameDir;
import com.tangchen.launcher.core.JavaFinder;
import com.tangchen.launcher.core.Settings;
import com.tangchen.launcher.ui.Theme;
import com.tangchen.launcher.ui.Modern;
import com.tangchen.launcher.ui.UiKit;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.List;

/** 设置：目录 / 账户 / 内存 / Java / 参数 / 主题（均持久化） */
public class SettingsPage extends JPanel {

    private final JTextField dirField = new JTextField(GameDir.get().getAbsolutePath());
    private final JTextField nameField = new JTextField(Settings.playerName());
    private final JTextField javaField = new JTextField(
            Settings.javaPath().isEmpty() ? "自动选择" : Settings.javaPath());
    private final JTextField jvmField = new JTextField(Settings.jvmArgs());
    private final JSlider memSlider = Modern.slider(512, 32768, Settings.maxMemory());
    private final JLabel memVal = UiKit.label(Settings.maxMemory() + " MB", 13);
    private final Modern.RoundCheckBox assetsBox =
            new Modern.RoundCheckBox("启动前下载资源文件", Settings.downloadAssets());

    public SettingsPage(Runnable onThemeChange) {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.bg());
        setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));
        add(UiKit.title("设置", 26), BorderLayout.NORTH);

        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));

        // 游戏目录
        wrap.add(row("游戏目录", dirField, "浏览", () -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File f = fc.getSelectedFile();
                GameDir.set(f);
                dirField.setText(f.getAbsolutePath());
            }
        }));
        wrap.add(Box.createVerticalStrut(10));

        // 玩家名
        wrap.add(row("玩家名", nameField, "保存", () -> {
            Settings.setPlayerName(nameField.getText().trim());
            info("玩家名已保存：" + Settings.playerName());
        }));
        wrap.add(Box.createVerticalStrut(10));

        // 内存
        UiKit.RoundPanel mem = card("最大内存", "建议 4096–8192 MB；超过物理内存会导致卡顿", 132);
        memSlider.addChangeListener(e -> {
            memVal.setText(memSlider.getValue() + " MB");
            Settings.setMaxMemory(memSlider.getValue());
        });
        JPanel memRow = new JPanel(new BorderLayout(12, 0));
        memRow.setOpaque(false);
        memRow.add(memSlider, BorderLayout.CENTER);
        memRow.add(memVal, BorderLayout.EAST);
        mem.add(memRow, BorderLayout.CENTER);
        wrap.add(mem);
        wrap.add(Box.createVerticalStrut(10));

        // Java
        wrap.add(row("Java 路径", javaField, "检测", this::detectJava));
        wrap.add(Box.createVerticalStrut(10));

        // JVM 参数
        wrap.add(row("JVM 参数", jvmField, "保存", () -> {
            Settings.setJvmArgs(jvmField.getText().trim());
            info("JVM 参数已保存");
        }));
        wrap.add(Box.createVerticalStrut(10));

        // 其它
        UiKit.RoundPanel misc = card("其它", "启动行为与外观", 176);
        assetsBox.addActionListener(e -> Settings.setDownloadAssets(assetsBox.isSelected()));

        UiKit.GhostButton theme = new UiKit.GhostButton(Theme.dark ? "切换到浅色" : "切换到深色");
        theme.addActionListener(e -> { Theme.dark = !Theme.dark; onThemeChange.run(); });

        JPanel miscRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        miscRow.setOpaque(false);
        miscRow.add(assetsBox);
        miscRow.add(theme);
        misc.add(miscRow, BorderLayout.CENTER);
        wrap.add(misc);

        JScrollPane sp = Modern.slim(new JScrollPane(wrap));

        sp.getVerticalScrollBar().setUnitIncrement(18);
        add(sp, BorderLayout.CENTER);
    }

    // ---------------- Java 检测 ----------------
    private void detectJava() {
        javaField.setText("检测中…");
        new Thread(() -> {
            List<JavaFinder.Java> list = JavaFinder.findAll();
            SwingUtilities.invokeLater(() -> {
                if (list.isEmpty()) {
                    javaField.setText("");
                    info("未检测到 Java\n请安装 JRE 17+ 或设置 JAVA_HOME");
                    return;
                }
                String[] items = new String[list.size()];
                for (int i = 0; i < list.size(); i++) items[i] = list.get(i).toString();
                Object sel = JOptionPane.showInputDialog(this, "选择要使用的 Java：",
                        "Java 检测", JOptionPane.QUESTION_MESSAGE, null, items, items[0]);
                if (sel == null) { javaField.setText(Settings.javaPath()); return; }
                int idx = java.util.Arrays.asList(items).indexOf(sel);
                if (idx >= 0) {
                    Settings.setJavaPath(list.get(idx).path);
                    javaField.setText(list.get(idx).path);
                    info("已选择 " + sel);
                }
            });
        }, "java-detect").start();
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }

    private UiKit.RoundPanel card(String title, String desc, int height) {
        UiKit.RoundPanel p = new UiKit.RoundPanel(16, Theme.surface(), Theme.border());
        p.setLayout(new BorderLayout(0, 10));
        p.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(UiKit.title(title, 15));
        top.add(Box.createVerticalStrut(3));
        top.add(UiKit.label(desc, 12));
        p.add(top, BorderLayout.NORTH);
        return p;
    }

    private UiKit.RoundPanel row(String label, JTextField field, String btn, Runnable action) {
        UiKit.RoundPanel p = new UiKit.RoundPanel(16, Theme.surface(), Theme.border());
        p.setLayout(new BorderLayout(12, 0));
        p.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JLabel l = UiKit.label(label, 13);
        l.setPreferredSize(new Dimension(84, 20));
        field.setFont(UiKit.font(13));
        field.setBackground(Theme.surface2());
        field.setForeground(Theme.text());
        field.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        UiKit.GhostButton b = new UiKit.GhostButton(btn);
        b.setPreferredSize(new Dimension(72, 34));
        b.addActionListener(e -> action.run());

        p.add(l, BorderLayout.WEST);
        p.add(field, BorderLayout.CENTER);
        p.add(b, BorderLayout.EAST);
        return p;
    }
}
