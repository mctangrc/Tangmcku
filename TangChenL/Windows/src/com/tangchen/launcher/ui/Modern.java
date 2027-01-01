package com.tangchen.launcher.ui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

/** 一组把 Swing 默认控件「现代化」的 UI 委托与容器 */
public final class Modern {

    private Modern() {}

    // ================= 细滚动条 =================
    public static class SlimScrollBar extends BasicScrollBarUI {
        @Override protected void configureScrollBarColors() {
            thumbColor = Theme.dark ? new Color(0x2E3A4B) : new Color(0xC7D4E3);
            trackColor = new Color(0, 0, 0, 0);
        }

        @Override protected JButton createDecreaseButton(int orientation) { return zero(); }
        @Override protected JButton createIncreaseButton(int orientation) { return zero(); }

        private JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }

        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !getThumbBounds().isEmpty() == false) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            int w = 6;
            int x = r.x + (r.width - w) / 2;
            g2.fillRoundRect(x, r.y + 2, w, Math.max(r.height - 4, 10), w, w);
            g2.dispose();
        }
    }

    /** 给任意 JScrollPane 装上细滚动条 */
    public static JScrollPane slim(JScrollPane sp) {
        JScrollBar v = sp.getVerticalScrollBar();
        JScrollBar h = sp.getHorizontalScrollBar();
        v.setUI(new SlimScrollBar());
        h.setUI(new SlimScrollBar());
        v.setUnitIncrement(16);
        for (JScrollBar b : new JScrollBar[]{v, h}) {
            b.setOpaque(false);
            b.setBackground(new Color(0, 0, 0, 0));
            b.setBorder(BorderFactory.createEmptyBorder());
        }
        // 右下角留白块也要透明，否则会出现一条白线
        JPanel corner = new JPanel();
        corner.setOpaque(false);
        sp.setCorner(ScrollPaneConstants.LOWER_RIGHT_CORNER, corner);
        sp.setOpaque(false);
        sp.setBackground(new Color(0, 0, 0, 0));
        sp.getViewport().setOpaque(false);
        sp.setBorder(null);
        sp.setViewportBorder(null);
        return sp;
    }

    // ================= 圆角进度条 =================
    public static class RoundProgressUI extends javax.swing.plaf.basic.BasicProgressBarUI {
        @Override protected Dimension getPreferredInnerHorizontal() {
            return new Dimension(200, 6);
        }

        @Override protected void paintDeterminate(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = c.getWidth(), h = c.getHeight();
            g2.setColor(Theme.surface2());
            g2.fillRoundRect(0, 0, w, h, h, h);

            int pct = (int) Math.round(progressBar.getPercentComplete() * w);
            if (pct > 0) {
                g2.setPaint(new GradientPaint(0, 0, Theme.ACCENT, Math.max(pct, 1), 0, Theme.ACCENT_D));
                g2.fillRoundRect(0, 0, Math.max(pct, h), h, h, h);
            }
            g2.dispose();
        }

        @Override protected void paintIndeterminate(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = c.getWidth(), h = c.getHeight();
            g2.setColor(Theme.surface2());
            g2.fillRoundRect(0, 0, w, h, h, h);

            int block = Math.max(w / 4, 40);
            long t = System.currentTimeMillis();
            int x = (int) ((t / 6) % (w + block)) - block;
            g2.setPaint(new GradientPaint(x, 0, new Color(0, 0, 0, 0), x + block / 2f, 0, Theme.ACCENT));
            g2.fillRoundRect(Math.max(x, 0), 0, block, h, h, h);
            g2.dispose();
        }
    }

    public static JProgressBar progress() {
        JProgressBar p = new JProgressBar();
        p.setUI(new RoundProgressUI());
        p.setBorderPainted(false);
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(200, 6));
        return p;
    }

    // ================= 细滑轨 =================
    public static class SlimSlider extends javax.swing.plaf.basic.BasicSliderUI {
        public SlimSlider(JSlider slider) { super(slider); }

        @Override public void paintTrack(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int h = 5;
            int y = trackRect.y + (trackRect.height - h) / 2;
            g2.setColor(Theme.surface2());
            g2.fillRoundRect(trackRect.x, y, trackRect.width, h, h, h);

            int cx = thumbRect.x + thumbRect.width / 2;
            int fill = Math.max(cx - trackRect.x, 0);
            if (fill > 0) {
                g2.setPaint(new GradientPaint(trackRect.x, 0, Theme.ACCENT,
                        trackRect.x + Math.max(fill, 1), 0, Theme.ACCENT_D));
                g2.fillRoundRect(trackRect.x, y, fill, h, h, h);
            }
            g2.dispose();
        }

        @Override public void paintThumb(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int cx = thumbRect.x + thumbRect.width / 2;
            int cy = thumbRect.y + thumbRect.height / 2;
            g2.setColor(Theme.dark ? new Color(0x0B0F15) : new Color(0xFFFFFF));
            g2.fillOval(cx - 8, cy - 8, 16, 16);
            g2.setColor(Theme.ACCENT);
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawOval(cx - 8, cy - 8, 16, 16);
            g2.dispose();
        }

        @Override protected Dimension getThumbSize() {
            return new Dimension(18, 18);
        }
    }

    public static JSlider slider(int min, int max, int value) {
        JSlider s = new JSlider(min, max, value);
        s.setOpaque(false);
        s.setUI(new SlimSlider(s));
        s.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
        return s;
    }

    // ================= 圆角复选框 =================
    public static class RoundCheckBox extends JCheckBox {
        public RoundCheckBox(String text, boolean selected) {
            super(text, selected);
            setOpaque(false);
            setFont(UiKit.font(13));
            setForeground(Theme.text2());
            setIcon(new BoxIcon(false));
            setSelectedIcon(new BoxIcon(true));
            setIconTextGap(9);
            setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFocusPainted(false);
        }

        private static final class BoxIcon implements Icon {
            private final boolean checked;
            BoxIcon(boolean checked) { this.checked = checked; }
            @Override public int getIconWidth() { return 18; }
            @Override public int getIconHeight() { return 18; }
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                if (checked) {
                    g2.setPaint(new GradientPaint(0, 0, Theme.ACCENT, 18, 18, Theme.ACCENT_D));
                    g2.fillRoundRect(0, 0, 18, 18, 6, 6);
                    g2.setColor(new Color(0x04120A));
                    g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(4, 9, 8, 13);
                    g2.drawLine(8, 13, 14, 5);
                } else {
                    g2.setColor(Theme.surface2());
                    g2.fillRoundRect(0, 0, 18, 18, 6, 6);
                    g2.setColor(Theme.border());
                    g2.drawRoundRect(0, 0, 17, 17, 6, 6);
                }
                g2.dispose();
            }
        }
    }

    // ================= 页面切换淡入 =================
    public static class FadeGlass extends JPanel {
        private float alpha = 0f;
        private Timer timer;

        public FadeGlass() {
            setOpaque(false);
        }

        public void fadeOut(int ms) {
            if (timer != null) timer.stop();
            alpha = 1f;
            setVisible(true);
            long start = System.currentTimeMillis();
            timer = new Timer(16, e -> {
                float t = (System.currentTimeMillis() - start) / (float) ms;
                if (t >= 1f) {
                    alpha = 0f;
                    setVisible(false);
                    ((Timer) e.getSource()).stop();
                } else {
                    alpha = 1f - t;
                }
                repaint();
            });
            timer.start();
        }

        @Override protected void paintComponent(Graphics g) {
            if (alpha <= 0f) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.85f));
            g2.setColor(Theme.bg());
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }
}
