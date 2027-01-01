package com.tangchen.launcher.core;

import java.io.File;
import java.util.prefs.Preferences;

/** 游戏目录（.minecraft）定位与偏好读写 */
public final class GameDir {
    private static final Preferences PREFS = Preferences.userNodeForPackage(GameDir.class);
    private static final String KEY = "gameDir";

    private GameDir() {}

    public static File defaultDir() {
        String home = System.getProperty("user.home", ".");
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            String appData = System.getenv("APPDATA");
            File base = appData != null ? new File(appData) : new File(home, "AppData/Roaming");
            return new File(base, ".minecraft");
        }
        if (os.contains("mac")) return new File(home, "Library/Application Support/minecraft");
        return new File(home, ".minecraft");
    }

    public static File get() {
        String custom = PREFS.get(KEY, null);
        if (custom != null && !custom.trim().isEmpty()) {
            File f = new File(custom);
            if (f.isDirectory()) return f;
        }
        return defaultDir();
    }

    public static void set(File dir) {
        if (dir == null) PREFS.remove(KEY);
        else PREFS.put(KEY, dir.getAbsolutePath());
    }

    public static boolean exists() {
        File d = get();
        return d.isDirectory() && new File(d, "versions").isDirectory();
    }
}
