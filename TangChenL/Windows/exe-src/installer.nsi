; ============================================================
;  唐辰L启动器 · Windows 安装包（32/64 位自适应）
;  构建：makensis installer.nsi
; ============================================================
Unicode true
SetCompressor /SOLID lzma
SetCompressorDictSize 32

!include "MUI2.nsh"
!include "LogicLib.nsh"
!include "x64.nsh"

!define APP_NAME      "唐辰L启动器"
!define APP_NAME_EN   "TangChen L Launcher"
!define APP_VERSION   "1.0.0"
!define APP_PUBLISHER "TangChen"
!define APP_EXE       "TangChenL.exe"
!define APP_REGKEY    "Software\Microsoft\Windows\CurrentVersion\Uninstall\TangChenL"

Name "${APP_NAME}"
BrandingText "${APP_NAME} v${APP_VERSION} (32/64 位)"
OutFile "TangChenL-Setup-${APP_VERSION}.exe"
InstallDir "$PROGRAMFILES64\TangChenL"
InstallDirRegKey HKLM "Software\TangChenL" "InstallDir"
RequestExecutionLevel admin
ShowInstDetails show
ShowUninstDetails show

VIProductVersion "1.0.0.0"
VIAddVersionKey "ProductName"     "${APP_NAME}"
VIAddVersionKey "FileDescription" "${APP_NAME} 安装程序"
VIAddVersionKey "FileVersion"     "${APP_VERSION}.0"
VIAddVersionKey "ProductVersion"  "${APP_VERSION}.0"
VIAddVersionKey "CompanyName"     "${APP_PUBLISHER}"
VIAddVersionKey "LegalCopyright"  "Copyright (C) 2026 ${APP_PUBLISHER}"

!define MUI_ICON   "app.ico"
!define MUI_UNICON "app.ico"
!define MUI_ABORTWARNING
!define MUI_FINISHPAGE_RUN "$INSTDIR\${APP_EXE}"
!define MUI_FINISHPAGE_RUN_TEXT "立即启动 ${APP_NAME}"
!define MUI_FINISHPAGE_LINK "需要 Java？点这里下载 JRE 17"
!define MUI_FINISHPAGE_LINK_LOCATION "https://adoptium.net/temurin/releases/?version=17"

!insertmacro MUI_PAGE_WELCOME
!insertmacro MUI_PAGE_LICENSE "EXE说明.md"
!insertmacro MUI_PAGE_DIRECTORY
!insertmacro MUI_PAGE_INSTFILES
!insertmacro MUI_PAGE_FINISH
!insertmacro MUI_UNPAGE_CONFIRM
!insertmacro MUI_UNPAGE_INSTFILES
!insertmacro MUI_LANGUAGE "SimpChinese"
!insertmacro MUI_LANGUAGE "English"

; 记录本机架构，卸载时用同一视图
Var IS64

Function .onInit
  ${If} ${RunningX64}
    StrCpy $IS64 "1"
    SetRegView 64
    StrCpy $INSTDIR "$PROGRAMFILES64\TangChenL"
  ${Else}
    StrCpy $IS64 "0"
    SetRegView 32
    StrCpy $INSTDIR "$PROGRAMFILES\TangChenL"
  ${EndIf}
FunctionEnd

Section "主程序" SecMain
  SectionIn RO
  SetOutPath "$INSTDIR"
  SetOverwrite on

  ; 按系统架构安装对应引导程序
  ${If} $IS64 == "1"
    File /oname=TangChenL.exe "TangChenL-x64.exe"
  ${Else}
    File /oname=TangChenL.exe "TangChenL-x86.exe"
  ${EndIf}

  ; 外部 jar：引导器优先使用它，自动更新就替换这个文件
  File "TangChenL-Windows.jar"
  File "EXE说明.md"

  !if /FileExists "jre\bin\javaw.exe"
    SetOutPath "$INSTDIR\jre"
    File /r "jre\*.*"
  !endif

  WriteRegStr HKLM "Software\TangChenL" "InstallDir" "$INSTDIR"
  WriteRegStr HKLM "${APP_REGKEY}" "DisplayName"     "${APP_NAME} (${APP_NAME_EN})"
  WriteRegStr HKLM "${APP_REGKEY}" "DisplayIcon"     "$INSTDIR\${APP_EXE}"
  WriteRegStr HKLM "${APP_REGKEY}" "DisplayVersion"  "${APP_VERSION}"
  WriteRegStr HKLM "${APP_REGKEY}" "Publisher"       "${APP_PUBLISHER}"
  WriteRegStr HKLM "${APP_REGKEY}" "InstallLocation" "$INSTDIR"
  WriteRegStr HKLM "${APP_REGKEY}" "UninstallString" '"$INSTDIR\Uninstall.exe"'
  WriteRegStr HKLM "${APP_REGKEY}" "QuietUninstallString" '"$INSTDIR\Uninstall.exe" /S'
  WriteRegDWORD HKLM "${APP_REGKEY}" "NoModify" 1
  WriteRegDWORD HKLM "${APP_REGKEY}" "NoRepair" 1

  WriteUninstaller "$INSTDIR\Uninstall.exe"
SectionEnd

Section "创建快捷方式" SecShortcuts
  CreateDirectory "$SMPROGRAMS\${APP_NAME}"
  CreateShortCut "$SMPROGRAMS\${APP_NAME}\${APP_NAME}.lnk" "$INSTDIR\${APP_EXE}" "" "$INSTDIR\${APP_EXE}" 0
  CreateShortCut "$SMPROGRAMS\${APP_NAME}\卸载 ${APP_NAME}.lnk" "$INSTDIR\Uninstall.exe"
  CreateShortCut "$DESKTOP\${APP_NAME}.lnk" "$INSTDIR\${APP_EXE}" "" "$INSTDIR\${APP_EXE}" 0
SectionEnd

Function .onInstSuccess
  IfFileExists "$INSTDIR\jre\bin\javaw.exe" javaOk
  IfFileExists "$PROGRAMFILES64\Eclipse Adoptium\*\bin\javaw.exe" javaOk
  IfFileExists "$PROGRAMFILES64\Java\*\bin\javaw.exe" javaOk
  IfFileExists "$PROGRAMFILES\Eclipse Adoptium\*\bin\javaw.exe" javaOk
  IfFileExists "$PROGRAMFILES\Java\*\bin\javaw.exe" javaOk
  MessageBox MB_ICONINFORMATION|MB_OK "安装完成。$\r$\n$\r$\n注意：未在本机检测到 Java。$\r$\n程序需要 JRE 17 或以上版本（32 位系统请装 32 位 JRE），$\r$\n请到 https://adoptium.net 下载，或把 JRE 文件夹改名为 jre 放到安装目录。"
  Goto done
javaOk:
  DetailPrint "已检测到可用的 Java 运行环境"
done:
FunctionEnd

Section "Uninstall"
  SetRegView 64
  Delete "$INSTDIR\${APP_EXE}"
  Delete "$INSTDIR\TangChenL-Windows.jar"
  Delete "$INSTDIR\TangChenL-Windows.jar.new"
  Delete "$INSTDIR\TangChenL-Windows.jar.bak"
  Delete "$INSTDIR\EXE说明.md"
  Delete "$INSTDIR\Uninstall.exe"
  RMDir /r "$INSTDIR\jre"
  RMDir "$INSTDIR"

  Delete "$SMPROGRAMS\${APP_NAME}\${APP_NAME}.lnk"
  Delete "$SMPROGRAMS\${APP_NAME}\卸载 ${APP_NAME}.lnk"
  RMDir "$SMPROGRAMS\${APP_NAME}"
  Delete "$DESKTOP\${APP_NAME}.lnk"
  DeleteRegKey HKLM "${APP_REGKEY}"
  DeleteRegKey HKLM "Software\TangChenL"
  Delete "$TEMP\TangChenL\app.jar"
  RMDir "$TEMP\TangChenL"
SectionEnd
