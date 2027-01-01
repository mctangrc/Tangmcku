package com.tangchen.launcher.core;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

/** 版本 JSON 的解析结果 */
public final class VersionJson {

    public String id;
    public String type = "release";
    public String mainClass = "net.minecraft.client.main.Main";
    public String assetsIndex = "legacy";
    public String assetIndexUrl;
    public String assetIndexSha1;
    public String clientUrl;
    public String clientSha1;
    public int requiredJava = 8;
    public String minecraftArguments;         // 1.12 及更早
    public String inheritsFrom;               // 父版本 id（Forge/Fabric 等）
    public String clientVersionId;            // 实际提供 client.jar 的版本
    public boolean hasMainClass, hasAssets, hasJava, hasClient;
    public List<Object> jvmArgs = new ArrayList<>();
    public List<Object> gameArgs = new ArrayList<>();
    public final List<Library> libraries = new ArrayList<>();

    public static VersionJson load(File json) throws Exception {
        String text = new String(Files.readAllBytes(json.toPath()), StandardCharsets.UTF_8);
        return parse(Json.parseObject(text));
    }

    public static VersionJson parse(Map<String, Object> m) {
        VersionJson v = new VersionJson();
        v.id = Json.str(m, "id", "unknown");
        v.type = Json.str(m, "type", "release");
        v.hasMainClass = m.containsKey("mainClass");
        if (v.hasMainClass) v.mainClass = Json.str(m, "mainClass", v.mainClass);
        v.inheritsFrom = Json.str(m, "inheritsFrom", null);
        v.hasAssets = m.containsKey("assets");
        if (v.hasAssets) v.assetsIndex = Json.str(m, "assets", v.assetsIndex);
        v.minecraftArguments = Json.str(m, "minecraftArguments", null);

        Map<String, Object> ai = Json.obj(m, "assetIndex");
        if (ai != null) {
            v.assetsIndex = Json.str(ai, "id", v.assetsIndex);
            v.assetIndexUrl = Json.str(ai, "url", null);
            v.assetIndexSha1 = Json.str(ai, "sha1", null);
        }
        Map<String, Object> dl = Json.obj(m, "downloads");
        Map<String, Object> client = dl == null ? null : Json.obj(dl, "client");
        if (client != null) {
            v.hasClient = true;
            v.clientUrl = Json.str(client, "url", null);
            v.clientSha1 = Json.str(client, "sha1", null);
        }
        Map<String, Object> jv = Json.obj(m, "javaVersion");
        if (jv != null) {
            v.hasJava = true;
            v.requiredJava = (int) Json.num(jv, "majorVersion", 8);
        }

        Map<String, Object> args = Json.obj(m, "arguments");
        if (args != null) {
            List<Object> g = Json.arr(args, "game");
            if (g != null) v.gameArgs.addAll(g);
            List<Object> j = Json.arr(args, "jvm");
            if (j != null) v.jvmArgs.addAll(j);
        }

        List<Object> libs = Json.arr(m, "libraries");
        if (libs != null) {
            for (Object o : libs) {
                if (o instanceof Map) {
                    Library lib = Library.parse(Json.asMap(o));
                    if (lib != null) v.libraries.add(lib);
                }
            }
        }
        return v;
    }

    // ================= 继承合并 =================

    /** 载入版本并把 inheritsFrom 链合并到自身（最多 5 层） */
    public static VersionJson loadMerged(File gameDir, String versionId) throws Exception {
        return loadMerged(gameDir, versionId, 0);
    }

    private static VersionJson loadMerged(File gameDir, String versionId, int depth) throws Exception {
        if (depth > 5) throw new IllegalStateException("inheritsFrom 层级过深: " + versionId);
        File dir = new File(new File(gameDir, "versions"), versionId);
        File json = new File(dir, versionId + ".json");
        if (!json.isFile()) throw new java.io.FileNotFoundException("找不到版本文件: " + json);

        VersionJson child = load(json);
        child.clientVersionId = versionId;

        if (child.inheritsFrom == null || child.inheritsFrom.isEmpty()) return child;

        VersionJson parent = loadMerged(gameDir, child.inheritsFrom, depth + 1);
        return merge(parent, child);
    }

    /** 子版本覆盖父版本；参数与库按顺序拼接 */
    private static VersionJson merge(VersionJson parent, VersionJson child) {
        VersionJson r = new VersionJson();
        r.id = child.id;
        r.inheritsFrom = child.inheritsFrom;

        r.type = child.type != null && !"release".equals(child.type) ? child.type : parent.type;
        r.mainClass = child.hasMainClass ? child.mainClass : parent.mainClass;
        r.hasMainClass = child.hasMainClass || parent.hasMainClass;

        r.inheritsFrom = null;
        r.assetsIndex = child.hasAssets ? child.assetsIndex : parent.assetsIndex;
        r.assetIndexUrl = child.hasAssets ? child.assetIndexUrl : parent.assetIndexUrl;
        r.assetIndexSha1 = child.hasAssets ? child.assetIndexSha1 : parent.assetIndexSha1;
        r.hasAssets = child.hasAssets || parent.hasAssets;

        r.clientUrl = child.hasClient ? child.clientUrl : parent.clientUrl;
        r.clientSha1 = child.hasClient ? child.clientSha1 : parent.clientSha1;
        r.hasClient = child.hasClient || parent.hasClient;
        // client.jar 通常来自父版本
        r.clientVersionId = child.hasClient ? child.clientVersionId : parent.clientVersionId;

        r.requiredJava = child.hasJava ? child.requiredJava : parent.requiredJava;
        r.hasJava = child.hasJava || parent.hasJava;

        r.minecraftArguments = child.minecraftArguments != null
                ? child.minecraftArguments : parent.minecraftArguments;

        // JVM / 游戏参数：父在前，子在后（后者可覆盖前者）
        r.jvmArgs.addAll(parent.jvmArgs);
        r.jvmArgs.addAll(child.jvmArgs);
        r.gameArgs.addAll(parent.gameArgs);
        r.gameArgs.addAll(child.gameArgs);

        // 依赖库：父在前，子同名（name）覆盖父
        java.util.LinkedHashMap<String, Library> byName = new java.util.LinkedHashMap<>();
        for (Library l : parent.libraries) byName.put(l.name(), l);
        for (Library l : child.libraries) byName.put(l.name(), l);
        r.libraries.addAll(byName.values());

        return r;
    }

    /** 一个库条目 */
    public static final class Library {
        public String group, artifact, version, classifier;
        public String path, url, sha1;
        public String nativesKey;            // 形如 windows/linux/osx
        public String nativesPath, nativesUrl, nativesSha1;
        public List<String> extractExclude = new ArrayList<>();
        public List<Object> rules = new ArrayList<>();
        public boolean isNativeOnly;         // 只有 natives，无普通 jar
        public boolean isNativesJar;         // 1.13+：classifier 为 natives-xxx，需要解压
        public boolean urlSynthesized;       // 地址是按 Maven 规则拼出来的（需按仓库回退）

        static Library parse(Map<String, Object> m) {
            Library l = new Library();
            String name = Json.str(m, "name", null);
            if (name == null) return null;

            // group:artifact:version[:classifier][@ext]
            String n = name;
            int at = n.indexOf('@');
            if (at > 0) n = n.substring(0, at);
            String[] parts = n.split(":");
            if (parts.length < 3) return null;
            l.group = parts[0];
            l.artifact = parts[1];
            l.version = parts[2];
            l.classifier = parts.length > 3 ? parts[3] : null;

            l.rules = Json.arr(m, "rules") != null ? Json.arr(m, "rules") : new ArrayList<>();
            // 1.13+ 的 natives 以 classifier 形式出现
            if (l.classifier != null && l.classifier.startsWith("natives")) l.isNativesJar = true;

            Map<String, Object> downloads = Json.obj(m, "downloads");
            if (downloads != null) {
                Map<String, Object> art = Json.obj(downloads, "artifact");
                if (art != null) {
                    l.path = Json.str(art, "path", null);
                    l.url = Json.str(art, "url", null);
                    l.sha1 = Json.str(art, "sha1", null);
                }
            }

            Map<String, Object> natives = Json.obj(m, "natives");
            if (natives != null) {
                String os = Os.current().jsonName;
                String key = Json.str(natives, os, null);
                if (key != null && !key.isEmpty()) {
                    key = key.replace("${arch}", Os.current().archBits);
                    l.nativesKey = key;
                    Map<String, Object> classifiers = downloads == null ? null : Json.obj(downloads, "classifiers");
                    Map<String, Object> cls = classifiers == null ? null : Json.obj(classifiers, key);
                    if (cls != null) {
                        l.nativesPath = Json.str(cls, "path", null);
                        l.nativesUrl = Json.str(cls, "url", null);
                        l.nativesSha1 = Json.str(cls, "sha1", null);
                    }
                }
            }
            Map<String, Object> extract = Json.obj(m, "extract");
            if (extract != null) {
                List<Object> ex = Json.arr(extract, "exclude");
                if (ex != null) for (Object o : ex) l.extractExclude.add(String.valueOf(o));
            }
            if (l.path == null) {
                // 老版本 JSON 没有 downloads，按 Maven 规则拼路径
                StringBuilder p = new StringBuilder();
                p.append(l.group.replace('.', '/')).append('/')
                 .append(l.artifact).append('/')
                 .append(l.version).append('/')
                 .append(l.artifact).append('-').append(l.version);
                if (l.classifier != null) p.append('-').append(l.classifier);
                p.append(".jar");
                l.path = p.toString();
                l.url = "https://libraries.minecraft.net/" + l.path;
                l.urlSynthesized = true;
            }
            l.isNativeOnly = (l.url == null) && (l.nativesUrl != null);
            return l;
        }

        /** 唯一标识（用于继承合并去重） */
        public String name() {
            StringBuilder sb = new StringBuilder(group).append(':')
                    .append(artifact).append(':').append(version);
            if (classifier != null) sb.append(':').append(classifier);
            return sb.toString();
        }

        /** 规则是否允许当前平台 */
        public boolean allowed() {
            if (isNativesJar && !nativesArchMatches()) return false;
            if (rules == null || rules.isEmpty()) return true;
            boolean allow = false;
            for (Object o : rules) {
                Map<String, Object> r = Json.asMap(o);
                if (r == null) continue;
                String action = Json.str(r, "action", "allow");
                if (ruleMatches(r)) allow = "allow".equals(action);
            }
            return allow;
        }

        /**
         * 1.13+ 的 natives 分类器，其 rules 不区分架构（三个变体规则完全相同），
         * 必须自己按后缀挑选：natives-windows = 64 位，-x86 = 32 位，-arm64 = ARM64。
         */
        private boolean nativesArchMatches() {
            if (classifier == null) return true;
            VersionJson.Os os = VersionJson.Os.current();
            String base = "natives-" + os.jsonName;
            if (!classifier.startsWith(base)) return true;
            String suffix = classifier.substring(base.length());   // "" / "-x86" / "-arm64"
            switch (os.jsonArch) {
                case "arm64": return "-arm64".equals(suffix);
                case "x86":   return "-x86".equals(suffix);
                default:      return suffix.isEmpty();
            }
        }

        private boolean ruleMatches(Map<String, Object> r) {
            Map<String, Object> os = Json.obj(r, "os");
            if (os == null) return true;
            String name = Json.str(os, "name", null);
            if (name != null && !name.equals(Os.current().jsonName)) return false;
            String arch = Json.str(os, "arch", null);
            if (arch != null && !arch.equals(Os.current().jsonArch)) return false;
            return true;
        }
    }

    /** 平台信息 */
    public static final class Os {
        public final String jsonName;   // windows / linux / osx
        public final String jsonArch;   // x86 / x86_64 / arm64
        public final String archBits;   // 32 / 64
        public final String nativesDirName; // windows / linux / macos

        private Os(String jsonName, String jsonArch, String archBits, String nativesDirName) {
            this.jsonName = jsonName; this.jsonArch = jsonArch;
            this.archBits = archBits; this.nativesDirName = nativesDirName;
        }

        private static Os cached;

        public static Os current() {
            if (cached != null) return cached;
            String os = System.getProperty("os.name", "").toLowerCase();
            String arch = System.getProperty("os.arch", "").toLowerCase();
            String name, dirName;
            if (os.contains("win")) { name = "windows"; dirName = "windows"; }
            else if (os.contains("mac")) { name = "osx"; dirName = "macos"; }
            else { name = "linux"; dirName = "linux"; }

            String jsonArch;
            String bits;
            if (arch.contains("aarch64") || arch.contains("arm64")) { jsonArch = "arm64"; bits = "64"; }
            else if (arch.contains("64")) { jsonArch = "x86_64"; bits = "64"; }
            else { jsonArch = "x86"; bits = "32"; }

            cached = new Os(name, jsonArch, bits, dirName);
            return cached;
        }
    }
}
