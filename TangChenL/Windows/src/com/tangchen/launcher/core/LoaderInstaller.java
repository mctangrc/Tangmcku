package com.tangchen.launcher.core;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 加载器安装器。
 * Fabric / Quilt 由官方 meta 接口直接给出「完整版本 JSON」，写入 versions 目录即可使用。
 * Forge / NeoForge 需要运行官方 installer（另见 ForgeInstaller）。
 */
public final class LoaderInstaller {

    public interface Progress {
        void step(String text);
    }

    private LoaderInstaller() {}

    // ================= Fabric =================
    public static final class FabricVersion {
        public String loader;
        public String game;
        @Override public String toString() { return loader; }
    }

    public static List<FabricVersion> fabricVersions(String gameVersion) throws Exception {
        String url = "https://meta.fabricmc.net/v2/versions/loader/"
                + gameVersion + "?limit=20";
        Object parsed = Json.parse(Downloader.getText(url));
        List<FabricVersion> out = new ArrayList<>();
        if (!(parsed instanceof List)) return out;
        for (Object o : (List<?>) parsed) {
            Map<String, Object> m = Json.asMap(o);
            if (m == null) continue;
            Map<String, Object> loader = Json.obj(m, "loader");
            if (loader == null) continue;
            FabricVersion v = new FabricVersion();
            v.loader = Json.str(loader, "version", null);
            v.game = Json.str(loader, "gameVersion", gameVersion);
            if (v.loader != null) out.add(v);
        }
        return out;
    }

    /** 安装 Fabric：拉取 profile JSON 写入 versions/ */
    public static String installFabric(File gameDir, String gameVersion, String loaderVersion,
                                       Progress progress, Consumer<String> log) throws Exception {
        if (progress != null) progress.step("获取 Fabric 配置…");
        String url = "https://meta.fabricmc.net/v2/versions/loader/"
                + gameVersion + "/" + loaderVersion + "/profile/json";
        String profile = Downloader.getText(url);

        String id = "fabric-loader-" + loaderVersion + "-" + gameVersion;
        File dir = new File(new File(gameDir, "versions"), id);
        if (!dir.isDirectory() && !dir.mkdirs()) throw new java.io.IOException("无法创建目录 " + dir);
        File json = new File(dir, id + ".json");
        Files.write(json.toPath(), profile.getBytes(StandardCharsets.UTF_8));

        if (log != null) log.accept("已写入 " + id + ".json");
        if (progress != null) progress.step("Fabric 安装完成");
        return id;
    }

    // ================= Quilt =================
    public static List<String> quiltLoaders(String gameVersion) throws Exception {
        String url = "https://meta.quiltmc.org/v3/versions/loader/" + gameVersion;
        Object parsed = Json.parse(Downloader.getText(url));
        List<String> out = new ArrayList<>();
        if (!(parsed instanceof List)) return out;
        for (Object o : (List<?>) parsed) {
            Map<String, Object> m = Json.asMap(o);
            if (m == null) continue;
            Map<String, Object> loader = Json.obj(m, "loader");
            String v = loader == null ? null : Json.str(loader, "version", null);
            if (v != null) out.add(v);
        }
        return out;
    }

    public static String installQuilt(File gameDir, String gameVersion, String loaderVersion,
                                      Progress progress, Consumer<String> log) throws Exception {
        if (progress != null) progress.step("获取 Quilt 配置…");
        String url = "https://meta.quiltmc.org/v3/versions/loader/"
                + gameVersion + "/" + loaderVersion + "/profile/json";
        String profile = Downloader.getText(url);

        String id = "quilt-loader-" + loaderVersion + "-" + gameVersion;
        File dir = new File(new File(gameDir, "versions"), id);
        if (!dir.isDirectory() && !dir.mkdirs()) throw new java.io.IOException("无法创建目录 " + dir);
        Files.write(new File(dir, id + ".json").toPath(),
                profile.getBytes(StandardCharsets.UTF_8));
        if (log != null) log.accept("已写入 " + id + ".json");
        if (progress != null) progress.step("Quilt 安装完成");
        return id;
    }
}
