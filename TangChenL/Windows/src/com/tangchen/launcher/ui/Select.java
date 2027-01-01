package com.tangchen.launcher.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/** 完全自绘的下拉选择器：不受 L&F 影响，深色下表现一致 */
public class Select extends JComponent {

    private final List<String> items = new ArrayList<>();
    private int selected = -1;
    private IntConsumer onChange;
    private boolean hover;
    private String placeholder = "请选择";

    public Select() {
        setPreferredSize(new Dimension(380, 40));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(UiKit.font(14));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            @Override public void mousePressed(MouseEvent e) { openPopup(); }
        });
    }

    public void setOnChange(IntConsumer c) { this.onChange = c; }
    public void setPlaceholder(String p) { this.placeholder = p; repaint(); }

    public void setItems(List<String> list) {
        items.clear();
        items.addAll(list);
        if (selected >= items.size()) selected = items.isEmpty() ? -1 : items.size() - 1;
        repaint();
    }

    public int getSelectedIndex() { return selected; }

    public void setSelectedIndex(int i) {
        if (i < -1 || i >= items.size()) return;
        selected = i;
        repaint();
        if (onChange != null) onChange.accept(i);
    }

    public String getSelectedItem() {
        return (selected >= 0 && selected < items.size()) ? items.get(selected) : null;
    }

    private void openPopup() {
        if (items.isEmpty()) return;
        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createEmptyBorder(6, 5, 6, 5));
        popup.setBackground(Theme.surface());

        for (int i = 0; i < items.size(); i++) {
            final int idx = i;
            JMenuItem item = new JMenuItem(items.get(i)) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    boolean active = getModel().isArmed() || getModel().isRollover();
                    if (active) {
                        g2.setColor(Theme.surface2());
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    }
                    g2.setColor(idx == selected ? Theme.ACCENT : Theme.text2());
                    g2.setFont(getFont());
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(getText(), 12, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                    g2.dispose();
                }
            };
            item.setFont(UiKit.font(13));
            item.setOpaque(false);
            item.setBorder(BorderFactory.createEmptyBorder(7, 7, 7, 12));
            item.setPreferredSize(new Dimension(Math.max(getWidth() - 10, 200), 32));
            item.addActionListener(e -> setSelectedIndex(idx));
            popup.add(item);
        }

        int h = Math.min(popup.getPreferredSize().height, 320);
        popup.setPreferredSize(new Dimension(getWidth(), h));
        popup.show(this, 0, getHeight() + 4);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();

        g2.setColor(Theme.surface2());
        g2.fillRoundRect(0, 0, w, h, 10, 10);
        g2.setColor(hover ? Theme.ACCENT : Theme.border());
        g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);

        String text = getSelectedItem() == null ? placeholder : getSelectedItem();
        g2.setColor(getSelectedItem() == null ? Theme.muted() : Theme.text());
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, 12, (h - fm.getHeight()) / 2 + fm.getAscent());

        // 右侧箭头
        int cx = w - 18, cy = h / 2;
        g2.setColor(Theme.muted());
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
        g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
        g2.dispose();
    }
}
