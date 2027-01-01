package com.tangchen.launcher.ui;

import java.awt.Color;

/** 深/浅双主题调色板，与安卓版官网保持同一套色彩语言 */
public final class Theme {
    private Theme() {}

    public static boolean dark = true;

    // 深色
    public static final Color D_BG      = new Color(0x0B0F15);
    public static final Color D_SURFACE = new Color(0x111721);
    public static final Color D_SURF2   = new Color(0x161E29);
    public static final Color D_BORDER  = new Color(0x212C3B);
    public static final Color D_TEXT    = new Color(0xEEF3F9);
    public static final Color D_TEXT2   = new Color(0xC2D0DE);
    public static final Color D_MUTED   = new Color(0x8799AC);
    // 浅色
    public static final Color L_BG      = new Color(0xFAFCFE);
    public static final Color L_SURFACE = new Color(0xFFFFFF);
    public static final Color L_SURF2   = new Color(0xF5F8FC);
    public static final Color L_BORDER  = new Color(0xDFE8F2);
    public static final Color L_TEXT    = new Color(0x0C141D);
    public static final Color L_TEXT2   = new Color(0x2E3F52);
    public static final Color L_MUTED   = new Color(0x5C6E80);
    // 强调
    public static final Color ACCENT    = new Color(0x3DDC84);
    public static final Color ACCENT_D  = new Color(0x14B866);
    public static final Color DANGER    = new Color(0xFF6B6B);

    public static Color bg()      { return dark ? D_BG : L_BG; }
    public static Color surface() { return dark ? D_SURFACE : L_SURFACE; }
    public static Color surface2(){ return dark ? D_SURF2 : L_SURF2; }
    public static Color border()  { return dark ? D_BORDER : L_BORDER; }
    public static Color text()    { return dark ? D_TEXT : L_TEXT; }
    public static Color text2()   { return dark ? D_TEXT2 : L_TEXT2; }
    public static Color muted()   { return dark ? D_MUTED : L_MUTED; }
    public static Color danger()  { return DANGER; }
}
