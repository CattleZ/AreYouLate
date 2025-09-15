#!/bin/bash

# 解决自身路径问题
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" &> /dev/null && pwd )"
cd "$SCRIPT_DIR"

# 设置JavaFX路径
if [ -d "./libs/javafx-sdk-17.0.2/lib" ]; then
    # 开发环境路径
    JAVAFX_PATH="./libs/javafx-sdk-17.0.2/lib"
elif [ -d "./lib/javafx/lib" ]; then
    # 分发版本路径
    JAVAFX_PATH="./lib/javafx/lib"
else
    echo "错误: 找不到JavaFX库。请确保JavaFX已安装或包含在分发包中。"
    exit 1
fi

# 设置JVM参数以修复MacOS上的问题
JVM_OPTS="-Dglass.disableThreadChecks=true -Dprism.order=sw -Djavafx.sg.pulseLogger=true -Djavafx.verbose=true"

# 运行应用程序
if [ -f "lib/are-you-late.jar" ]; then
    # 分发版本路径
    java $JVM_OPTS --module-path "$JAVAFX_PATH" --add-modules javafx.controls,javafx.fxml -jar lib/are-you-late.jar
else
    # 开发环境路径
    java $JVM_OPTS --module-path "$JAVAFX_PATH" --add-modules javafx.controls,javafx.fxml -jar target/are-you-late-1.0-SNAPSHOT.jar
fi
