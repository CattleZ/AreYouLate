#!/bin/bash

# 解决自身路径问题
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" &> /dev/null && pwd )"
cd "$SCRIPT_DIR"

# 运行Swing GUI应用程序
if [ -f "lib/are-you-late.jar" ]; then
    # 分发版本路径
    java -cp lib/are-you-late.jar com.facefinder.SwingApp
else
    # 开发环境路径
    java -cp target/are-you-late-1.0-SNAPSHOT.jar com.facefinder.SwingApp
fi
