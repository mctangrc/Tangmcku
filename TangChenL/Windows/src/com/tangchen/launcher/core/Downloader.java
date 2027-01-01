package com.tangchen.launcher.core;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.function.Consumer;

/** 带进度、校验与重试的文件下载器 */
public final class Downloader {

    public interface Progress {
        void onBytes(long done, long total);
    }

    private static final String UA = "TangChenLauncher/1.0 (Windows)";

    private Downloader() {}

    public static byte[] getBytes(String url) throws IOException {
        HttpURLConnection c = open(url);
        try (InputStream in = c.getInputStream()) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return out.toByteArray();
        } finally {
            c.disconnect();
        }
    }

    public static String getText(String url) throws IOException {
        return new String(getBytes(url), java.nio.charset.StandardCharsets.UTF_8);
    }

    /** 下载到文件；已有且 sha1 匹配则跳过 */
    public static boolean download(String url, File target, String sha1,
                                   Progress progress, Consumer<String> log) throws IOException {
        if (target.isFile() && sha1 != null && sha1.equalsIgnoreCase(sha1Of(target))) {
            return false;
        }
        File parent = target.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
            throw new IOException("无法创建目录: " + parent);
        }
        File tmp = new File(target.getAbsolutePath() + ".part");

        IOException last = null;
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                HttpURLConnection c = open(url);
                long total = c.getContentLengthLong();
                try (InputStream in = c.getInputStream();
                     OutputStream out = new BufferedOutputStream(new FileOutputStream(tmp))) {
                    byte[] buf = new byte[16384];
                    long done = 0;
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        out.write(buf, 0, n);
                        done += n;
                        if (progress != null) progress.onBytes(done, total);
                    }
                } finally {
                    c.disconnect();
                }
                if (sha1 != null) {
                    String actual = sha1Of(tmp);
                    if (!sha1.equalsIgnoreCase(actual)) {
                        throw new IOException("校验失败: " + target.getName());
                    }
                }
                Files.move(tmp.toPath(), target.toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                return true;
            } catch (IOException e) {
                last = e;
                tmp.delete();
                if (log != null) log.accept("  重试 " + attempt + "/3：" + e.getMessage());
                try { Thread.sleep(400L * attempt); } catch (InterruptedException ignored) { }
            }
        }
        throw last == null ? new IOException("下载失败") : last;
    }

    public static String sha1Of(File f) {
        try (InputStream in = new FileInputStream(f)) {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
            StringBuilder sb = new StringBuilder();
            for (byte b : md.digest()) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private static HttpURLConnection open(String url) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestProperty("User-Agent", UA);
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        c.setInstanceFollowRedirects(true);
        int code = c.getResponseCode();
        if (code >= 400) {
            c.disconnect();
            throw new IOException("HTTP " + code + " " + url);
        }
        return c;
    }
}
