package com.tangchen.launcher.ui;

import com.tangchen.launcher.core.Settings;
import com.tangchen.launcher.page.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** 主窗口：左侧导航 + 顶部渐变条 + 内容区（带切页淡入） */
public class MainFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private JPanel sidebar = new JPanel();
    private JPanel header = new JPanel(new BorderLayout());
    private final JLabel pageTitle = new JLabel("开始游戏");
    private final String[] names = {"开始游戏", "版本管理", "下载中心", "安装游戏", "设置"};
    private final UiKit.NavItem[] navs = new UiKit.NavItem[5];
    private final Modern.FadeGlass fade = new Modern.FadeGlass();

    private HomePage home;
    private VersionsPage versions;
    private DownloadPage download;
    private InstallPage install;
    private SettingsPage settings;
    private int current = 0;

    public MainFrame() {
        super("唐辰L启动器");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 620));

        int[] b = Settings.windowBounds();
        if (b != null) {
            setBounds(b[0], b[1], b[2], b[3]);
        } else {
            setSize(1140, 756);
            setLocationRelativeTo(null);
        }

        setGlassPane(fade);
        getContentPane().setBackground(Theme.bg());
        setLayout(new BorderLayout());

        JPanel topBar = gradientBar();
        buildSidebar();
        buildHeader();
        buildPages();

        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        right.add(header, BorderLayout.NORTH);
        right.add(content, BorderLayout.CENTER);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(right, BorderLayout.CENTER);

        add(topBar, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(centerWrap, BorderLayout.CENTER);

        select(0, false);

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                Rectangle r = getBounds();
                Settings.setWindowBounds(r.x, r.y, r.width, r.height);
            }
        });
    }

    /** 顶部 2px 渐变条，提升精致度 */
    private JPanel gradientBar() {
        JPanel bar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Theme.ACCENT, getWidth(), 0,
                        new Color(0x4AA0FF)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 2));
        return bar;
    }

    private void buildSidebar() {
        sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.surface());
        sidebar.setPreferredSize(new Dimension(228, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 14, 16, 14));

        // 品牌区
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        brand.setOpaque(false);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JComponent mark = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int s = Math.min(getWidth(), getHeight());
                int[] xs = new int[6], ys = new int[6];
                for (int i = 0; i < 6; i++) {
                    double a = Math.toRadians(60 * i - 30);
                    xs[i] = (int) (s / 2.0 + Math.cos(a) * (s / 2.0 - 1));
                    ys[i] = (int) (s / 2.0 + Math.sin(a) * (s / 2.0 - 1));
                }
                g2.setPaint(new GradientPaint(0, 0, Theme.ACCENT, s, s, Theme.ACCENT_D));
                g2.fillPolygon(xs, ys, 6);
                g2.setColor(new Color(0x0A1A11));
                g2.setFont(UiKit.bold(Math.max(11, s / 2)));
                FontMetrics fm = g2.getFontMetrics();
                String t = "唐";
                g2.drawString(t, (s - fm.stringWidth(t)) / 2,
                        (s - fm.getHeight()) / 2 + fm.getAscent() - 1);
                g2.dispose();
            }
        };
        mark.setPreferredSize(new Dimension(28, 28));
        brand.add(mark);
        brand.add(UiKit.title("唐辰L启动器", 15));
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(4));

        JLabel ver = UiKit.label("Windows 版 · v1.0", 11);
        ver.setAlignmentX(Component.LEFT_ALIGNMENT);
        ver.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));
        sidebar.add(ver);
        sidebar.add(Box.createVerticalStrut(20));

        Icons.Kind[] kinds = {Icons.Kind.PLAY, Icons.Kind.LIST,
                Icons.Kind.DOWNLOAD, Icons.Kind.FOLDER, Icons.Kind.GEAR};
        for (int i = 0; i < names.length; i++) {
            final int idx = i;
            UiKit.NavItem item = new UiKit.NavItem(names[i], Icons.of(kinds[i], 17));
            item.setAlignmentX(Component.LEFT_ALIGNMENT);
            item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            item.addActionListener(e -> select(idx, true));
            navs[i] = item;
            sidebar.add(item);
            sidebar.add(Box.createVerticalStrut(3));
        }

        sidebar.add(Box.createVerticalGlue());
        JLabel foot = UiKit.label("自研核心 · 离线可启动", 10);
        foot.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(foot);

    }

    private void buildHeader() {
        header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(16, 28, 2, 28));
        pageTitle.setFont(UiKit.bold(14));
        pageTitle.setForeground(Theme.muted());
        header.add(pageTitle, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);
        UiKit.IconGhost themeBtn = new UiKit.IconGhost(
                Theme.dark ? Icons.Kind.SUN : Icons.Kind.MOON);
        themeBtn.setToolTipText(Theme.dark ? "切换到浅色" : "切换到深色");
        themeBtn.addActionListener(e -> {
            Theme.dark = !Theme.dark;
            rebuild();
        });
        right.add(themeBtn);
        header.add(right, BorderLayout.EAST);
    }

    private void buildPages() {
        content.removeAll();
        content.setOpaque(false);
        home = new HomePage();
        versions = new VersionsPage();
        download = new DownloadPage();
        install = new InstallPage();
        settings = new SettingsPage(this::rebuild);
        content.add(home, "0");
        content.add(versions, "1");
        content.add(download, "2");
        content.add(install, "3");
        content.add(settings, "4");
        content.revalidate();
        content.repaint();
    }

    private void select(int idx, boolean animate) {
        current = idx;
        for (int i = 0; i < navs.length; i++) if (navs[i] != null) navs[i].setActive(i == idx);
        cards.show(content, String.valueOf(idx));
        pageTitle.setText(names[idx]);
        if (idx == 0 && home != null) home.reload();
        if (idx == 1 && versions != null) versions.reload();
        if (idx == 3 && install != null) install.refreshBaseVersions();
        if (animate) fade.fadeOut(170);
    }

    /** 主题切换后整体重建 */
    private void rebuild() {
        SwingUtilities.invokeLater(() -> {
            getContentPane().removeAll();
            setLayout(new BorderLayout());
            getContentPane().setBackground(Theme.bg());

            buildSidebar();
            buildHeader();
            buildPages();

            JPanel right = new JPanel(new BorderLayout());
            right.setOpaque(false);
            right.add(header, BorderLayout.NORTH);
            right.add(content, BorderLayout.CENTER);

            add(gradientBar(), BorderLayout.NORTH);
            add(sidebar, BorderLayout.WEST);
            add(right, BorderLayout.CENTER);
            select(current, true);
            revalidate();
            repaint();
        });
    }
}
