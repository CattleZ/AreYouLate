# AreYouLate 分发包使用指南

如果您从他人处获得了`AreYouLate-1.0.zip`分发包，请按照以下步骤在您的计算机上安装和运行程序：

## Windows系统安装指南

1. **确保已安装Java**：
   - 您需要安装Java 11或更高版本
   - 可以从 [Adoptium官网](https://adoptium.net/) 下载并安装

2. **解压分发包**：
   - 右键点击`AreYouLate-1.0.zip`，选择"提取全部"
   - 选择一个容易找到的位置，如桌面或文档文件夹

3. **运行程序**：
   - 打开解压后的`AreYouLate-1.0`文件夹
   - 双击`start.bat`文件启动程序
   - 如果出现安全警告，请选择"允许运行"

## macOS/Linux系统安装指南

1. **确保已安装Java**：
   - 您需要安装Java 11或更高版本
   - macOS: 从 [Adoptium官网](https://adoptium.net/) 下载并安装
   - Linux: 使用包管理器安装，例如`sudo apt install openjdk-11-jre`(Ubuntu/Debian)

2. **解压分发包**：
   - 双击`AreYouLate-1.0.zip`进行解压，或在终端中运行:
     ```
     unzip AreYouLate-1.0.zip -d ~/Desktop
     ```

3. **运行程序**：
   - 打开终端，导航到解压后的目录:
     ```
     cd ~/Desktop/AreYouLate-1.0
     ```
   - 设置执行权限（第一次运行时需要）:
     ```
     chmod +x *.sh
     ```
   - 运行启动脚本:
     ```
     bash ./start.sh
     ```

## 故障排除

### Windows上的常见问题

1. **无法运行.bat文件**：
   - 确保您的系统允许运行脚本
   - 右键点击文件，选择"属性"，然后在底部勾选"解除锁定"（如果有此选项）

2. **找不到Java**：
   - 确认Java已正确安装
   - 打开命令提示符，输入`java -version`检查Java是否已安装及其版本

### macOS/Linux上的常见问题

1. **"权限被拒绝"错误**：
   - 确保已设置执行权限：`chmod +x *.sh`
   - 尝试使用`bash ./start.sh`而不是`./start.sh`

2. **JavaFX错误**：
   - 如果JavaFX模式不能正常工作，请尝试Swing模式（选项2）

3. **"command not found"错误**：
   - 确保您当前在解压后的AreYouLate-1.0目录中运行命令

## 更多帮助

如果您遇到其他问题，请联系程序提供者获取支持。
