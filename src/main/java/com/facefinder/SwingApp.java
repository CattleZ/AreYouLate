package com.facefinder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 使用Swing的GUI应用程序（替代JavaFX）
 */
public class SwingApp extends JFrame {
    private static final Logger logger = LoggerFactory.getLogger(SwingApp.class);
    
    private JTextField videoPathField;
    private JTextField facePathField;
    private JButton selectVideoButton;
    private JButton selectFaceButton;
    private JButton startButton;
    private JProgressBar progressBar;
    private JTextArea resultArea;
    private JLabel statusLabel;
    private JPanel topMatchesPanel;
    private JLabel[] matchImageLabels;
    private JLabel[] matchInfoLabels;
    
    private FaceDetector faceDetector;
    private VideoProcessor videoProcessor;
    private ExecutorService executorService;
    
    public SwingApp() {
        super("AreYouLate - 视频人脸时间戳查找工具");
        setupUI();
        initializeComponents();
    }
    
    private void setupUI() {
        // 设置窗口属性
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 750);
        setMinimumSize(new Dimension(800, 600)); // 设置最小窗口大小
        setLocationRelativeTo(null);
        
        // 添加窗口大小变化监听器
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                // 窗口大小变化时更新所有图像
                for (JLabel label : matchImageLabels) {
                    if (label != null && label.getIcon() != null) {
                        label.repaint();
                    }
                }
                // 重新验证和重绘整个面板
                if (topMatchesPanel != null) {
                    topMatchesPanel.revalidate();
                    topMatchesPanel.repaint();
                }
            }
        });
        
        // 创建面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 顶部控制面板
        JPanel controlPanel = new JPanel(new GridLayout(3, 1, 0, 5));
        
        // 视频选择行
        JPanel videoPanel = new JPanel(new BorderLayout(5, 0));
        videoPanel.add(new JLabel("视频文件:"), BorderLayout.WEST);
        videoPathField = new JTextField();
        videoPathField.setEditable(false);
        videoPanel.add(videoPathField, BorderLayout.CENTER);
        selectVideoButton = new JButton("选择视频");
        videoPanel.add(selectVideoButton, BorderLayout.EAST);
        controlPanel.add(videoPanel);
        
        // 人脸图片选择行
        JPanel facePanel = new JPanel(new BorderLayout(5, 0));
        facePanel.add(new JLabel("参考人脸:"), BorderLayout.WEST);
        facePathField = new JTextField();
        facePathField.setEditable(false);
        facePanel.add(facePathField, BorderLayout.CENTER);
        selectFaceButton = new JButton("选择图片");
        facePanel.add(selectFaceButton, BorderLayout.EAST);
        controlPanel.add(facePanel);
        
        // 操作行
        JPanel actionPanel = new JPanel(new BorderLayout(5, 0));
        startButton = new JButton("开始处理");
        startButton.setEnabled(false);
        actionPanel.add(startButton, BorderLayout.EAST);
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        actionPanel.add(progressBar, BorderLayout.CENTER);
        controlPanel.add(actionPanel);
        
        mainPanel.add(controlPanel, BorderLayout.NORTH);
        
                // 创建和配置分割面板
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setDividerLocation(300);
        splitPane.setResizeWeight(0.5); // 分割比例 50%/50%
        splitPane.setOneTouchExpandable(true); // 允许用户手动调整分割比例
        
        // 结果区域
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(resultArea);
        splitPane.setTopComponent(scrollPane);
        
        // 顶部匹配图片面板 - 使用GridLayout确保均匀分布
        topMatchesPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        topMatchesPanel.setBorder(BorderFactory.createTitledBorder("相似度最高的三个匹配"));
        
        // 创建图片标签数组
        matchImageLabels = new JLabel[3];
        matchInfoLabels = new JLabel[3];
        
        // 初始化图片面板
        for (int i = 0; i < 3; i++) {
            // 使用BorderLayout使图像标签可以自动扩展
            JPanel matchPanel = new JPanel(new BorderLayout(5, 5));
            matchPanel.setBorder(BorderFactory.createEtchedBorder());
            
            // 创建图片标签
            matchImageLabels[i] = new JLabel();
            matchImageLabels[i].setHorizontalAlignment(JLabel.CENTER);
            // 首选大小作为初始建议，但允许扩展
            matchImageLabels[i].setPreferredSize(new Dimension(320, 240));
            matchImageLabels[i].setVerticalAlignment(JLabel.CENTER);
            // 设置不透明，以确保正确绘制背景
            matchImageLabels[i].setOpaque(true);
            // 设置背景色以便于调试
            matchImageLabels[i].setBackground(new Color(240, 240, 240));
            // 设置边框以确保可见
            matchImageLabels[i].setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            
            // 添加大小变化监听器
            matchImageLabels[i].addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    // 当标签大小变化时，强制重绘
                    e.getComponent().repaint();
                }
            });
            
            matchPanel.add(matchImageLabels[i], BorderLayout.CENTER);
            
            // 创建信息标签
            matchInfoLabels[i] = new JLabel("暂无匹配");
            matchInfoLabels[i].setHorizontalAlignment(JLabel.CENTER);
            matchPanel.add(matchInfoLabels[i], BorderLayout.SOUTH);
            
            topMatchesPanel.add(matchPanel);
        }
        
        splitPane.setBottomComponent(topMatchesPanel);
        mainPanel.add(splitPane, BorderLayout.CENTER);
        
        // 状态栏
        statusLabel = new JLabel("准备就绪");
        mainPanel.add(statusLabel, BorderLayout.SOUTH);
        
        // 添加到窗口
        setContentPane(mainPanel);
    }
    
    private void initializeComponents() {
        try {
            // 初始化OpenCV
            nu.pattern.OpenCV.loadLocally();
            logger.info("OpenCV已成功加载");
            
            // 初始化人脸检测器和视频处理器
            faceDetector = new FaceDetector();
            videoProcessor = new VideoProcessor(faceDetector);
            executorService = Executors.newSingleThreadExecutor();
            
            // 设置进度回调
            videoProcessor.setOnProgressUpdate(progress -> {
                SwingUtilities.invokeLater(() -> {
                    int percent = (int) (progress * 100);
                    progressBar.setValue(percent);
                    statusLabel.setText("处理进度: " + percent + "%");
                });
            });
            
            // 设置匹配发现回调
            videoProcessor.setOnMatchFound(match -> {
                String timeStamp = formatTimeStamp(match.getTimeStamp());
                String confidence = String.format("%.2f", match.getConfidence() * 100);
                String matchText = "找到匹配! 时间: " + timeStamp + ", 相似度: " + confidence + "%\n";
                
                SwingUtilities.invokeLater(() -> {
                    resultArea.append(matchText);
                });
            });
            
            // 设置按钮动作
            selectVideoButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    JFileChooser fileChooser = new JFileChooser();
                    fileChooser.setDialogTitle("选择视频文件");
                    fileChooser.setFileFilter(new FileNameExtensionFilter(
                            "视频文件", "mp4", "avi", "mov", "mkv"));
                    
                    int result = fileChooser.showOpenDialog(SwingApp.this);
                    if (result == JFileChooser.APPROVE_OPTION) {
                        File selectedFile = fileChooser.getSelectedFile();
                        videoPathField.setText(selectedFile.getAbsolutePath());
                        updateStartButtonState();
                    }
                }
            });
            
            selectFaceButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    JFileChooser fileChooser = new JFileChooser();
                    fileChooser.setDialogTitle("选择参考人脸图片");
                    fileChooser.setFileFilter(new FileNameExtensionFilter(
                            "图片文件", "jpg", "jpeg", "png", "bmp"));
                    
                    int result = fileChooser.showOpenDialog(SwingApp.this);
                    if (result == JFileChooser.APPROVE_OPTION) {
                        File selectedFile = fileChooser.getSelectedFile();
                        facePathField.setText(selectedFile.getAbsolutePath());
                        updateStartButtonState();
                    }
                }
            });
            
            startButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    startProcessing();
                }
            });
            
        } catch (Exception e) {
            logger.error("初始化组件失败", e);
            JOptionPane.showMessageDialog(this,
                    "初始化失败: " + e.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
    
    private void updateStartButtonState() {
        boolean videoSelected = videoPathField.getText() != null && !videoPathField.getText().trim().isEmpty();
        boolean faceSelected = facePathField.getText() != null && !facePathField.getText().trim().isEmpty();
        startButton.setEnabled(videoSelected && faceSelected);
    }
    
    private void startProcessing() {
        // 重置UI
        resultArea.setText("");
        progressBar.setValue(0);
        
        // 清空图片面板
        for (int i = 0; i < 3; i++) {
            matchImageLabels[i].setIcon(null);
            matchInfoLabels[i].setText("暂无匹配");
        }
        
        // 禁用按钮
        selectVideoButton.setEnabled(false);
        selectFaceButton.setEnabled(false);
        startButton.setEnabled(false);
        
        // 获取文件路径
        final String videoPath = videoPathField.getText();
        final String facePath = facePathField.getText();
        
        // 在后台线程处理
        executorService.submit(() -> {
            try {
                    SwingUtilities.invokeLater(() -> {
                        statusLabel.setText("准备显示结果...");
                        
                        // 首先清空所有图像标签
                        for (int i = 0; i < matchImageLabels.length; i++) {
                            matchImageLabels[i].setIcon(null);
                            matchImageLabels[i].setText("加载中...");
                            matchInfoLabels[i].setText("处理中...");
                        }
                        
                        // 强制面板立即更新
                        topMatchesPanel.revalidate();
                        topMatchesPanel.repaint();
                    });
                    
                    List<FaceMatch> matches = videoProcessor.processVideo(videoPath, facePath);
                
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText(String.format("处理完成，找到 %d 个匹配", matches.size()));
                    resultArea.append("\n处理完成，找到 " + matches.size() + " 个匹配 (按相似度从高到低排序):\n");
                    
                    // 显示所有匹配
                    for (int i = 0; i < matches.size(); i++) {
                        FaceMatch match = matches.get(i);
                        String timeStamp = formatTimeStamp(match.getTimeStamp());
                        String confidence = String.format("%.2f", match.getConfidence() * 100);
                        resultArea.append((i + 1) + ". 时间: " + timeStamp + ", 相似度: " + confidence + "%\n");
                    }
                    
                    // 展示前三个最高相似度的匹配图片
                    int topCount = Math.min(3, matches.size());
                    for (int i = 0; i < topCount; i++) {
                        FaceMatch match = matches.get(i);
                        logger.info("处理第{}个匹配，时间戳: {}, 相似度: {}", 
                                   i+1, match.getTimeStamp(), match.getConfidence());
                        
                        if (match.getFrameImage() == null) {
                            logger.error("匹配#{}的帧图像为null", i+1);
                            matchImageLabels[i].setText("图像不可用");
                            continue;
                        }
                        
                        try {
                            // 直接使用JavaFX图像创建BufferedImage
                            ImageIcon icon = convertToSwingImage(match.getFrameImage());
                            if (icon != null) {
                                logger.info("成功转换图像为ImageIcon");
                                // 先清空图标，强制重置
                                matchImageLabels[i].setText("");
                                matchImageLabels[i].setIcon(null);
                                
                                // 创建并设置自定义图标
                                ScalableImageIcon scalableIcon = new ScalableImageIcon(icon.getImage());
                                matchImageLabels[i].setIcon(scalableIcon);
                                
                                // 立即强制重绘
                                matchImageLabels[i].invalidate();
                                matchImageLabels[i].validate();
                                matchImageLabels[i].repaint();
                                
                                // 确保布局管理器感知到变化
                                topMatchesPanel.revalidate();
                                
                                logger.info("已设置图标到标签 #{}，进行强制重绘", i+1);
                            } else {
                                logger.error("匹配#{}的图像转换失败", i+1);
                                matchImageLabels[i].setIcon(null);
                                matchImageLabels[i].setText("图像加载失败");
                            }
                        } catch (Exception e) {
                            logger.error("处理匹配#{}时发生异常", i+1, e);
                            matchImageLabels[i].setIcon(null);
                            matchImageLabels[i].setText("图像处理错误");
                        }
                        
                        String timeStamp = formatTimeStamp(match.getTimeStamp());
                        String confidence = String.format("%.2f", match.getConfidence() * 100);
                        matchInfoLabels[i].setText(String.format("<html>时间: %s<br>相似度: %s%%</html>", 
                                                                 timeStamp, confidence));
                    }
                    
                    // 强制重绘整个匹配面板
                    for (int i = 0; i < 3; i++) {
                        if (i < topCount) {
                            // 确保标签可见且大小正确
                            matchImageLabels[i].setVisible(true);
                            matchInfoLabels[i].setVisible(true);
                        } else {
                            // 清空未使用的标签
                            matchImageLabels[i].setIcon(null);
                            matchImageLabels[i].setText("暂无匹配");
                            matchInfoLabels[i].setText("暂无匹配");
                        }
                    }
                    
                    // 强制整个面板和窗口更新
                    topMatchesPanel.invalidate();
                    topMatchesPanel.validate();
                    topMatchesPanel.repaint();
                    
                    // 强制整个窗口更新
                    SwingApp.this.invalidate();
                    SwingApp.this.validate();
                    SwingApp.this.repaint();
                    
                    // 添加延迟后再次强制刷新
                    Timer refreshTimer = new Timer(500, e -> {
                        topMatchesPanel.revalidate();
                        topMatchesPanel.repaint();
                        SwingApp.this.revalidate();
                        SwingApp.this.repaint();
                        logger.info("执行了延迟刷新操作");
                    });
                    refreshTimer.setRepeats(false);
                    refreshTimer.start();
                    
                    // 重新启用按钮
                    selectVideoButton.setEnabled(true);
                    selectFaceButton.setEnabled(true);
                    startButton.setEnabled(true);
                });
            } catch (Exception e) {
                logger.error("视频处理出错", e);
                
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(SwingApp.this,
                            "处理视频时出错: " + e.getMessage(),
                            "错误",
                            JOptionPane.ERROR_MESSAGE);
                    
                    statusLabel.setText("处理失败");
                    
                    // 重新启用按钮
                    selectVideoButton.setEnabled(true);
                    selectFaceButton.setEnabled(true);
                    startButton.setEnabled(true);
                });
            }
        });
    }
    
    /**
     * 将JavaFX Image转换为Swing ImageIcon
     * 
     * @param fxImage JavaFX Image对象
     * @return Swing ImageIcon对象
     */
    private ImageIcon convertToSwingImage(javafx.scene.image.Image fxImage) {
        try {
            logger.info("开始转换JavaFX图像到Swing图像");
            if (fxImage == null) {
                logger.error("转换图像失败: 输入图像为null");
                return null;
            }
            
            // 使用AWT Robot截图作为替代方案
            java.awt.Image awtImage = createImageFromFXImage(fxImage);
            if (awtImage != null) {
                logger.info("图像转换成功");
                return new ImageIcon(awtImage);
            } else {
                logger.error("createImageFromFXImage返回null");
            }
            return null;
        } catch (Exception e) {
            logger.error("转换图像格式失败", e);
            return null;
        }
    }
    
    /**
     * 创建AWT Image从JavaFX Image
     * 简化版本，仅提供基本兼容性
     */
    private java.awt.Image createImageFromFXImage(javafx.scene.image.Image fxImage) {
        try {
            // 获取图像尺寸
            int width = (int) fxImage.getWidth();
            int height = (int) fxImage.getHeight();
            
            if (width <= 0 || height <= 0) {
                logger.error("无效的图像尺寸: {}x{}", width, height);
                return null;
            }
            
            logger.info("转换图像，尺寸: {}x{}", width, height);
            
            // 创建一个空白图像
            BufferedImage bufferedImage = new BufferedImage(
                width, height, BufferedImage.TYPE_INT_ARGB);
            
            // 手动填充像素数据 (简化版，性能不是最优)
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    javafx.scene.paint.Color fxColor = fxImage.getPixelReader().getColor(x, y);
                    int r = (int) (fxColor.getRed() * 255);
                    int g = (int) (fxColor.getGreen() * 255);
                    int b = (int) (fxColor.getBlue() * 255);
                    int a = (int) (fxColor.getOpacity() * 255);
                    int argb = (a << 24) | (r << 16) | (g << 8) | b;
                    bufferedImage.setRGB(x, y, argb);
                }
            }
            
            return bufferedImage;
        } catch (Exception e) {
            logger.error("创建AWT图像失败", e);
            return null;
        }
    }
    
    private String formatTimeStamp(long millis) {
        long totalSeconds = millis / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        long millisRemaining = millis % 1000;
        
        return String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, millisRemaining);
    }
    
    public static void main(String[] args) {
        // 设置系统外观
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            logger.warn("无法设置系统外观", e);
        }
        
        // 启动应用
        SwingUtilities.invokeLater(() -> {
            try {
                SwingApp app = new SwingApp();
                app.setVisible(true);
                logger.info("Swing GUI应用已启动");
            } catch (Exception e) {
                logger.error("启动Swing GUI应用失败", e);
                e.printStackTrace();
            }
        });
    }
    
    /**
     * 可缩放的ImageIcon类，自动适应父容器大小
     */
    private class ScalableImageIcon extends ImageIcon {
        private Image originalImage;
        private Image scaledImage;
        private int lastWidth = -1;
        private int lastHeight = -1;
        private Component parentComponent;
        
        public ScalableImageIcon(Image image) {
            super(image);
            this.originalImage = image;
        }
        
        private void updateScaledImage(int width, int height) {
            if (width > 0 && height > 0 && (width != lastWidth || height != lastHeight || scaledImage == null)) {
                // 更新缩放后的图像
                scaledImage = originalImage.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                lastWidth = width;
                lastHeight = height;
                logger.info("更新了缩放图像，新尺寸: {}x{}", width, height);
            }
        }
        
        @Override
        public int getIconWidth() {
            // 获取父容器宽度或返回合理的默认值
            if (parentComponent != null && parentComponent.getWidth() > 0) {
                return parentComponent.getWidth();
            }
            return 320; // 默认宽度
        }
        
        @Override
        public int getIconHeight() {
            // 获取父容器高度或返回合理的默认值
            if (parentComponent != null && parentComponent.getHeight() > 0) {
                return parentComponent.getHeight();
            }
            return 240; // 默认高度
        }
        
        @Override
        public synchronized void paintIcon(Component c, Graphics g, int x, int y) {
            // 保存父组件引用
            this.parentComponent = c;
            
            if (originalImage != null && c != null) {
                // 获取组件的实际尺寸
                int width = c.getWidth();
                int height = c.getHeight();
                
                // 如果组件尺寸无效，使用默认值
                if (width <= 0 || height <= 0) {
                    width = 320;
                    height = 240;
                }
                
                // 确保原始图像尺寸有效
                int imgWidth = originalImage.getWidth(c);
                int imgHeight = originalImage.getHeight(c);
                
                if (imgWidth <= 0 || imgHeight <= 0) {
                    logger.warn("原始图像尺寸无效: {}x{}", imgWidth, imgHeight);
                    return;
                }
                
                // 计算保持宽高比的尺寸
                double originalRatio = (double) imgWidth / imgHeight;
                int drawWidth, drawHeight;
                
                if (width / originalRatio <= height) {
                    // 宽度受限
                    drawWidth = width;
                    drawHeight = (int) (width / originalRatio);
                } else {
                    // 高度受限
                    drawHeight = height;
                    drawWidth = (int) (height * originalRatio);
                }
                
                // 计算居中位置
                int drawX = x + (width - drawWidth) / 2;
                int drawY = y + (height - drawHeight) / 2;
                
                // 根据当前尺寸更新缩放图像
                updateScaledImage(drawWidth, drawHeight);
                
                // 绘制缩放后的图像
                if (scaledImage != null) {
                    g.drawImage(scaledImage, drawX, drawY, c);
                    // 减少日志输出以提高性能
                    // logger.info("绘制缩放图像, 位置: ({},{}), 尺寸: {}x{}", drawX, drawY, drawWidth, drawHeight);
                } else {
                    g.drawImage(originalImage, drawX, drawY, drawWidth, drawHeight, c);
                    // logger.info("绘制原始图像(缩放), 位置: ({},{}), 尺寸: {}x{}", drawX, drawY, drawWidth, drawHeight);
                }
            } else {
                // 如果没有图像或组件，显示默认图标
                super.paintIcon(c, g, x, y);
            }
        }
    }
}
