package com.tangchen.launcher.page;

import com.tangchen.launcher.core.GameDir;
import com.tangchen.launcher.core.VersionInfo;
import com.tangchen.launcher.core.VersionScanner;
import com.tangchen.launcher.ui.Theme;
import com.tangchen.launcher.ui.Modern;
import com.tangchen.launcher.ui.UiKit;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** 版本管理：列表 / 打开目录 / 删除 */
public class VersionsPage extends JPanel {

    private final DefaultTableModel model;
    private final JTable table;

    public VersionsPage() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.bg());
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(UiKit.title("版本管理", 26), BorderLayout.WEST);

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tools.setOpaque(false);
        UiKit.GhostButton open = new UiKit.GhostButton("打开目录");
        UiKit.GhostButton del = new UiKit.GhostButton("删除选中");
        UiKit.GhostButton refresh = new UiKit.GhostButton("刷新");
        open.addActionListener(e -> {
            try { Desktop.getDesktop().open(GameDir.get()); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "无法打开目录：" + ex.getMessage()); }
        });
        del.addActionListener(e -> deleteSelected());
        refresh.addActionListener(e -> reload());
        tools.add(refresh); tools.add(open); tools.add(del);
        head.add(tools, BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"版本名", "类型", "核心大小", "路径"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(34);
        table.setFont(UiKit.font(13));
        table.setBackground(Theme.surface());
        table.setForeground(Theme.text());
        table.setGridColor(Theme.border());
        table.setShowVerticalLines(false);
        table.getTableHeader().setFont(UiKit.bold(12));
        table.getTableHeader().setBackground(Theme.surface2());
        table.getTableHeader().setForeground(Theme.muted());
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override public java.awt.Component getTableCellRendererComponent(
                    JTable tb, Object v, boolean sel, boolean foc, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, sel, foc, row, col);
                l.setOpaque(true);
                l.setBackground(Theme.surface2());
                l.setForeground(Theme.muted());
                l.setFont(UiKit.bold(12));
                l.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 14, 0, 8));
                return l;
            }
        });
        table.setShowHorizontalLines(true);
        table.setGridColor(Theme.dark ? new Color(0x1B2431) : new Color(0xE8EEF6));
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(Theme.dark ? new Color(0x1D2836) : new Color(0xE8EEF6));
        table.setSelectionForeground(Theme.text());
        table.setFillsViewportHeight(true);

        JScrollPane sp = Modern.slim(new JScrollPane(table));
        sp.getViewport().setBackground(Theme.surface());

        UiKit.RoundPanel tableCard = new UiKit.RoundPanel(14, Theme.surface(), Theme.border());
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
        tableCard.add(sp, BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        reload();
    }

    public void reload() {
        model.setRowCount(0);
        List<VersionInfo> list = VersionScanner.scan();
        for (VersionInfo v : list) {
            model.addRow(new Object[]{
                    v.id,
                    v.type,
                    v.size > 0 ? (v.size / 1024 / 1024) + " MB" : "—",
                    v.json == null ? "" : v.json.getParentFile().getName()
            });
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "请先选择一个版本"); return; }
        String id = String.valueOf(model.getValueAt(row, 0));
        int ok = JOptionPane.showConfirmDialog(this,
                "确定删除版本「" + id + "」？此操作不可撤销。", "确认删除",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;
        java.io.File dir = new java.io.File(new java.io.File(GameDir.get(), "versions"), id);
        if (deleteRecursively(dir)) reload();
    }

    private boolean deleteRecursively(java.io.File f) {
        if (f == null || !f.exists()) return false;
        java.io.File[] kids = f.listFiles();
        if (kids != null) for (java.io.File k : kids) deleteRecursively(k);
        return f.delete();
    }
}
