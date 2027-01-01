/* 唐辰L启动器 · Windows 引导程序
 *
 * 职责：
 *   1. 优先使用 exe 同目录的 TangChenL-Windows.jar（便于自动更新替换）
 *      没有该文件时，把内嵌的 JAR 释放到 %TEMP%\TangChenL\app.jar
 *   2. 若存在 xxx.jar.new（自动更新下载好的新版本），先替换再启动
 *   3. 按 同目录 jre\ → JAVA_HOME → PATH 顺序找 javaw
 *   4. 拉起进程；出错时给出可执行的提示
 */
#include <windows.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#define APP_TITLE "TangChen L Launcher"
#define JAR_NAME  "TangChenL-Windows.jar"
#define JAR_NEW   "TangChenL-Windows.jar.new"

static void say(const char *msg, UINT icon) {
    MessageBoxA(NULL, msg, APP_TITLE, MB_OK | icon);
}

static int exists(const char *p) {
    return GetFileAttributesA(p) != INVALID_FILE_ATTRIBUTES;
}

/* 取 exe 所在目录（不含结尾反斜杠） */
static void exe_dir(char *out, size_t outsz) {
    char buf[MAX_PATH];
    if (!GetModuleFileNameA(NULL, buf, MAX_PATH)) { out[0] = 0; return; }
    char *slash = strrchr(buf, '\\');
    if (slash) *slash = 0;
    snprintf(out, outsz, "%s", buf);
}

/* 把内嵌的 jar 释放到 temp\TangChenL\app.jar */
static int extract_jar(char *out, size_t outsz) {
    HRSRC r = FindResourceA(NULL, MAKEINTRESOURCEA(1), RT_RCDATA);
    if (!r) return 0;
    HGLOBAL g = LoadResource(NULL, r);
    if (!g) return 0;
    void *p = LockResource(g);
    DWORD size = SizeofResource(NULL, r);
    if (!p || !size) return 0;

    char tmp[MAX_PATH];
    DWORD n = GetTempPathA(MAX_PATH, tmp);
    if (n == 0 || n > MAX_PATH) return 0;

    char dir[MAX_PATH];
    snprintf(dir, sizeof dir, "%sTangChenL", tmp);
    CreateDirectoryA(dir, NULL);
    snprintf(out, outsz, "%s\\app.jar", dir);

    WIN32_FILE_ATTRIBUTE_DATA fad;
    if (GetFileAttributesExA(out, GetFileExInfoStandard, &fad)) {
        if (fad.nFileSizeLow == size) return 1;
    }
    FILE *f = fopen(out, "wb");
    if (!f) return 0;
    fwrite(p, 1, size, f);
    fclose(f);
    return 1;
}

/* 若存在 .jar.new 且比当前 jar 新，替换之（下次启动生效） */
static void apply_pending_update(const char *dir) {
    char cur[MAX_PATH], nw[MAX_PATH], bak[MAX_PATH];
    snprintf(cur, sizeof cur, "%s\\" JAR_NAME, dir);
    snprintf(nw,  sizeof nw,  "%s\\" JAR_NEW,  dir);
    snprintf(bak, sizeof bak, "%s\\" JAR_NAME ".bak", dir);

    if (!exists(nw)) return;
    WIN32_FILE_ATTRIBUTE_DATA a, b;
    if (!GetFileAttributesExA(nw, GetFileExInfoStandard, &a)) return;
    if (a.nFileSizeLow == 0) { DeleteFileA(nw); return; }

    DeleteFileA(bak);
    if (exists(cur)) {
        if (GetFileAttributesExA(cur, GetFileExInfoStandard, &b)) {
            /* 新文件不比旧文件新就不替换 */
            if (CompareFileTime(&a.ftLastWriteTime, &b.ftLastWriteTime) <= 0) {
                DeleteFileA(nw);
                return;
            }
        }
        MoveFileA(cur, bak);
    }
    if (!MoveFileA(nw, cur)) {
        /* 还原 */
        MoveFileA(bak, cur);
    } else {
        DeleteFileA(bak);
    }
}

static int find_java(const char *dir, char *out, size_t outsz) {
    char cand[MAX_PATH];
    snprintf(cand, sizeof cand, "%s\\jre\\bin\\javaw.exe", dir);
    if (exists(cand)) { snprintf(out, outsz, "%s", cand); return 1; }

    const char *jh = getenv("JAVA_HOME");
    if (jh && *jh) {
        snprintf(cand, sizeof cand, "%s\\bin\\javaw.exe", jh);
        if (exists(cand)) { snprintf(out, outsz, "%s", cand); return 1; }
    }
    snprintf(out, outsz, "javaw.exe");
    return 1;
}

int WINAPI WinMain(HINSTANCE hInst, HINSTANCE hPrev, LPSTR cmdline, int show) {
    (void) hInst; (void) hPrev; (void) cmdline; (void) show;

    char dir[MAX_PATH];
    exe_dir(dir, sizeof dir);
    apply_pending_update(dir);

    /* 外部 jar 优先，便于自动更新 */
    char jar[MAX_PATH];
    snprintf(jar, sizeof jar, "%s\\" JAR_NAME, dir);
    if (!exists(jar)) {
        if (!extract_jar(jar, sizeof jar)) {
            say("无法释放程序文件到临时目录。\r\n请检查磁盘空间，或确认杀毒软件没有拦截。",
                MB_ICONERROR);
            return 1;
        }
    }

    char java[MAX_PATH];
    if (!find_java(dir, java, sizeof java)) {
        say("未找到 Java。\r\n请安装 JRE 17 或以上版本，\r\n或把 jre 文件夹放到本程序所在目录。",
            MB_ICONERROR);
        return 1;
    }

    char cmd[2048];
    snprintf(cmd, sizeof cmd,
             "\"%s\" -Xmx1024m -Dsun.java2d.uiScale.enabled=true -jar \"%s\"",
             java, jar);

    STARTUPINFOA si;
    PROCESS_INFORMATION pi;
    ZeroMemory(&si, sizeof si);
    si.cb = sizeof si;
    ZeroMemory(&pi, sizeof pi);

    if (!CreateProcessA(NULL, cmd, NULL, NULL, FALSE, 0, NULL, NULL, &si, &pi)) {
        char msg[512];
        snprintf(msg, sizeof msg,
                 "启动 Java 失败（错误码 %lu）。\r\n\r\n"
                 "请确认已安装 JRE 17 或以上版本：\r\nhttps://adoptium.net/",
                 GetLastError());
        say(msg, MB_ICONERROR);
        return 1;
    }
    CloseHandle(pi.hProcess);
    CloseHandle(pi.hThread);
    return 0;
}
