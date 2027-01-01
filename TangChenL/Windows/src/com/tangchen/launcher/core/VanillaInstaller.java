package com.tangchen.launcher.core;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** 安装原版：从 Mojang 官方清单拉取版本 JSON */
public final class VanillaInstaller {

    private static final String MANIFEST =
            "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json";

    private VanillaInstaller() {}

    public static final class RemoteVersion {
        public String id, type, url, releaseTime;
        @Override public String toString() { return id; }
    }

    /** 官方版本清单（可选过滤类型 release / snapshot） */
    public static List<RemoteVersion> manifest(String typeFilter) throws Exception {
        Map<String, Object> root = Json.parseObject(Downloader.getText(MANIFEST));
        List<Object> versions = Json.arr(root, "versions");
        List<RemoteVersion> out = new java.util.ArrayList<>();
        if (versions == null) return out;
        for (Object o : versions) {
            Map<String, Object> m = Json.asMap(o);
            if (m == null) continue;
            RemoteVersion v = new RemoteVersion();
            v.id = Json.str(m, "id", "");
            v.type = Json.str(m, "type", "release");
            v.url = Json.str(m, "url", null);
            v.releaseTime = Json.str(m, "releaseTime", "");
            if (typeFilter != null && !typeFilter.isEmpty() && !typeFilter.equals(v.type)) continue;
            out.add(v);
        }
        return out;
    }

    /** 确保某个原版版本的 JSON 存在（Forge/Fabric 安装前必须先有） */
    public static File ensureJson(File gameDir, String versionId,
                                  Consumer<String> log) throws Exception {
        File dir = new File(new File(gameDir, "versions"), versionId);
        File json = new File(dir, versionId + ".json");
        if (json.isFile()) {
            if (log != null) log.accept("原版 " + versionId + " JSON 已存在");
            return json;
        }
        if (log != null) log.accept("获取原版 " + versionId + " 元数据…");
        String url = null;
        for (RemoteVersion v : manifest(null)) {
            if (versionId.equals(v.id)) { url = v.url; break; }
        }
        if (url == null) throw new IllegalStateException("官方清单里没有版本 " + versionId);
        String text = Downloader.getText(url);
        if (!dir.isDirectory() && !dir.mkdirs()) throw new java.io.IOException("无法创建 " + dir);
        Files.write(json.toPath(), text.getBytes(StandardCharsets.UTF_8));
        if (log != null) log.accept("已写入 " + versionId + ".json");
        return json;
    }

    /** 安装原版：JSON + 客户端 jar */
    public static String install(File gameDir, String versionId,
                                 Consumer<String> log) throws Exception {
        File json = ensureJson(gameDir, versionId, log);
        VersionJson v = VersionJson.load(json);
        File dir = json.getParentFile();
        File jar = new File(dir, versionId + ".jar");
        if (v.clientUrl != null && (!jar.isFile() || jar.length() < 1024)) {
            if (log != null) log.accept("下载客户端核心…");
            Downloader.download(v.clientUrl, jar, v.clientSha1, null, log);
            if (log != null) log.accept("客户端核心 " + (jar.length() / 1024 / 1024) + " MB");
        }
        return versionId;
    }
}
