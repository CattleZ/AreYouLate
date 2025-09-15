#!/bin/bash

# AreYouLate 打包脚本
# 创建一个可以在其他计算机上运行的发行版

# 设置版本和输出目录
VERSION="1.0"
PACKAGE_NAME="AreYouLate-$VERSION"
OUTPUT_DIR="dist/$PACKAGE_NAME"

# 输出信息
echo "开始打包 AreYouLate $VERSION..."

# 先清理和构建项目
echo "正在构建项目..."
mvn clean package -DskipTests

# 创建分发目录结构
echo "创建分发目录..."
mkdir -p "$OUTPUT_DIR"
mkdir -p "$OUTPUT_DIR/lib"
mkdir -p "$OUTPUT_DIR/lib/javafx/lib"
mkdir -p "$OUTPUT_DIR/samples"
mkdir -p "$OUTPUT_DIR/logs"

# 复制JAR文件
echo "复制可执行JAR文件..."
cp target/are-you-late-1.0-SNAPSHOT.jar "$OUTPUT_DIR/lib/are-you-late.jar"

# 复制JavaFX库（如果存在）
if [ -d "libs/javafx-sdk-17.0.2/lib" ]; then
    echo "复制JavaFX库..."
    cp -r libs/javafx-sdk-17.0.2/lib/* "$OUTPUT_DIR/lib/javafx/lib/"
else
    echo "警告: JavaFX库不存在，JavaFX GUI模式可能无法正常工作"
fi

# 复制脚本文件
echo "复制启动脚本..."
cp start.sh "$OUTPUT_DIR/"
cp run_cli.sh "$OUTPUT_DIR/"
cp run_gui.sh "$OUTPUT_DIR/"
cp run_swing.sh "$OUTPUT_DIR/"
cp fix_permissions.sh "$OUTPUT_DIR/"
cp fix_permissions.bat "$OUTPUT_DIR/"

# 创建Windows批处理文件
echo "创建Windows启动文件..."
cat > "$OUTPUT_DIR/start.bat" << 'EOF'
@echo off
REM 设置工作目录为脚本所在目录
cd /d "%~dp0"

echo AreYouLate - 视频人脸时间戳查找工具
echo =====================================
echo.
echo 请选择要使用的模式:
echo 1) JavaFX图形界面模式 (可能在某些系统上不稳定)
echo 2) Swing图形界面模式 (推荐)
echo 3) 命令行模式 (CLI)
echo 4) 退出
echo.

set /p choice="请输入选项 [1-4]: "

if "%choice%"=="1" (
    echo 启动JavaFX图形界面模式...
    call run_gui.bat
) else if "%choice%"=="2" (
    echo 启动Swing图形界面模式...
    call run_swing.bat
) else if "%choice%"=="3" (
    echo 启动命令行模式...
    set /p video_path="请输入视频文件路径: "
    set /p face_path="请输入参考人脸图片路径: "
    
    if exist "%video_path%" (
        if exist "%face_path%" (
            call run_cli.bat "%video_path%" "%face_path%"
        ) else (
            echo 错误: 参考人脸图片文件不存在，请检查路径
            exit /b 1
        )
    ) else (
        echo 错误: 视频文件不存在，请检查路径
        exit /b 1
    )
) else if "%choice%"=="4" (
    echo 退出程序
    exit /b 0
) else (
    echo 无效选项，退出程序
    exit /b 1
)
EOF

cat > "$OUTPUT_DIR/run_swing.bat" << 'EOF'
@echo off
REM 运行Swing GUI应用程序
java -cp lib\are-you-late.jar com.facefinder.SwingApp
EOF

cat > "$OUTPUT_DIR/run_gui.bat" << 'EOF'
@echo off
REM 设置JavaFX路径
set JAVAFX_PATH=lib\javafx\lib

REM 设置JVM参数
set JVM_OPTS=-Dglass.disableThreadChecks=true -Dprism.order=sw

REM 运行JavaFX GUI应用程序
java %JVM_OPTS% --module-path %JAVAFX_PATH% --add-modules javafx.controls,javafx.fxml -jar lib\are-you-late.jar
EOF

cat > "$OUTPUT_DIR/run_cli.bat" << 'EOF'
@echo off
REM 参数检查
if "%~1"=="" (
    echo 用法: %0 ^<视频文件路径^> ^<参考人脸图片路径^>
    exit /b 1
)
if "%~2"=="" (
    echo 用法: %0 ^<视频文件路径^> ^<参考人脸图片路径^>
    exit /b 1
)

REM 检查文件是否存在
if not exist "%~1" (
    echo 错误: 视频文件不存在: %~1
    exit /b 1
)
if not exist "%~2" (
    echo 错误: 参考图片文件不存在: %~2
    exit /b 1
)

REM 运行命令行应用程序
java -cp lib\are-you-late.jar com.facefinder.CommandLineApp "%~1" "%~2"
EOF

# 设置文件权限
echo "设置执行权限..."
chmod +x "$OUTPUT_DIR/start.sh"
chmod +x "$OUTPUT_DIR/run_cli.sh"
chmod +x "$OUTPUT_DIR/run_gui.sh"
chmod +x "$OUTPUT_DIR/run_swing.sh"
chmod +x "$OUTPUT_DIR/fix_permissions.sh"

# 添加权限保持提示
echo "添加文件权限保持属性..."
if [[ "$OSTYPE" == "darwin"* ]]; then
    # MacOS的特殊处理
    xattr -c "$OUTPUT_DIR/start.sh"
    xattr -c "$OUTPUT_DIR/run_cli.sh"
    xattr -c "$OUTPUT_DIR/run_gui.sh"
    xattr -c "$OUTPUT_DIR/run_swing.sh"
    
    # 使用zip的-X选项保留扩展属性
    ZIP_OPTS="-X"
else
    # Linux/其他系统
    ZIP_OPTS=""
fi

# 复制样例文件
echo "复制样例文件..."
cp -r samples/* "$OUTPUT_DIR/samples/"

# 复制README
echo "复制README文件..."
cp README.md "$OUTPUT_DIR/"

# 创建安装说明
echo "创建安装说明..."
cat > "$OUTPUT_DIR/INSTALL.txt" << 'EOF'
AreYouLate - 视频人脸时间戳查找工具
======================================

安装说明:

1. 确保您的系统已安装Java 11或更高版本
   - 检查Java版本: java -version
   - 如果未安装Java，请从 https://adoptium.net/ 下载并安装

2. 首次运行时，可能需要修复脚本权限:
   - Windows: 无需特殊操作
   - macOS/Linux: 在终端中运行以下命令
     chmod +x fix_permissions.sh
     ./fix_permissions.sh
   
3. 启动应用程序:
   - Windows: 双击 start.bat
   - macOS/Linux: 在终端中运行 ./start.sh

3. 应用程序包含三种运行模式:
   - JavaFX图形界面模式 (在某些系统上可能不稳定)
   - Swing图形界面模式 (推荐)
   - 命令行模式

4. 如果您希望直接运行特定模式:
   - Swing GUI: 运行 run_swing.bat (Windows) 或 ./run_swing.sh (macOS/Linux)
   - JavaFX GUI: 运行 run_gui.bat (Windows) 或 ./run_gui.sh (macOS/Linux)
   - 命令行: 运行 run_cli.bat <视频文件> <参考图片> (Windows) 或 ./run_cli.sh <视频文件> <参考图片> (macOS/Linux)

5. 样例文件位于 samples 目录中

如需更多信息，请查看 README.md 文件。
EOF

# 创建压缩包
echo "创建发行版压缩包..."
cd dist
if [[ -n "$ZIP_OPTS" ]]; then
    zip $ZIP_OPTS -r "$PACKAGE_NAME.zip" "$PACKAGE_NAME"
else
    zip -r "$PACKAGE_NAME.zip" "$PACKAGE_NAME"
fi
cd ..

echo "完成! 发行版已创建: dist/$PACKAGE_NAME.zip"
echo "可以将此压缩包分发给其他用户。"
