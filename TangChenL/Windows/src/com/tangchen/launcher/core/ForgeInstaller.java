package com.tangchen.launcher.core;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Forge 安装：下载官方 installer 并以无界面模式运行。
 *
 * 官方 installer 会自己完成「下载库 → 打二进制补丁 → 生成版本」，
 * 但它假设原版已由官方启动器安装，因此需要我们先补齐原版 JSON。
 */
public final class ForgeInstaller {

    public static final class ForgeVersion {
        public String forge, mc;
        @Override public String toString() { return forge; }
    }

    private ForgeInstaller() {}

    /** 从官方 promotions_slim 取推荐/最新版本 */
    public static List<ForgeVersion> versions(String mcVersion) throws Exception {
        String url = "https://files.minecraftforge.net/net/minecraftforge/forge/promotions_slim.json";
        Map<String, Object> root = Json.parseObject(Downloader.getText(url));
        Map<String, Object> promos = Json.obj(root, "promos");
        List<ForgeVersion> out = new ArrayList<>();
        if (promos == null) return out;

        String recommended = Json.str(promos, mcVersion + "-recommended", null);
        String latest = Json.str(promos, mcVersion + "-latest", null);
        if (recommended != null) {
            ForgeVersion v = new ForgeVersion(); v.forge = recommended; v.mc = mcVersion;
            out.add(v);
        }
        if (latest != null && !latest.equals(recommended)) {
            ForgeVersion v = new ForgeVersion(); v.forge = latest; v.mc = mcVersion;
            out.add(v);
        }
        return out;
    }

    /** 运行一次安装器，返回退出码；只输出关键日志，避免刷屏 */
    private static int runInstaller(String javaPath, File installer, File gameDir,
                                    Consumer<String> log) throws Exception {
        List<String> cmd = new ArrayList<>();
        cmd.add(javaPath);
        cmd.add("-Djava.awt.headless=true");
        cmd.add("-jar");
        cmd.add(installer.getAbsolutePath());
        cmd.add("--installClient");

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.directory(gameDir);
        pb.redirectErrorStream(true);
        Process p = pb.start();

        try (BufferedReader r = new BufferedReader(
                new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            int patched = 0;
            while ((line = r.readLine()) != null) {
                if (log == null) continue;
                if (line.startsWith("  Patching")) {
                    if (patched++ % 50 == 0) log.accept("  打补丁进度 " + patched);
                } else if (line.contains("Download completed")) {
                    // 库下载逐条输出太吵，忽略
                } else if (line.contains("failed to download")
                        || line.contains("Error") || line.contains("error")) {
                    log.accept("  " + line.trim());
                } else if (line.contains("Successfully installed")
                        || line.contains("Injecting profile")) {
                    log.accept("  " + line.trim());
                }
            }
        }
        return p.waitFor();
    }

    /**
     * 安装 Forge。
     * @param javaPath 用于运行 installer 的 java（建议 Java 17）
     */
    public static String install(File gameDir, String mcVersion, String forgeVersion,
                                 String javaPath,
                                 Consumer<String> log) throws Exception {
        String full = mcVersion + "-" + forgeVersion;
        String id = mcVersion + "-forge-" + forgeVersion;

        // 已装则直接返回；仅看 JSON 不够，安装中断时 JSON 可能已写入但库不全
        File existing = new File(new File(gameDir, "versions"), id);
        File marker = new File(gameDir,
                "libraries/net/minecraftforge/forge/" + full + "/forge-" + full + "-client.jar");
        if (new File(existing, id + ".json").isFile() && marker.isFile()) {
            if (log != null) log.accept("Forge " + full + " 已安装（校验通过）");
            return id;
        }
        if (new File(existing, id + ".json").isFile()) {
            if (log != null) log.accept("检测到未完成的安装，重新执行安装器…");
        }

        // 1) 先补原版 JSON（installer 依赖）
        VanillaInstaller.ensureJson(gameDir, mcVersion, log);

        // 2) 下载 installer
        String url = "https://maven.minecraftforge.net/net/minecraftforge/forge/"
                + full + "/forge-" + full + "-installer.jar";
        File tmp = new File(gameDir, ".tangchen/forge-" + full + "-installer.jar");
        if (!tmp.getParentFile().isDirectory() && !tmp.getParentFile().mkdirs()) {
            throw new java.io.IOException("无法创建临时目录");
        }
        if (log != null) log.accept("下载 Forge 安装器…");
        Downloader.download(url, tmp, null, null, log);

        // 3) installer 要求工作目录里有 launcher_profiles.json
        File profiles = new File(gameDir, "launcher_profiles.json");
        if (!profiles.isFile()) {
            Files.write(profiles.toPath(),
                    "{\"profiles\":{},\"settings\":{},\"version\":3}"
                            .getBytes(StandardCharsets.UTF_8));
            if (log != null) log.accept("已创建 launcher_profiles.json");
        }

        // 4) 无界面运行 installer（自身不重试，失败后整体重试）
        int attempts = 3;
        int code = -1;
        for (int i = 1; i <= attempts; i++) {
            if (log != null) {
                log.accept("运行 Forge 安装器（第 " + i + "/" + attempts + " 次，"
                        + "打补丁可能需要几分钟）…");
            }
            code = runInstaller(javaPath, tmp, gameDir, log);
            if (code == 0) break;
            if (log != null && i < attempts) {
                log.accept("  安装器退出码 " + code + "，30 秒后重试（已下载的库会跳过）");
            }
            try { Thread.sleep(i < attempts ? 30000L : 0L); }
            catch (InterruptedException ignored) { }
        }
        if (code != 0) throw new IllegalStateException(
                "安装器失败（退出码 " + code + "），多为网络中断，请重试");

        File out = new File(new File(gameDir, "versions"), id);
        if (!new File(out, id + ".json").isFile()) {
            throw new IllegalStateException("安装器未生成版本 JSON，可能版本不兼容");
        }
        if (log != null) log.accept("Forge " + full + " 安装完成");
        tmp.delete();
        return id;
    }
}
