package com.tangchen.launcher.core;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 探测本机 Java 运行时并识别主版本 */
public final class JavaFinder {

    private static final Pattern VER = Pattern.compile("\"(?:1\\.)?(\\d+)[.\"_]");

    public static final class Java {
        public final String path;
        public final int major;
        public final String raw;

        Java(String path, int major, String raw) {
            this.path = path; this.major = major; this.raw = raw;
        }

        @Override public String toString() { return "Java " + major + " — " + path; }
    }

    private JavaFinder() {}

    /** 所有可用的 Java，按主版本降序 */
    public static List<Java> findAll() {
        LinkedHashSet<String> candidates = new LinkedHashSet<>();

        String javah = System.getenv("JAVA_HOME");
        if (javah != null) candidates.add(exeName(javah));

        String path = System.getenv("PATH");
        if (path != null) {
            for (String dir : path.split(File.pathSeparator)) {
                if (dir.trim().isEmpty()) continue;
                File f = new File(dir, exeName(null));
                if (f.isFile()) candidates.add(f.getAbsolutePath());
            }
        }

        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            String pf = System.getenv("ProgramFiles");
            String pf86 = System.getenv("ProgramFiles(x86)");
            for (String base : new String[]{pf, pf86}) {
                if (base == null) continue;
                File[] vendors = new File[]{new File(base, "Java"), new File(base, "Eclipse Adoptium"),
                        new File(base, "Microsoft"), new File(base, "BellSoft"), new File(base, "Zulu")};
                for (File v : vendors) {
                    File[] dirs = v.listFiles();
                    if (dirs == null) continue;
                    for (File d : dirs) {
                        File e = new File(d, "bin/javaw.exe");
                        if (e.isFile()) candidates.add(e.getAbsolutePath());
                        File e2 = new File(d, "bin/java.exe");
                        if (e2.isFile()) candidates.add(e2.getAbsolutePath());
                    }
                }
            }
        }

        List<Java> result = new ArrayList<>();
        for (String c : candidates) {
            File f = new File(c);
            if (!f.isFile()) continue;
            Java j = probe(f);
            if (j != null) result.add(j);
        }
        result.sort((a, b) -> Integer.compare(b.major, a.major));
        return result;
    }

    /** 探测单个可执行文件 */
    public static Java probe(File exe) {
        try {
            ProcessBuilder pb = new ProcessBuilder(exe.getAbsolutePath(), "-version");
            pb.redirectErrorStream(true);
            Process p = pb.start();
            StringBuilder sb = new StringBuilder();
            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) sb.append(line).append('\n');
            }
            p.waitFor();
            String out = sb.toString();
            Matcher m = VER.matcher(out);
            if (!m.find()) return null;
            int major = Integer.parseInt(m.group(1));
            if (major == 1) return null;
            return new Java(exe.getAbsolutePath(), major, out.split("\n")[0].trim());
        } catch (Exception e) {
            return null;
        }
    }

    /** 选版本：优先精确匹配，其次取 >= 要求的最低版本 */
    public static Java pick(List<Java> all, int required) {
        if (all == null || all.isEmpty()) return null;
        for (Java j : all) if (j.major == required) return j;
        Java best = null;
        for (Java j : all) {
            if (j.major >= required && (best == null || j.major < best.major)) best = j;
        }
        return best != null ? best : all.get(all.size() - 1);
    }

    private static String exeName(String home) {
        boolean win = System.getProperty("os.name", "").toLowerCase().contains("win");
        String name = win ? "java.exe" : "java";
        return home == null ? name : new File(new File(home, "bin"), name).getAbsolutePath();
    }
}
