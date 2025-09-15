# AreYouLate 项目开发指南

这个文档包含了开发 AreYouLate 应用程序的关键信息和指南。

## 项目概述

AreYouLate 是一个 Java 应用程序，用于在视频中检测特定人脸并记录其出现的时间戳。它使用 OpenCV 进行视频处理和人脸识别，JavaFX 构建用户界面。

## 核心功能

- 视频文件加载和解析
- 人脸检测与特征提取
- 人脸相似度比较
- 时间戳记录与格式化
- 结果可视化

## 开发重点

1. **性能优化**：
   - 视频帧采样而非逐帧处理
   - 并行处理多个视频帧
   - 使用更高效的人脸检测算法

2. **准确性提升**：
   - 改进人脸特征提取
   - 调整相似度阈值
   - 处理不同光照和角度的人脸

3. **用户体验**：
   - 提供进度反馈
   - 支持中断和恢复处理
   - 结果排序和过滤

## 潜在改进方向

- 添加人脸跟踪功能（不仅检测还要跟踪）
- 支持多人脸同时检测
- 实现更高级的人脸识别模型（如深度学习模型）
- 添加批处理功能处理多个视频

## 开发环境

- Java 11+
- Maven 3.6+
- OpenCV 4.7.0
- JavaFX 17.0.2

## 关键文件

- `MainApp.java` - 应用入口
- `FaceDetector.java` - 人脸检测核心逻辑
- `VideoProcessor.java` - 视频处理核心逻辑
- `MainController.java` - UI控制器

## 项目结构

```
src/main/java/com/facefinder/
├── MainApp.java              # 应用入口点
├── MainController.java       # UI控制器
├── FaceDetector.java         # 人脸检测逻辑
├── VideoProcessor.java       # 视频处理逻辑
└── FaceMatch.java            # 人脸匹配结果类

src/main/resources/
├── fxml/                     # JavaFX UI布局
│   └── MainView.fxml         # 主界面布局
├── haarcascades/             # OpenCV级联分类器
│   └── haarcascade_frontalface_alt2.xml
└── logback.xml               # 日志配置
```
