package com.tangchen.launcher.core;

import java.util.List;
import java.util.function.Consumer;

/**
 * 启动核心接口。
 *
 * 桌面版与安卓版的差异集中在这里：桌面不需要渲染器、触摸布局、SVE 适配，
 * 而需要 Java 运行时管理、原生 LWJGL natives、正版登录与自动更新。
 */
public interface LauncherCore {

    /** 探测本机可用 Java：返回 路径 -> 版本 描述 */
    List<JavaRuntime> detectJava();

    /**
     * 启动游戏。
     * @param version 版本 id
     * @param options 启动选项
     * @param log     日志回调（行）
     */
    Process launch(String version, LaunchOptions options, Consumer<String> log) throws Exception;

    /** 本机 Java 运行时 */
    final class JavaRuntime {
        public final String path;
        public final String version;
        public final int major;

        public JavaRuntime(String path, String version, int major) {
            this.path = path;
            this.version = version;
            this.major = major;
        }

        @Override public String toString() {
            return "Java " + major + "  (" + path + ")";
        }
    }

    /** 启动选项 */
    final class LaunchOptions {
        public int maxMemoryMb = 4096;
        public int minMemoryMb = 512;
        public String javaPath = "";
        public String jvmArgs = "";
        public String playerName = "Steve";
        public String uuid = "";
        public String accessToken = "";
        public int width = 854;
        public int height = 480;
        public boolean fullscreen = false;
        public boolean downloadAssets = true;   // 关闭则只用本地已有资源
    }
}
