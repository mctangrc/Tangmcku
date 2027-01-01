package com.tangchen.launcher.core;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** 扫描 .minecraft/versions 下的版本 */
public final class VersionScanner {

    /** 加载器标识 → 显示名（按顺序匹配 libraries 的 group） */
    private static final String[][] LOADERS = {
            {"net.neoforged", "NeoForge"},
            {"net.minecraftforge", "Forge"},
            {"net.fabricmc", "Fabric"},
            {"org.quiltmc", "Quilt"},
            {"com.mumfrey.liteloader", "LiteLoader"},
            {"optifine", "OptiFine"},
    };

    private VersionScanner() {}

    public static List<VersionInfo> scan() {
        List<VersionInfo> list = new ArrayList<>();
        File root = new File(GameDir.get(), "versions");
        File[] dirs = root.listFiles();
        if (dirs == null) return list;

        for (File dir : dirs) {
            if (!dir.isDirectory()) continue;
            File json = new File(dir, dir.getName() + ".json");
            if (!json.isFile()) {
                File[] js = dir.listFiles((d, n) -> n.endsWith(".json"));
                if (js == null || js.length == 0) {
                    list.add(new VersionInfo(dir.getName(), json, "未安装", 0));
                    continue;
                }
                json = js[0];
            }
            String type = "unknown";
            try {
                Map<String, Object> m = Json.parseObject(
                        new String(Files.readAllBytes(json.toPath()), StandardCharsets.UTF_8));
                type = Json.str(m, "type", "release");
                // 从 libraries 判断加载器（只认 group 前缀，避免误判）
                List<Object> libs = Json.arr(m, "libraries");
                if (libs != null) {
                    outer:
                    for (Object o : libs) {
                        Map<String, Object> lib = Json.asMap(o);
                        String name = Json.str(lib, "name", "");
                        for (String[] ld : LOADERS) {
                            if (name.startsWith(ld[0])) { type = type + " · " + ld[1]; break outer; }
                        }
                    }
                }
            } catch (Exception ignored) { }

            File jar = new File(dir, dir.getName() + ".jar");
            long size = jar.isFile() ? jar.length() : 0;
            list.add(new VersionInfo(dir.getName(), json, type, size));
        }
        list.sort((a, b) -> b.id.compareToIgnoreCase(a.id));
        return Collections.unmodifiableList(list);
    }
}
