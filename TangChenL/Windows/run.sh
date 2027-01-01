#!/usr/bin/env bash
# Linux / macOS 下试运行（开发用）
cd "$(dirname "$0")"
exec java -Xmx1g -jar build/TangChenL-Windows.jar "$@"
