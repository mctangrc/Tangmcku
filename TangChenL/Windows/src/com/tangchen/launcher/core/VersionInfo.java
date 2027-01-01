package com.tangchen.launcher.core;

import java.io.File;

/** 一个已安装的游戏版本 */
public class VersionInfo {
    public final String id;
    public final File json;
    public final String type;      // release / snapshot / forge / fabric / unknown
    public final long size;

    public VersionInfo(String id, File json, String type, long size) {
        this.id = id;
        this.json = json;
        this.type = type;
        this.size = size;
    }

    public boolean isModded() {
        String t = type == null ? "" : type.toLowerCase();
        return t.contains("forge") || t.contains("fabric") || t.contains("quilt")
                || t.contains("neoforge") || t.contains("liteloader") || t.contains("optifine");
    }

    @Override public String toString() { return id; }
}
