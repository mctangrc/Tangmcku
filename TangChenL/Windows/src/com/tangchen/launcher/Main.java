package com.tangchen.launcher;

import com.tangchen.launcher.ui.MainFrame;

import javax.swing.*;

/** 唐辰L启动器 · Windows 桌面版入口 */
public final class Main {
    public static void main(String[] args) {
        // 高 DPI 适配
        System.setProperty("sun.java2d.uiScale.enabled", "true");
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) { }
            new MainFrame().setVisible(true);
        });
    }
}
