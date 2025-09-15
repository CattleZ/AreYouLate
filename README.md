# AreYouLate - 视频人脸时间戳查找工具

这是一个Java应用程序，可以在视频中寻找特定人像并输出该人像出现的时间戳。

## 功能特点

- 从视频文件中检测人脸
- 通过与参考图片比对，识别特定的人物
- 记录并显示人物出现的准确时间
- 结果按相似度从高到低排序
- 支持不同视频格式（mp4, avi, mov, mkv等）
- 提供图形界面和命令行两种使用方式

## 技术栈

- Java 11+
- JavaFX/Swing - 用户界面（两种选择）
- OpenCV - 视频处理和人脸识别
- Maven - 项目管理和构建
- SLF4J/Logback - 日志记录

## 系统要求

- Java 11 或更高版本
- Maven 3.6 或更高版本
- 足够的内存用于视频处理（建议至少4GB）

## 安装和使用

### 快速开始

这个仓库已经包含了预编译的JAR文件和运行脚本，最简单的使用方法是：

```bash
# 克隆仓库或下载源代码
git clone https://github.com/yourusername/AreYouLate.git
cd AreYouLate

# 运行启动脚本（会提供图形界面和命令行两种选择）
./start.sh
```

### 使用图形界面模式

1. 运行 `./start.sh` 并选择选项 1 (JavaFX图形界面模式) 或选项 2 (Swing图形界面模式，推荐)
2. 在应用程序窗口中，点击"选择视频"按钮选择要分析的视频文件
3. 点击"选择参考人脸图片"按钮选择包含目标人物的图片
4. 点击"开始处理"按钮开始分析
5. 处理完成后，结果区域会显示找到的匹配及其时间戳

### 使用命令行模式

如果您希望直接使用命令行，可以使用以下命令：

```bash
./run_cli.sh <视频文件路径> <参考人脸图片路径>
```

例如：
```bash
./run_cli.sh samples/shipin.mp4 samples/face.png
```

## 从源代码构建

如果您想从源代码构建项目：

1. 确保已安装Java 11+和Maven 3.6+
2. 克隆此仓库：
   ```
   git clone https://github.com/yourusername/AreYouLate.git
   cd AreYouLate
   ```

3. 使用Maven构建项目：
   ```
   mvn clean package
   ```

4. 运行应用程序：
   ```
   ./start.sh
   ```

## 配置调整

您可以在以下文件中调整参数：

- `FaceDetector.java`: 修改`SIMILARITY_THRESHOLD`以调整匹配阈值（默认0.4）
- `VideoProcessor.java`: 修改`frameStep`以调整视频帧采样频率

## 注意事项

- 人脸识别的准确性取决于参考图片的质量和视频中的人脸清晰度
- 处理大型视频文件可能需要较长时间
- 确保参考图片中人脸清晰可见，最好是正面照

## Windows 运行指南

### 系统要求
- Windows 7/8/10/11 (64位系统)
- Java 11或更高版本 (可从 [Oracle官网](https://www.oracle.com/java/technologies/javase-jdk11-downloads.html) 或 [AdoptOpenJDK](https://adoptopenjdk.net/) 下载)
- 至少4GB内存

### 安装步骤
1. 确保您的Windows系统已安装Java 11或更高版本
   ```
   打开命令提示符，输入: java -version
   ```
   应显示Java版本信息，确认版本号为11或更高

2. 下载AreYouLate发行包并解压到任意位置

3. 运行程序
   - 双击`start.bat`文件启动应用程序
   - 或在命令提示符中，导航到解压目录并执行:
     ```
     cd 路径\到\AreYouLate
     start.bat
     ```

### 无需Java版本
如果您不想安装Java，可以下载包含JRE的捆绑版本：

1. 下载`AreYouLate-Bundle-Windows.zip`
2. 解压到任意位置
3. 双击`start.bat`启动程序

捆绑版本包含所有必要的运行环境，无需单独安装Java。

### 使用说明
1. 程序启动后，会显示模式选择菜单
2. 选择您需要的模式：
   - 选项1: JavaFX图形界面 (如果遇到问题，请使用选项2)
   - 选项2: Swing图形界面 (推荐，兼容性最好)
   - 选项3: 命令行模式

3. 在Swing图形界面中：
   - 点击"选择视频"选择要分析的视频文件
   - 点击"选择图片"选择参考人脸图片
   - 点击"开始处理"开始分析
   - 处理完成后，结果将按相似度从高到低排列显示

4. 在命令行模式中：
   - 输入视频文件的完整路径
   - 输入参考人脸图片的完整路径
   - 程序将直接开始处理并在控制台显示结果

## 项目架构与技术要点

### 整体架构
AreYouLate采用模块化设计，主要由以下几个核心组件组成：

1. **用户界面层**：
   - JavaFX GUI (`MainApp.java`, `MainController.java`)
   - Swing GUI (`SwingApp.java`) 
   - 命令行界面 (`CommandLineApp.java`)

2. **核心处理层**：
   - 人脸检测器 (`FaceDetector.java`)
   - 视频处理器 (`VideoProcessor.java`)

3. **数据模型**：
   - 人脸匹配结果 (`FaceMatch.java`)

### 关键技术实现

#### 1. 人脸检测与比对
- 使用OpenCV的Haar级联分类器进行人脸检测
- 提取人脸特征并进行归一化处理
- 通过模板匹配算法计算相似度评分
- 设置相似度阈值，过滤低相似度匹配结果

#### 2. 视频处理优化
- 帧采样技术：不处理每一帧，而是按一定间隔采样（提高性能）
- 进度反馈机制：实时更新处理进度
- 结果排序：按相似度从高到低排序，方便用户查看最相关结果

#### 3. 跨平台兼容性
- 提供多种界面选择（JavaFX, Swing, CLI）以适应不同系统环境
- 使用Maven管理依赖，确保构建一致性
- 分离核心逻辑与界面代码，提高可维护性

#### 4. 性能考量
- 使用多线程处理：UI线程与处理线程分离
- 图像预处理：转灰度、归一化等提高比对效率
- 可配置参数：允许用户调整关键参数优化性能与精度平衡

## 常见问题

**Q: 程序无法启动JavaFX图形界面？**
A: 在某些系统（特别是macOS）上，JavaFX可能会遇到兼容性问题。请尝试使用Swing图形界面（选项2）或命令行模式（选项3）。

**Q: 无法找到匹配的人脸？**
A: 尝试调低`FaceDetector.java`中的`SIMILARITY_THRESHOLD`值（如降至0.3），然后重新编译。

**Q: 程序运行很慢？**
A: 增加`VideoProcessor.java`中的`frameStep`值可以加快处理速度，但可能会降低检测精度。

**Q: Windows下双击启动脚本没有反应？**
A: 确保Java正确安装且添加到系统PATH中。或尝试在命令提示符中手动运行启动脚本。或下载包含JRE的捆绑版本。

## 许可证

此项目基于MIT许可证开源。
