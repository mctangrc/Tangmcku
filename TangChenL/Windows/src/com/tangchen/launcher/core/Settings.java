package com.tangchen.launcher.core;

import java.util.prefs.Preferences;

/** 用户配置（保存在注册表/用户目录，跨启动保留） */
public final class Settings {
    private static final Preferences P = Preferences.userNodeForPackage(Settings.class);

    private Settings() {}

    public static String playerName() { return P.get("playerName", "Steve"); }
    public static void setPlayerName(String v) { P.put("playerName", v); }

    public static int maxMemory() { return P.getInt("maxMemory", 4096); }
    public static void setMaxMemory(int v) { P.putInt("maxMemory", v); }

    public static int minMemory() { return P.getInt("minMemory", 512); }
    public static void setMinMemory(int v) { P.putInt("minMemory", v); }

    public static String javaPath() { return P.get("javaPath", ""); }
    public static void setJavaPath(String v) {
        if (v == null || v.isEmpty()) P.remove("javaPath"); else P.put("javaPath", v);
    }

    public static String jvmArgs() { return P.get("jvmArgs", "-XX:+UseG1GC"); }
    public static void setJvmArgs(String v) { P.put("jvmArgs", v == null ? "" : v); }

    public static String lastVersion() { return P.get("lastVersion", ""); }
    public static void setLastVersion(String v) { P.put("lastVersion", v == null ? "" : v); }

    public static boolean downloadAssets() { return P.getBoolean("downloadAssets", true); }
    public static void setWindowBounds(int x, int y, int w, int h) {
        P.put("winX", String.valueOf(x));
        P.put("winY", String.valueOf(y));
        P.put("winW", String.valueOf(w));
        P.put("winH", String.valueOf(h));
    }

    /** 返回 {x,y,w,h}，首次运行为 null */
    public static int[] windowBounds() {
        String x = P.get("winW", null);
        if (x == null) return null;
        try {
            return new int[]{
                    Integer.parseInt(P.get("winX", "0")),
                    Integer.parseInt(P.get("winY", "0")),
                    Integer.parseInt(P.get("winW", "1120")),
                    Integer.parseInt(P.get("winH", "740"))
            };
        } catch (NumberFormatException e) {
            return null;
        }
    }
    public static void setDownloadAssets(boolean v) { P.putBoolean("downloadAssets", v); }
}
