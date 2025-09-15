#!/bin/bash

# 解决自身路径问题
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" &> /dev/null && pwd )"
cd "$SCRIPT_DIR"

echo "AreYouLate - 视频人脸时间戳查找工具"
echo "====================================="
echo 
echo "请选择要使用的模式:"
echo "1) JavaFX图形界面模式 (可能在某些系统上不稳定)"
echo "2) Swing图形界面模式 (推荐)"
echo "3) 命令行模式 (CLI)"
echo "4) 退出"
echo 

read -p "请输入选项 [1-4]: " choice

case $choice in
    1)
        # 运行JavaFX GUI版本
        echo "启动JavaFX图形界面模式..."
        # 确保脚本可执行
        if [ ! -x "./run_gui.sh" ]; then
            chmod +x ./run_gui.sh
        fi
        bash ./run_gui.sh
        ;;
    2)
        # 运行Swing GUI版本
        echo "启动Swing图形界面模式..."
        # 确保脚本可执行
        if [ ! -x "./run_swing.sh" ]; then
            chmod +x ./run_swing.sh
        fi
        bash ./run_swing.sh
        ;;
    3)
        # 运行CLI版本
        echo "启动命令行模式..."
        read -p "请输入视频文件路径: " video_path
        read -p "请输入参考人脸图片路径: " face_path
        
        if [ -f "$video_path" ] && [ -f "$face_path" ]; then
            # 确保脚本可执行
            if [ ! -x "./run_cli.sh" ]; then
                chmod +x ./run_cli.sh
            fi
            bash ./run_cli.sh "$video_path" "$face_path"
        else
            echo "错误: 文件不存在，请检查路径"
            exit 1
        fi
        ;;
    4)
        echo "退出程序"
        exit 0
        ;;
    *)
        echo "无效选项，退出程序"
        exit 1
        ;;
esac
