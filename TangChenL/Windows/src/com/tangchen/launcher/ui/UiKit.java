package com.tangchen.launcher.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** 一组轻量的自定义绘制组件，让 Swing 看起来像现代桌面应用 */
public final class UiKit {
    private UiKit() {}

    public static final String FONT_FAMILY;

    static {
        String[] prefer = {"Microsoft YaHei UI", "Microsoft YaHei", "PingFang SC",
                           "Noto Sans CJK SC", "Dialog"};
        String found = "Dialog";
        java.util.List<String> avail = java.util.Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String f : prefer) {
            if (avail.contains(f)) { found = f; break; }
        }
        FONT_FAMILY = found;
    }

    public static Font font(int size) { return new Font(FONT_FAMILY, Font.PLAIN, size); }
    public static Font bold(int size) { return new Font(FONT_FAMILY, Font.BOLD, size); }

    /** 圆角面板 */
    public static class RoundPanel extends JPanel {
        private final int radius;
        private Color fill;
        private Color stroke;

        public RoundPanel(int radius, Color fill, Color stroke) {
            this.radius = radius;
            this.fill = fill;
            this.stroke = stroke;
            setOpaque(false);
        }

        public void setFill(Color c) { this.fill = c; repaint(); }
        public void setStroke(Color c) { this.stroke = c; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            if (stroke != null) {
                g2.setColor(stroke);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** 主按钮（强调色渐变） */
    public static class PrimaryButton extends JButton {
        public PrimaryButton(String text) {
            super(text);
            setForeground(new Color(0x04120A));
            setFont(bold(14));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(160, 42));
            setBorder(new EmptyBorder(0, 18, 0, 18));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, Theme.ACCENT, w, h, Theme.ACCENT_D));
            g2.fillRoundRect(0, 0, w, h, 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** 次级按钮 */
    public static class GhostButton extends JButton {
        public GhostButton(String text) {
            super(text);
            setForeground(Theme.text());
            setFont(font(13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(120, 38));
            setBorder(new EmptyBorder(0, 16, 0, 16));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.surface());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 11, 11);
            g2.setColor(getModel().isRollover() ? Theme.ACCENT : Theme.border());
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 11, 11);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** 侧边栏导航项 */
    public static class NavItem extends JButton {
        private boolean active;

        public NavItem(String text, Icon icon) {
            super(text);
            setIcon(icon);
            setIconTextGap(10);
            setHorizontalAlignment(SwingConstants.LEFT);
            setForeground(Theme.muted());
            setFont(font(14));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(0, 14, 0, 14));
            setPreferredSize(new Dimension(196, 40));
        }

        public void setActive(boolean a) {
            active = a;
            setForeground(a ? Theme.text() : Theme.muted());
            setFont(a ? bold(14) : font(14));
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(Theme.surface2());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Theme.ACCENT);
                g2.fillRoundRect(0, 10, 3, getHeight() - 20, 3, 3);
            } else if (getModel().isRollover()) {
                g2.setColor(Theme.surface2());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** 仅图标的圆形幽灵按钮（主题切换等） */
    public static class IconGhost extends JButton {
        public IconGhost(Icons.Kind kind) {
            super(Icons.of(kind, 17));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(34, 34));
            setForeground(Theme.muted());
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(Theme.surface2());
            g2.fillRoundRect(0, 0, w, h, 10, 10);
            g2.setColor(getModel().isRollover() ? Theme.ACCENT : Theme.border());
            g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
            g2.dispose();
            setForeground(getModel().isRollover() ? Theme.ACCENT : Theme.muted());
            super.paintComponent(g);
        }
    }

    public static JLabel title(String text, int size) {
        JLabel l = new JLabel(text);
        l.setFont(bold(size));
        l.setForeground(Theme.text());
        return l;
    }

    public static JLabel label(String text, int size) {
        JLabel l = new JLabel(text);
        l.setFont(font(size));
        l.setForeground(Theme.muted());
        return l;
    }
}
