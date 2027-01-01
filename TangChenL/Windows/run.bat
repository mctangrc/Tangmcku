@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion
title 唐辰L启动器

set "APP=%~dp0TangChenL-Windows.jar"

where javaw >nul 2>nul
if errorlevel 1 (
    if defined JAVA_HOME (
        set "JAVA=%JAVA_HOME%\bin\javaw.exe"
    ) else (
        echo.
        echo  [!] 未找到 Java。
        echo      请安装 JRE 17 或以上，或设置环境变量 JAVA_HOME 指向 JDK 目录。
        echo.
        pause
        exit /b 1
    )
) else (
    set "JAVA=javaw"
)

start "" "%JAVA%" -Xmx1g -Dsun.java2d.uiScale.enabled=true -jar "%APP%"
exit /b 0
