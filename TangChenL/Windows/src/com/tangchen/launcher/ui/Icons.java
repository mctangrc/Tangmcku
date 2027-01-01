package com.tangchen.launcher.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

/** 自绘矢量图标（不依赖位图资源，任意缩放清晰） */
public final class Icons {

    public enum Kind { PLAY, LIST, DOWNLOAD, GEAR, REFRESH, FOLDER, TRASH, SUN, MOON, CHECK }

    private Icons() {}

    public static Icon of(Kind kind, int size, Color color) {
        return new VectorIcon(kind, size, color);
    }

    public static Icon of(Kind kind, int size) {
        return new VectorIcon(kind, size, null);
    }

    private static final class VectorIcon implements Icon {
        private final Kind kind;
        private final int size;
        private final Color fixed;

        VectorIcon(Kind kind, int size, Color fixed) {
            this.kind = kind; this.size = size; this.fixed = fixed;
        }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }

        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            float s = size;
            g2.scale(s / 24f, s / 24f);
            Color col = fixed != null ? fixed : (c != null ? c.getForeground() : Theme.muted());
            g2.setColor(col);
            g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (kind) {
                case PLAY: {
                    Path2D p = new Path2D.Float();
                    p.moveTo(8, 5); p.lineTo(19, 12); p.lineTo(8, 19); p.closePath();
                    g2.fill(p);
                    break;
                }
                case LIST: {
                    for (int i = 0; i < 3; i++) {
                        int yy = 7 + i * 5;
                        g2.fillOval(4, yy - 1, 3, 3);
                        g2.drawLine(11, yy, 20, yy);
                    }
                    break;
                }
                case DOWNLOAD: {
                    g2.drawLine(12, 4, 12, 15);
                    g2.drawLine(7, 10, 12, 15);
                    g2.drawLine(17, 10, 12, 15);
                    g2.drawLine(5, 20, 19, 20);
                    break;
                }
                case GEAR: {
                    g2.drawOval(8, 8, 8, 8);
                    for (int i = 0; i < 8; i++) {
                        double a = Math.PI / 4 * i;
                        int x1 = (int) (12 + Math.cos(a) * 8);
                        int y1 = (int) (12 + Math.sin(a) * 8);
                        int x2 = (int) (12 + Math.cos(a) * 10.5);
                        int y2 = (int) (12 + Math.sin(a) * 10.5);
                        g2.drawLine(x1, y1, x2, y2);
                    }
                    break;
                }
                case REFRESH: {
                    g2.drawArc(4, 4, 16, 16, 60, 250);
                    Path2D p = new Path2D.Float();
                    p.moveTo(18, 3); p.lineTo(18, 8); p.lineTo(13, 8); p.closePath();
                    g2.fill(p);
                    break;
                }
                case FOLDER: {
                    Path2D p = new Path2D.Float();
                    p.moveTo(3, 7); p.lineTo(10, 7); p.lineTo(12, 9);
                    p.lineTo(21, 9); p.lineTo(21, 19); p.lineTo(3, 19); p.closePath();
                    g2.draw(p);
                    break;
                }
                case TRASH: {
                    g2.drawLine(5, 7, 19, 7);
                    g2.drawLine(9, 7, 9, 4); g2.drawLine(15, 7, 15, 4);
                    g2.drawLine(9, 4, 15, 4);
                    g2.drawRoundRect(7, 7, 10, 13, 3, 3);
                    g2.drawLine(11, 11, 11, 16); g2.drawLine(14, 11, 14, 16);
                    break;
                }
                case SUN: {
                    g2.drawOval(9, 9, 6, 6);
                    for (int i = 0; i < 8; i++) {
                        double a = Math.PI / 4 * i;
                        int x1 = (int) (12 + Math.cos(a) * 7);
                        int y1 = (int) (12 + Math.sin(a) * 7);
                        int x2 = (int) (12 + Math.cos(a) * 9.5);
                        int y2 = (int) (12 + Math.sin(a) * 9.5);
                        g2.drawLine(x1, y1, x2, y2);
                    }
                    break;
                }
                case MOON: {
                    // 用两个圆求差集画月牙
                    java.awt.geom.Area outer = new java.awt.geom.Area(
                            new java.awt.geom.Ellipse2D.Float(4, 3, 15, 18));
                    java.awt.geom.Area inner = new java.awt.geom.Area(
                            new java.awt.geom.Ellipse2D.Float(9.5f, 1, 14, 17));
                    outer.subtract(inner);
                    g2.fill(outer);
                    break;
                }
                case CHECK: {
                    g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(5, 13, 10, 18);
                    g2.drawLine(10, 18, 19, 6);
                    break;
                }
                default: break;
            }
            g2.dispose();
        }
    }
}
