#!/bin/bash

# 权限修复脚本 - 在解压后运行此脚本可以修复可能的权限问题

echo "正在修复脚本权限..."

# 获取脚本所在目录
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" &> /dev/null && pwd )"
cd "$SCRIPT_DIR"

# 为所有.sh文件添加执行权限
chmod +x *.sh

echo "权限修复完成! 现在您可以运行 ./start.sh 启动程序。"
