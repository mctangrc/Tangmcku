package com.tangchen.launcher.core;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Modrinth 公开 API（无需密钥） */
public final class ModrinthApi {

    private static final String BASE = "https://api.modrinth.com/v2";

    private ModrinthApi() {}

    public static final class Project {
        public String slug, title, description, iconUrl, type;
        public long downloads;
        public List<String> loaders = new ArrayList<>();
        public List<String> gameVersions = new ArrayList<>();

        @Override public String toString() { return title; }
    }

    /** 搜索结果 */
    public static List<Project> search(String query, String projectType, int limit) throws Exception {
        StringBuilder url = new StringBuilder(BASE).append("/search?limit=").append(limit);
        if (query != null && !query.trim().isEmpty()) {
            url.append("&query=").append(URLEncoder.encode(query.trim(), StandardCharsets.UTF_8));
        }
        if (projectType != null && !projectType.isEmpty()) {
            String facet = "[[\"project_type:" + projectType + "\"]]";
            url.append("&facets=").append(URLEncoder.encode(facet, StandardCharsets.UTF_8));
        }
        url.append("&index=relevance");

        Map<String, Object> root = Json.parseObject(Downloader.getText(url.toString()));
        List<Object> hits = Json.arr(root, "hits");
        List<Project> out = new ArrayList<>();
        if (hits == null) return out;

        for (Object o : hits) {
            Map<String, Object> h = Json.asMap(o);
            if (h == null) continue;
            Project p = new Project();
            p.slug = Json.str(h, "slug", Json.str(h, "project_id", ""));
            p.title = Json.str(h, "title", p.slug);
            p.description = Json.str(h, "description", "");
            p.iconUrl = Json.str(h, "icon_url", null);
            p.type = Json.str(h, "project_type", "");
            p.downloads = Json.num(h, "downloads", 0);
            p.loaders = strings(Json.arr(h, "categories"));
            p.gameVersions = strings(Json.arr(h, "versions"));
            out.add(p);
        }
        return out;
    }

    /** 取某个项目在指定游戏版本 + 加载器下的首个可用文件 */
    public static File install(String slug, String gameVersion, String loader,
                               java.io.File targetDir,
                               Downloader.Progress progress,
                               java.util.function.Consumer<String> log) throws Exception {
        StringBuilder url = new StringBuilder(BASE)
                .append("/project/").append(slug).append("/version");
        List<String> q = new ArrayList<>();
        if (gameVersion != null && !gameVersion.isEmpty()) {
            q.add("game_versions=" + URLEncoder.encode(
                    "[\"" + gameVersion + "\"]", StandardCharsets.UTF_8));
        }
        if (loader != null && !loader.isEmpty()) {
            q.add("loaders=" + URLEncoder.encode(
                    "[\"" + loader + "\"]", StandardCharsets.UTF_8));
        }
        if (!q.isEmpty()) url.append("?").append(String.join("&", q));

        Object parsed = Json.parse(Downloader.getText(url.toString()));
        if (!(parsed instanceof List) || ((List<?>) parsed).isEmpty()) {
            throw new IllegalStateException("没有匹配 版本 " + gameVersion + " / 加载器 " + loader + " 的文件");
        }
        List<?> versions = (List<?>) parsed;
        Map<String, Object> v0 = Json.asMap(versions.get(0));
        List<Object> files = Json.arr(v0, "files");
        if (files == null || files.isEmpty()) throw new IllegalStateException("该项目没有可下载文件");

        Map<String, Object> file = Json.asMap(files.get(0));
        String fileUrl = Json.str(file, "url", null);
        String fileName = Json.str(file, "filename", slug + ".jar");
        String sha1 = null;
        Map<String, Object> hashes = Json.obj(file, "hashes");
        if (hashes != null) sha1 = Json.str(hashes, "sha1", null);

        if (fileUrl == null) throw new IllegalStateException("文件地址缺失");
        if (!targetDir.isDirectory() && !targetDir.mkdirs()) {
            throw new java.io.IOException("无法创建目录 " + targetDir);
        }
        java.io.File out = new java.io.File(targetDir, fileName);
        boolean downloaded = Downloader.download(fileUrl, out, sha1, progress, log);
        if (log != null) {
            log.accept((downloaded ? "已下载 " : "已存在 ") + fileName);
        }
        return out;
    }

    private static List<String> strings(List<Object> list) {
        List<String> out = new ArrayList<>();
        if (list != null) for (Object o : list) out.add(String.valueOf(o));
        return out;
    }
}
