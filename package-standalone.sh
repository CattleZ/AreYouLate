#!/bin/bash

# AreYouLate Windows独立打包脚本
# 此脚本用于创建完全独立的Windows可执行文件，不需要Java运行时环境
# 需要GraalVM和native-image组件预先安装

echo "===== AreYouLate Windows独立打包脚本 ====="
echo "开始创建不依赖Java的Windows可执行程序..."

# 确保脚本在项目根目录运行
if [ ! -f "pom.xml" ]; then
    echo "错误: 请在项目根目录运行此脚本!"
    exit 1
fi

# 检查GraalVM是否安装
if ! command -v native-image &> /dev/null; then
    echo "错误: 找不到GraalVM native-image工具!"
    echo "请安装GraalVM和native-image组件:"
    echo "1. 下载GraalVM: https://www.graalvm.org/downloads/"
    echo "2. 安装native-image: gu install native-image"
    exit 1
fi

# 创建输出目录
OUTPUT_DIR="dist/AreYouLate-Standalone"
mkdir -p "$OUTPUT_DIR"
mkdir -p "$OUTPUT_DIR/lib"
mkdir -p "$OUTPUT_DIR/samples"

# 清理和编译项目
echo "1. 清理和编译项目..."
mvn clean package -DskipTests

# 创建Windows原生可执行文件
echo "2. 创建Windows原生可执行文件..."
# 使用GraalVM native-image创建原生可执行文件
# 需要配置适当的Class Path和反射配置
NATIVE_IMAGE_ARGS=(
    -cp target/are-you-late-1.0-SNAPSHOT.jar:target/dependency/*
    --no-fallback
    --enable-all-security-services
    --allow-incomplete-classpath
    --report-unsupported-elements-at-runtime
    -H:ReflectionConfigurationFiles=src/main/resources/reflect-config.json
    -H:ResourceConfigurationFiles=src/main/resources/resource-config.json
    -H:+ReportExceptionStackTraces
    -H:Name=AreYouLate
    -H:Class=com.facefinder.SwingApp
    --target=windows-x86_64
)

# 创建Swing版本的原生可执行文件
echo "   创建Swing GUI版本..."
native-image "${NATIVE_IMAGE_ARGS[@]}"
if [ $? -ne 0 ]; then
    echo "错误: 创建原生可执行文件失败!"
    exit 1
fi

mv AreYouLate.exe "$OUTPUT_DIR/AreYouLate-Swing.exe"

# 创建CLI版本的原生可执行文件
echo "   创建命令行版本..."
NATIVE_IMAGE_ARGS=(
    -cp target/are-you-late-1.0-SNAPSHOT.jar:target/dependency/*
    --no-fallback
    --enable-all-security-services
    --allow-incomplete-classpath
    --report-unsupported-elements-at-runtime
    -H:ReflectionConfigurationFiles=src/main/resources/reflect-config.json
    -H:ResourceConfigurationFiles=src/main/resources/resource-config.json
    -H:+ReportExceptionStackTraces
    -H:Name=AreYouLateCLI
    -H:Class=com.facefinder.CommandLineApp
    --target=windows-x86_64
)

native-image "${NATIVE_IMAGE_ARGS[@]}"
if [ $? -ne 0 ]; then
    echo "错误: 创建CLI原生可执行文件失败!"
    exit 1
fi

mv AreYouLateCLI.exe "$OUTPUT_DIR/AreYouLate-CLI.exe"

# 复制OpenCV原生库
echo "3. 复制OpenCV原生库..."
# 对于Windows，我们需要复制适当的.dll文件
cp lib/opencv/windows_x86_64/*.dll "$OUTPUT_DIR/lib/"

# 复制示例文件
echo "4. 复制示例文件..."
cp samples/* "$OUTPUT_DIR/samples/" 2>/dev/null || :

# 创建启动脚本
echo "5. 创建Windows启动脚本..."
cat > "$OUTPUT_DIR/start.bat" << 'EOF'
@echo off
REM AreYouLate - 视频人脸时间戳查找工具
echo AreYouLate - 视频人脸时间戳查找工具
echo =====================================
echo.
echo 请选择要使用的模式:
echo 1) 图形界面模式 (Swing)
echo 2) 命令行模式 (CLI)
echo 3) 退出
echo.

set /p choice="请输入选项 [1-3]: "

if "%choice%"=="1" (
    echo 启动图形界面模式...
    start "" "AreYouLate-Swing.exe"
) else if "%choice%"=="2" (
    echo 启动命令行模式...
    set /p video_path="请输入视频文件路径: "
    set /p face_path="请输入参考人脸图片路径: "
    
    if exist "%video_path%" (
        if exist "%face_path%" (
            "AreYouLate-CLI.exe" "%video_path%" "%face_path%"
            pause
        ) else (
            echo 错误: 参考人脸图片文件不存在，请检查路径
            pause
            exit /b 1
        )
    ) else (
        echo 错误: 视频文件不存在，请检查路径
        pause
        exit /b 1
    )
) else if "%choice%"=="3" (
    echo 退出程序
    exit /b 0
) else (
    echo 无效选项，退出程序
    pause
    exit /b 1
)
EOF

# 创建README文件
echo "6. 创建README文件..."
cat > "$OUTPUT_DIR/README.txt" << 'EOF'
AreYouLate - 视频人脸时间戳查找工具 (独立版)
==========================================

这是AreYouLate应用程序的独立版本，无需安装Java或任何其他依赖即可运行。

使用说明:
---------
1. 双击'start.bat'文件启动应用程序
2. 从菜单中选择运行模式:
   - 选项1: 图形界面模式 (推荐大多数用户)
   - 选项2: 命令行模式 (适合批处理)

使用图形界面:
------------
1. 点击"选择视频"按钮选择要分析的视频文件
2. 点击"选择参考人脸图片"按钮选择包含目标人物的图片
3. 点击"开始处理"按钮开始分析
4. 处理完成后，结果区域会显示找到的匹配及其时间戳

使用命令行:
----------
直接提供视频文件路径和参考人脸图片路径，程序将立即开始处理。

示例:
----
示例文件位于samples目录中，可以用于测试程序功能。

注意事项:
--------
- 处理大型视频文件可能需要较长时间
- 确保参考图片中人脸清晰可见，最好是正面照
EOF

# 创建样本面板启动脚本
echo "7. 创建示例面板脚本..."
cat > "$OUTPUT_DIR/run_examples.bat" << 'EOF'
@echo off
REM AreYouLate - 示例面板
echo AreYouLate - 示例运行面板
echo ===========================
echo.
echo 选择一个示例运行:
echo 1) 运行示例1 (基本检测)
echo 2) 退出
echo.

set /p choice="请输入选项 [1-2]: "

if "%choice%"=="1" (
    echo 运行示例1...
    "AreYouLate-CLI.exe" "samples\video.mp4" "samples\face.jpg"
    pause
) else if "%choice%"=="2" (
    echo 退出程序
    exit /b 0
) else (
    echo 无效选项，退出程序
    pause
    exit /b 1
)
EOF

# 创建ZIP压缩包
echo "8. 创建ZIP压缩包..."
cd dist
zip -r "AreYouLate-Standalone-Windows.zip" "AreYouLate-Standalone"
cd ..

echo "===== 打包完成! ====="
echo "独立可执行程序已创建在: dist/AreYouLate-Standalone/"
echo "ZIP压缩包已创建: dist/AreYouLate-Standalone-Windows.zip"
echo ""
echo "注意:"
echo "1. 此脚本需要GraalVM和native-image组件来创建原生可执行文件"
echo "2. 某些Java特性可能在原生模式下不工作，可能需要额外配置"
echo "3. 如遇到问题，请参考GraalVM文档: https://www.graalvm.org/reference-manual/native-image/"
