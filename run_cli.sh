#!/bin/bash

# 解决自身路径问题
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" &> /dev/null && pwd )"
cd "$SCRIPT_DIR"

# 参数检查
if [ "$#" -ne 2 ]; then
    echo "用法: $0 <视频文件路径> <参考人脸图片路径>"
    exit 1
fi

VIDEO_PATH="$1"
REF_IMAGE_PATH="$2"

# 检查文件是否存在
if [ ! -f "$VIDEO_PATH" ]; then
    echo "错误: 视频文件不存在: $VIDEO_PATH"
    exit 1
fi

if [ ! -f "$REF_IMAGE_PATH" ]; then
    echo "错误: 参考图片文件不存在: $REF_IMAGE_PATH"
    exit 1
fi

# 设置JavaFX路径
JAVAFX_PATH="./libs/javafx-sdk-17.0.2/lib"

# 运行命令行应用程序
if [ -f "lib/are-you-late.jar" ]; then
    # 分发版本路径
    java -cp lib/are-you-late.jar com.facefinder.CommandLineApp "$VIDEO_PATH" "$REF_IMAGE_PATH"
else
    # 开发环境路径
    java -cp target/are-you-late-1.0-SNAPSHOT.jar com.facefinder.CommandLineApp "$VIDEO_PATH" "$REF_IMAGE_PATH"
fi
