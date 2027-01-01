package com.tangchen.launcher.core;

import com.tangchen.launcher.core.LauncherCore.LaunchOptions;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * 启动管线：补全依赖 → 下载资源 → 解压 natives → 拼装参数 → 拉起进程。
 */
public final class LaunchPipeline {

    public interface Listener {
        void phase(String title, int done, int total);
        void log(String line);
    }

    private final File gameDir;
    private final String versionId;
    private final LaunchOptions opts;
    private final Listener listener;

    public LaunchPipeline(File gameDir, String versionId, LaunchOptions opts, Listener listener) {
        this.gameDir = gameDir;
        this.versionId = versionId;
        this.opts = opts;
        this.listener = listener;
    }

    /** 执行 1–5 步（下载与拼装），返回完整命令行，不启动进程 */
    public List<String> prepare() throws Exception {
        log("=== 唐辰L启动器 · 启动流程 ===");
        log("游戏目录：" + gameDir.getAbsolutePath());
        log("目标版本：" + versionId);

        // ---------- 1. 读取版本 ----------
        phase("读取版本信息", 0, 1);
        File vDir = new File(new File(gameDir, "versions"), versionId);
        File vJson = new File(vDir, versionId + ".json");
        if (!vJson.isFile()) throw new FileNotFoundException("找不到版本文件：" + vJson);
        VersionJson v = VersionJson.loadMerged(gameDir, versionId);
        if (v.inheritsFrom != null) {
            log("继承自 " + v.inheritsFrom + "，已合并父版本依赖");
        }
        log("主类：" + v.mainClass + " · 需要 Java " + v.requiredJava);

        // ---------- 2. 客户端 jar ----------
        phase("检查客户端核心", 0, 1);
        // 继承版本通常没有自己的 jar，客户端核心来自父版本
        File clientJar = new File(vDir, versionId + ".jar");
        if (!clientJar.isFile() && v.clientVersionId != null
                && !v.clientVersionId.equals(versionId)) {
            File parentDir = new File(new File(gameDir, "versions"), v.clientVersionId);
            File parentJar = new File(parentDir, v.clientVersionId + ".jar");
            if (parentJar.isFile()) {
                clientJar = parentJar;
                log("客户端核心取自父版本 " + v.clientVersionId);
            }
        }
        if (v.clientUrl != null) {
            boolean got = Downloader.download(v.clientUrl, clientJar, v.clientSha1,
                    null, listener::log);
            log(got ? "已下载客户端核心" : "客户端核心已存在");
        } else if (!clientJar.isFile()) {
            log("警告：版本未提供 client 下载地址，且本地缺少 jar");
        }

        // ---------- 3. 依赖库 ----------
        List<VersionJson.Library> libs = new ArrayList<>();
        for (VersionJson.Library lib : v.libraries) if (lib.allowed()) libs.add(lib);

        int total = libs.size();
        log("依赖库 " + total + " 个 → 开始校验");
        List<File> classpathFiles = new ArrayList<>();
        File nativesDir = new File(vDir, "natives");
        cleanDir(nativesDir);

        int i = 0;
        for (VersionJson.Library lib : libs) {
            i++;
            phase("补全依赖库", i, total);
            File target = new File(gameDir, "libraries/" + lib.path);
            boolean ok = false;
            Exception lastErr = null;
            for (String candidate : candidateUrls(lib)) {
                try {
                    Downloader.download(candidate, target, lib.sha1, null, listener::log);
                    ok = true;
                    break;
                } catch (Exception e) {
                    lastErr = e;
                }
            }
            if (!ok) {
                log("  [!] 库下载失败 " + lib.path + " — "
                        + (lastErr == null ? "无可用地址" : lastErr.getMessage()));
            }
            if (!lib.isNativeOnly && target.isFile()) {
                classpathFiles.add(target);
            }
            if (lib.isNativesJar && target.isFile()) {
                try {
                    extractNatives(target, nativesDir, lib.extractExclude);
                } catch (Exception e) {
                    log("  [!] natives 解压失败 " + lib.path + " — " + e.getMessage());
                }
            }
            if (lib.nativesPath != null) {
                File nJar = new File(gameDir, "libraries/" + lib.nativesPath);
                try {
                    Downloader.download(lib.nativesUrl, nJar, lib.nativesSha1, null, listener::log);
                    extractNatives(nJar, nativesDir, lib.extractExclude);
                } catch (Exception e) {
                    log("  [!] natives 处理失败 " + lib.nativesPath + " — " + e.getMessage());
                }
            }
        }
        int nCount = countFiles(nativesDir);
        log("natives 已释放 " + nCount + " 个文件");
        if (nCount == 0) {
            log("[警告] 该版本没有适配当前架构（" + VersionJson.Os.current().jsonArch
                    + "）的 natives，游戏可能无法启动");
        }

        // ---------- 4. 资源文件 ----------
        phase("检查资源文件", 0, 1);
        if (!opts.downloadAssets) {
            log("已按设置跳过资源下载（使用本地已有资源）");
        } else if (v.assetIndexUrl != null) {
            File idx = new File(gameDir, "assets/indexes/" + v.assetsIndex + ".json");
            Downloader.download(v.assetIndexUrl, idx, v.assetIndexSha1, null, listener::log);
            downloadAssets(idx);
        } else {
            log("该版本无需额外资源索引");
        }

        // ---------- 5. 拼装参数 ----------
        phase("生成启动参数", 0, 1);
        List<String> cmd = buildCommand(v, clientJar, classpathFiles, nativesDir);
        log("Java：" + opts.javaPath);
        log("命令行共 " + cmd.size() + " 段");
        return cmd;
    }

    /** 完整流程：准备 + 拉起进程 */
    public Process run() throws Exception {
        List<String> cmd = prepare();
        phase("启动游戏", 0, 1);
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.directory(gameDir);
        pb.redirectErrorStream(true);
        Process p = pb.start();
        log("进程已启动，PID " + p.pid());

        Thread reader = new Thread(() -> {
            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) log(line);
            } catch (IOException ignored) { }
        }, "game-output");
        reader.setDaemon(true);
        reader.start();
        return p;
    }

    // ================= 参数拼装 =================
    private List<String> buildCommand(VersionJson v, File clientJar,
                                      List<File> libs, File nativesDir) {
        List<String> cmd = new ArrayList<>();
        cmd.add(opts.javaPath);
        cmd.add("-Xmx" + opts.maxMemoryMb + "M");
        cmd.add("-Xms" + opts.minMemoryMb + "M");
        if (opts.jvmArgs != null && !opts.jvmArgs.trim().isEmpty()) {
            cmd.addAll(tokenize(opts.jvmArgs));
        }

        Map<String, String> vars = new HashMap<>();
        vars.put("natives_directory", nativesDir.getAbsolutePath());
        vars.put("launcher_name", "TangChenL");
        vars.put("launcher_version", "1.0");
        vars.put("classpath", buildClasspath(clientJar, libs));
        vars.put("classpath_separator", File.pathSeparator);

        List<String> jvm = new ArrayList<>();
        if (!v.jvmArgs.isEmpty()) {
            for (Object o : v.jvmArgs) collectArgs(o, jvm);
        } else {
            jvm.add("-Djava.library.path=${natives_directory}");
            jvm.add("-cp");
            jvm.add("${classpath}");
        }
        for (String a : jvm) cmd.add(substitute(a, vars));

        String uuid = offlineUuid(opts.playerName);
        Map<String, String> gvars = new HashMap<>(vars);
        gvars.put("auth_player_name", opts.playerName == null ? "Steve" : opts.playerName);
        gvars.put("version_name", v.id);
        gvars.put("game_directory", gameDir.getAbsolutePath());
        gvars.put("assets_root", new File(gameDir, "assets").getAbsolutePath());
        gvars.put("assets_index_name", v.assetsIndex);
        gvars.put("auth_uuid", uuid);
        String token = (opts.accessToken == null || opts.accessToken.isEmpty()) ? uuid : opts.accessToken;
        gvars.put("auth_access_token", token);
        gvars.put("auth_session", token);
        gvars.put("clientid", "");
        gvars.put("xuid", "");
        gvars.put("user_type", "legacy");
        gvars.put("version_type", v.type);
        gvars.put("user_properties", "{}");
        gvars.put("resolution_width", String.valueOf(opts.width));
        gvars.put("resolution_height", String.valueOf(opts.height));

        cmd.add(v.mainClass);

        List<String> game = new ArrayList<>();
        if (!v.gameArgs.isEmpty()) {
            for (Object o : v.gameArgs) collectArgs(o, game);
        } else if (v.minecraftArguments != null) {
            game.addAll(tokenize(v.minecraftArguments));
        }
        for (String a : game) cmd.add(substitute(a, gvars));

        if (opts.fullscreen) cmd.add("--fullscreen");
        return cmd;
    }

    private void collectArgs(Object o, List<String> out) {
        if (o instanceof String) { out.add((String) o); return; }
        Map<String, Object> m = Json.asMap(o);
        if (m == null) return;

        List<Object> rules = Json.arr(m, "rules");
        if (rules != null) {
            boolean ok = false;
            for (Object r : rules) {
                Map<String, Object> rm = Json.asMap(r);
                if (rm == null) continue;
                Map<String, Object> os = Json.obj(rm, "os");
                if (os == null) { ok = true; continue; }
                String name = Json.str(os, "name", null);
                if (name == null || name.equals(VersionJson.Os.current().jsonName)) ok = true;
            }
            if (!ok) return;
        }
        Object val = m.get("value");
        if (val instanceof String) out.add((String) val);
        else if (val instanceof List) {
            for (Object x : (List<?>) val) if (x instanceof String) out.add((String) x);
        }
    }

    private String buildClasspath(File clientJar, List<File> libs) {
        LinkedHashSet<String> cp = new LinkedHashSet<>();
        for (File f : libs) cp.add(f.getAbsolutePath());
        if (clientJar.isFile()) cp.add(clientJar.getAbsolutePath());
        return String.join(File.pathSeparator, cp);
    }

    private String substitute(String s, Map<String, String> vars) {
        String out = s;
        for (Map.Entry<String, String> e : vars.entrySet()) {
            out = out.replace("${" + e.getKey() + "}", e.getValue());
        }
        return out;
    }

    private static List<String> tokenize(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean q = false;
        for (char c : line.toCharArray()) {
            if (c == '"') { q = !q; continue; }
            if (c == ' ' && !q) {
                if (cur.length() > 0) { out.add(cur.toString()); cur.setLength(0); }
            } else cur.append(c);
        }
        if (cur.length() > 0) out.add(cur.toString());
        return out;
    }

    private static String offlineUuid(String name) {
        String n = (name == null || name.isEmpty()) ? "Steve" : name;
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + n).getBytes(StandardCharsets.UTF_8)).toString();
    }

    /** 缺失下载地址时按 group 回退到对应 Maven 仓库 */
    private List<String> candidateUrls(VersionJson.Library lib) {
        List<String> urls = new ArrayList<>();
        if (lib.url != null && !lib.url.isEmpty() && !lib.urlSynthesized) {
            urls.add(lib.url);
            return urls;
        }
        String g = lib.group == null ? "" : lib.group;
        if (g.startsWith("net.minecraftforge") || g.startsWith("cpw.mods")
                || g.startsWith("net.minecraftforge.mercurius")) {
            urls.add("https://maven.minecraftforge.net/" + lib.path);
        } else if (g.startsWith("net.fabricmc") || g.startsWith("org.quiltmc")) {
            urls.add("https://maven.fabricmc.net/" + lib.path);
        } else if (g.startsWith("net.neoforged")) {
            urls.add("https://maven.neoforged.net/releases/" + lib.path);
        } else if (g.startsWith("optifine") || g.startsWith("net.optifine")) {
            urls.add("https://optifine.net/maven/" + lib.path);
        }
        urls.add("https://libraries.minecraft.net/" + lib.path);
        urls.add("https://maven.minecraftforge.net/" + lib.path);
        return urls;
    }

    // ================= 资源 =================
    private void downloadAssets(File indexFile) throws Exception {
        String text = new String(Files.readAllBytes(indexFile.toPath()), StandardCharsets.UTF_8);
        Map<String, Object> idx = Json.parseObject(text);
        Map<String, Object> objects = Json.obj(idx, "objects");
        if (objects == null) { log("资源索引为空"); return; }

        int total = objects.size();
        log("资源文件 " + total + " 个");
        int done = 0, skipped = 0, failed = 0;
        File objectsDir = new File(gameDir, "assets/objects");
        for (Map.Entry<String, Object> e : objects.entrySet()) {
            done++;
            if (done % 100 == 0 || done == total) phase("下载资源文件", done, total);
            Map<String, Object> o = Json.asMap(e.getValue());
            if (o == null) continue;
            String hash = Json.str(o, "hash", null);
            if (hash == null || hash.length() < 2) continue;
            File f = new File(objectsDir, hash.substring(0, 2) + "/" + hash);
            if (f.isFile()) { skipped++; continue; }
            String url = "https://resources.download.minecraft.net/"
                    + hash.substring(0, 2) + "/" + hash;
            try {
                Downloader.download(url, f, hash, null, listener::log);
            } catch (Exception ex) {
                failed++;
                log("  [!] 资源失败 " + hash.substring(0, 8) + " — " + ex.getMessage());
            }
        }
        log("资源完成：已存在 " + skipped + "，失败 " + failed + "，共 " + total);
    }

    // ================= natives =================
    /**
     * 扁平解压 natives：LWJGL3 的 jar 内是 windows/x64/org/lwjgl/glfw/glfw.dll 这类嵌套结构，
     * 而 java.library.path 只认目录下一级文件，所以统一取 basename 释放到 natives 根目录。
     */
    private void extractNatives(File jar, File dest, List<String> excludes) throws IOException {
        if (!dest.isDirectory() && !dest.mkdirs()) throw new IOException("无法创建 natives 目录");
        try (ZipFile zf = new ZipFile(jar)) {
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry entry = en.nextElement();
                String name = entry.getName();
                if (name.startsWith("META-INF/") || entry.isDirectory()) continue;
                if (shouldExclude(name, excludes)) continue;

                String base = name.substring(name.lastIndexOf('/') + 1);
                if (base.isEmpty()) continue;
                // 只释放原生库，跳过 .sha1 / .git / 文本等附带物
                String lower = base.toLowerCase();
                if (!(lower.endsWith(".dll") || lower.endsWith(".so")
                        || lower.endsWith(".dylib") || lower.endsWith(".jnilib"))) continue;
                File out = new File(dest, base);
                if (out.exists() && out.length() == entry.getSize()) continue;

                try (InputStream in = zf.getInputStream(entry);
                     OutputStream os = new FileOutputStream(out)) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
                }
            }
        }
    }

    private boolean shouldExclude(String name, List<String> excludes) {
        if (excludes == null) return false;
        for (String ex : excludes) {
            if (name.startsWith(ex)) return true;
        }
        return false;
    }

    private int countFiles(File dir) {
        if (!dir.isDirectory()) return 0;
        File[] kids = dir.listFiles();
        if (kids == null) return 0;
        int n = 0;
        for (File k : kids) n += k.isDirectory() ? countFiles(k) : 1;
        return n;
    }

    private void cleanDir(File dir) {
        File[] kids = dir.listFiles();
        if (kids != null) for (File k : kids) deleteRec(k);
        dir.mkdirs();
    }

    private void deleteRec(File f) {
        File[] kids = f.listFiles();
        if (kids != null) for (File k : kids) deleteRec(k);
        f.delete();
    }

    private void phase(String title, int done, int total) {
        if (listener != null) listener.phase(title, done, total);
    }

    private void log(String line) {
        if (listener != null) listener.log(line);
    }
}
