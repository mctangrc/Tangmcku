@echo off
chcp 65001 >nul
echo 正在编译...
if not exist build\classes mkdir build\classes
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d build\classes @sources.txt
if errorlevel 1 ( echo 编译失败 & pause & exit /b 1 )
jar cfe build\TangChenL-Windows.jar com.tangchen.launcher.Main -C build\classes .
del sources.txt
echo 完成：build\TangChenL-Windows.jar
pause
