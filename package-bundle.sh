#!/bin/bash

# AreYouLate 捆绑JRE打包脚本
# 此脚本会创建一个包含精简版JRE的应用程序包，使其可以在没有安装Java的Windows电脑上运行

echo "===== AreYouLate 捆绑JRE打包脚本 ====="
echo "开始创建包含JRE的独立应用程序包..."

# 确保脚本在项目根目录运行
if [ ! -f "pom.xml" ]; then
    echo "错误: 请在项目根目录运行此脚本!"
    exit 1
fi

# 检查Java版本
JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
echo "检测到Java版本: $JAVA_VERSION"

# 检查jlink命令是否可用（Java 9+）
if ! command -v jlink &> /dev/null; then
    echo "错误: 找不到jlink命令! 请确保使用Java 9或更高版本。"
    exit 1
fi

# 创建输出目录
OUTPUT_DIR="dist/AreYouLate-Bundle"
mkdir -p "$OUTPUT_DIR"
mkdir -p "$OUTPUT_DIR/lib"
mkdir -p "$OUTPUT_DIR/samples"

# 清理和编译项目
echo "1. 清理和编译项目..."
mvn clean package -DskipTests

echo "2. 提取项目依赖..."
# 提取所有依赖项到lib目录
mvn dependency:copy-dependencies -DoutputDirectory=target/dependency

# 复制应用程序JAR文件
cp target/are-you-late-*.jar "$OUTPUT_DIR/lib/are-you-late.jar"

# 复制所有依赖项
echo "3. 复制依赖项..."
mkdir -p "$OUTPUT_DIR/lib/dependency"
cp -r target/dependency/* "$OUTPUT_DIR/lib/dependency/"

# 确保OpenCV原生库存在
echo "4. 复制OpenCV原生库..."
mkdir -p "$OUTPUT_DIR/lib/opencv"
mkdir -p "$OUTPUT_DIR/lib/opencv/windows_x86_64"
mkdir -p "$OUTPUT_DIR/lib/opencv/linux_x86_64"
mkdir -p "$OUTPUT_DIR/lib/opencv/mac_x86_64"

# 复制OpenCV库文件（如果存在）
if [ -d "lib/opencv" ]; then
    cp -r lib/opencv/* "$OUTPUT_DIR/lib/opencv/"
else
    echo "警告: 未找到OpenCV原生库，请确保将适当的库文件放入$OUTPUT_DIR/lib/opencv/目录中"
fi

# 创建精简版JRE
echo "5. 创建精简版JRE..."

# 确定要包含的模块
MODULES="java.base,java.desktop,java.logging,java.management,java.naming,java.sql,java.xml,jdk.unsupported"

# Windows JRE
echo "   创建Windows JRE..."
jlink \
  --add-modules $MODULES \
  --strip-debug \
  --no-man-pages \
  --no-header-files \
  --compress=2 \
  --output "$OUTPUT_DIR/jre-win"

# 创建适用于不同平台的启动脚本
echo "6. 创建启动脚本..."

# Windows批处理文件
cat > "$OUTPUT_DIR/start.bat" << 'EOF'
@echo off
REM AreYouLate - 视频人脸时间戳查找工具
REM 此版本包含精简版JRE，无需安装Java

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
            pause
            exit /b 1
        )
    ) else (
        echo 错误: 视频文件不存在，请检查路径
        pause
        exit /b 1
    )
) else if "%choice%"=="4" (
    echo 退出程序
    exit /b 0
) else (
    echo 无效选项，退出程序
    pause
    exit /b 1
)
EOF

# Windows JavaFX GUI启动脚本
cat > "$OUTPUT_DIR/run_gui.bat" << 'EOF'
@echo off
REM 设置本地JRE路径
set JAVA_HOME=%~dp0jre-win
set PATH=%JAVA_HOME%\bin;%PATH%

REM 设置JavaFX路径
set JAVAFX_PATH=lib\dependency\javafx-controls.jar;lib\dependency\javafx-fxml.jar;lib\dependency\javafx-graphics.jar;lib\dependency\javafx-base.jar;lib\dependency\javafx-swing.jar

REM 设置JVM参数
set JVM_OPTS=-Dglass.disableThreadChecks=true -Dprism.order=sw

REM 运行JavaFX GUI应用程序
"%JAVA_HOME%\bin\java" %JVM_OPTS% --module-path %JAVAFX_PATH% --add-modules javafx.controls,javafx.fxml -jar lib\are-you-late.jar
pause
EOF

# Windows Swing GUI启动脚本
cat > "$OUTPUT_DIR/run_swing.bat" << 'EOF'
@echo off
REM 设置本地JRE路径
set JAVA_HOME=%~dp0jre-win
set PATH=%JAVA_HOME%\bin;%PATH%

REM 设置类路径
set CP=lib\are-you-late.jar;lib\dependency\*

REM 添加OpenCV原生库路径
set PATH=%~dp0lib\opencv\windows_x86_64;%PATH%

REM 运行Swing GUI应用程序
"%JAVA_HOME%\bin\java" -cp %CP% com.facefinder.SwingApp
pause
EOF

# Windows CLI启动脚本
cat > "$OUTPUT_DIR/run_cli.bat" << 'EOF'
@echo off
REM 参数检查
if "%~1"=="" (
    echo 用法: %0 ^<视频文件路径^> ^<参考人脸图片路径^>
    pause
    exit /b 1
)
if "%~2"=="" (
    echo 用法: %0 ^<视频文件路径^> ^<参考人脸图片路径^>
    pause
    exit /b 1
)

REM 检查文件是否存在
if not exist "%~1" (
    echo 错误: 视频文件不存在: %~1
    pause
    exit /b 1
)
if not exist "%~2" (
    echo 错误: 参考图片文件不存在: %~2
    pause
    exit /b 1
)

REM 设置本地JRE路径
set JAVA_HOME=%~dp0jre-win
set PATH=%JAVA_HOME%\bin;%PATH%

REM 设置类路径
set CP=lib\are-you-late.jar;lib\dependency\*

REM 添加OpenCV原生库路径
set PATH=%~dp0lib\opencv\windows_x86_64;%PATH%

REM 运行命令行应用程序
"%JAVA_HOME%\bin\java" -cp %CP% com.facefinder.CommandLineApp "%~1" "%~2"
pause
EOF

# 复制示例文件
echo "7. 复制示例文件..."
cp -r samples/* "$OUTPUT_DIR/samples/" 2>/dev/null || :

# 创建README文件
echo "8. 创建README文件..."
cat > "$OUTPUT_DIR/README.txt" << 'EOF'
AreYouLate - 视频人脸时间戳查找工具 (自带JRE版)
===========================================

这是AreYouLate应用程序的自带JRE版本，无需在系统上安装Java即可运行。

使用说明:
---------
1. 双击'start.bat'文件启动应用程序
2. 从菜单中选择运行模式:
   - 选项1: JavaFX图形界面模式 (如果遇到问题，请使用选项2)
   - 选项2: Swing图形界面模式 (推荐，兼容性最好)
   - 选项3: 命令行模式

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
- 此版本包含精简版JRE，无需单独安装Java
- 处理大型视频文件可能需要较长时间
- 确保参考图片中人脸清晰可见，最好是正面照
EOF

# 创建ZIP压缩包
echo "9. 创建ZIP压缩包..."
cd dist
zip -r "AreYouLate-Bundle-Windows.zip" "AreYouLate-Bundle"
cd ..

echo "===== 打包完成! ====="
echo "包含JRE的应用程序包已创建在: dist/AreYouLate-Bundle/"
echo "ZIP压缩包已创建: dist/AreYouLate-Bundle-Windows.zip"
echo ""
echo "说明:"
echo "1. 此版本包含精简版JRE，文件大小约为150-200MB"
echo "2. 用户只需解压缩并运行start.bat，无需安装Java"
echo "3. 此版本仅适用于Windows 64位系统"
