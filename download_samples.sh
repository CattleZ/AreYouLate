#!/bin/bash

# 创建示例目录
mkdir -p samples

# 下载示例视频和图片
echo "正在下载示例视频和图片，这可能需要一些时间..."

# 下载一个示例视频
curl -L -o samples/sample_video.mp4 https://download.samplelib.com/mp4/sample-5s.mp4

# 下载一个示例人脸图片
curl -L -o samples/sample_face.jpg https://github.com/opencv/opencv/raw/master/samples/data/faces/mona-lisa.jpg

echo "示例文件下载完成。"
echo "现在您可以运行: ./run_cli.sh samples/sample_video.mp4 samples/sample_face.jpg"
