# AreYouLate 程序分发与安装说明

本文档提供了如何将AreYouLate程序分发给其他用户，以及如何在其他计算机上安装和运行该程序的说明。

## 分发包内容

我们已经创建了一个完整的分发包 `AreYouLate-1.0.zip`，包含以下内容：

- `lib/are-you-late.jar` - 主程序JAR文件，包含所有依赖项
- `samples/` - 示例视频和人脸图片
- `logs/` - 日志文件目录
- 启动脚本
  - `start.sh` 和 `start.bat` - 主启动脚本
  - `run_swing.sh` 和 `run_swing.bat` - Swing GUI启动脚本
  - `run_gui.sh` 和 `run_gui.bat` - JavaFX GUI启动脚本
  - `run_cli.sh` 和 `run_cli.bat` - 命令行启动脚本
- `README.md` - 程序说明文档
- `INSTALL.txt` - 安装说明

## 系统要求

运行AreYouLate程序需要以下系统环境：

1. Java运行时环境(JRE) 11或更高版本
2. 足够的内存用于视频处理（建议至少4GB）

## 创建捆绑JRE版本（无需安装Java）

为了让用户无需安装Java就能运行应用程序，我们提供了一个捆绑JRE的打包脚本。

### 创建捆绑JRE版本

1. 确保您有Java 11或更高版本（需要jlink工具）
   ```bash
   java -version
   ```

2. 赋予脚本执行权限
   ```bash
   chmod +x package-bundle.sh
   ```

3. 执行打包脚本
   ```bash
   ./package-bundle.sh
   ```

4. 脚本会创建以下输出：
   - `dist/AreYouLate-Bundle/` - 包含应用程序和精简版JRE的目录
   - `dist/AreYouLate-Bundle-Windows.zip` - 可分发的ZIP压缩包

### 捆绑JRE版本优势

- 用户无需安装Java即可运行程序
- 使用精简版JRE，只包含必要的Java模块，减小体积
- 启动脚本自动使用捆绑的JRE而非系统JRE
- 完全自包含，避免Java版本兼容性问题

### 捆绑JRE版本注意事项

- 分发包体积较大（约150-200MB）
- 目前只支持Windows 64位系统
- 需要为每种目标操作系统创建单独的捆绑包

## 安装说明

### Windows系统

1. 下载并安装Java 11或更高版本（如果尚未安装）
   - 从[Adoptium](https://adoptium.net/)下载Java
   - 按照安装向导完成安装

2. 解压缩`AreYouLate-1.0.zip`文件到任意目录

3. 双击`start.bat`启动程序

### macOS/Linux系统

1. 下载并安装Java 11或更高版本（如果尚未安装）
   - macOS: 从[Adoptium](https://adoptium.net/)下载Java
   - Linux: 使用包管理器安装，例如`sudo apt install openjdk-11-jre`（Ubuntu/Debian）

2. 解压缩`AreYouLate-1.0.zip`文件到任意目录

3. 打开终端，导航到解压目录
   ```
   cd path/to/AreYouLate-1.0
   ```

4. 设置脚本执行权限
   ```
   chmod +x *.sh
   ```

5. 运行启动脚本
   ```
   ./start.sh
   ```

## 使用方法

启动程序后，您可以选择以下运行模式：

1. **JavaFX图形界面模式** - 在某些系统上可能不稳定
2. **Swing图形界面模式（推荐）** - 兼容性最好的图形界面
3. **命令行模式** - 适用于批处理或自动化场景

### 图形界面使用步骤

1. 点击"选择视频"按钮选择要分析的视频文件
2. 点击"选择参考人脸图片"按钮选择包含目标人物的图片
3. 点击"开始处理"按钮开始分析
4. 处理完成后，结果区域会显示找到的匹配及其时间戳（按相似度从高到低排序）

### 命令行使用步骤

在命令行模式下，直接提供视频文件和参考人脸图片路径：

**Windows:**
```
run_cli.bat path\to\video.mp4 path\to\face.jpg
```

**macOS/Linux:**
```
./run_cli.sh path/to/video.mp4 path/to/face.jpg
```

## 使用捆绑JRE版本（Windows）

如果您使用的是捆绑JRE版本（AreYouLate-Bundle-Windows.zip）：

1. 解压缩ZIP文件到任意位置
2. 双击`start.bat`启动程序
3. 按照屏幕提示选择运行模式

这个版本无需安装Java，已包含所有必要的运行环境。

## 故障排除

- **JavaFX图形界面无法启动** - 请尝试使用Swing图形界面或命令行模式
- **程序运行缓慢** - 视频文件大小和复杂度会影响处理速度
- **找不到匹配人脸** - 确保参考图片中人脸清晰可见，尝试不同角度的人脸图片

## 联系与支持

如有任何问题或需要支持，请联系开发者。

---

感谢您使用AreYouLate！
