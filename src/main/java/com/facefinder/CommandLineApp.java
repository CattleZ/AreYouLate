package com.facefinder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.opencv.core.Mat;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.core.MatOfByte;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.util.List;

/**
 * 命令行版本的主应用程序
 */
public class CommandLineApp {
    private static final Logger logger = LoggerFactory.getLogger(CommandLineApp.class);
    
    // 输出目录名
    private static final String OUTPUT_DIR = "top_matches";

    public static void main(String[] args) {
        logger.info("启动命令行应用");
        
        try {
            // 初始化OpenCV
            nu.pattern.OpenCV.loadLocally();
            logger.info("OpenCV已成功加载");
            
            if (args.length < 2) {
                System.out.println("用法: java -cp are-you-late-1.0-SNAPSHOT.jar com.facefinder.CommandLineApp <视频文件路径> <参考人脸图片路径>");
                System.exit(1);
            }
            
            String videoPath = args[0];
            String referenceImagePath = args[1];
            
            // 检查文件是否存在
            File videoFile = new File(videoPath);
            File referenceImageFile = new File(referenceImagePath);
            
            if (!videoFile.exists()) {
                System.out.println("错误: 视频文件不存在: " + videoPath);
                System.exit(1);
            }
            
            if (!referenceImageFile.exists()) {
                System.out.println("错误: 参考图片不存在: " + referenceImagePath);
                System.exit(1);
            }
            
            // 创建输出目录
            File outputDir = new File(OUTPUT_DIR);
            if (!outputDir.exists()) {
                outputDir.mkdir();
                logger.info("创建输出目录: {}", outputDir.getAbsolutePath());
            }
            
            System.out.println("开始处理视频: " + videoPath);
            System.out.println("使用参考图片: " + referenceImagePath);
            System.out.println("相似度最高的三个匹配将保存到目录: " + outputDir.getAbsolutePath());
            
            // 创建人脸检测器和视频处理器
            FaceDetector faceDetector = new FaceDetector();
            VideoProcessor videoProcessor = new VideoProcessor(faceDetector);
            
            // 设置进度回调
            videoProcessor.setOnProgressUpdate(progress -> {
                int percent = (int) (progress * 100);
                if (percent % 10 == 0) { // 每10%显示一次进度
                    System.out.println("处理进度: " + percent + "%");
                }
            });
            
            // 设置匹配回调
            videoProcessor.setOnMatchFound(match -> {
                String timeStamp = formatTimeStamp(match.getTimeStamp());
                String confidence = String.format("%.2f", match.getConfidence() * 100);
                System.out.println("找到匹配! 时间: " + timeStamp + ", 相似度: " + confidence + "%");
            });
            
            // 处理视频
            List<FaceMatch> matches = videoProcessor.processVideo(videoPath, referenceImagePath);
            
            // 显示结果
            System.out.println("\n处理完成，找到 " + matches.size() + " 个匹配 (按相似度从高到低排序):");
            for (int i = 0; i < matches.size(); i++) {
                FaceMatch match = matches.get(i);
                String timeStamp = formatTimeStamp(match.getTimeStamp());
                String confidence = String.format("%.2f", match.getConfidence() * 100);
                System.out.println((i + 1) + ". 时间: " + timeStamp + ", 相似度: " + confidence + "%");
            }
            
            // 保存相似度最高的三个匹配图片
            if (matches.size() > 0) {
                System.out.println("\n正在保存相似度最高的匹配图片...");
                
                int topCount = Math.min(3, matches.size());
                for (int i = 0; i < topCount; i++) {
                    FaceMatch match = matches.get(i);
                    String timeStamp = formatTimeStamp(match.getTimeStamp()).replace(":", "-");
                    String fileName = String.format("match_%d_time_%s_similarity_%.0f.png", 
                                                  (i + 1), timeStamp, match.getConfidence() * 100);
                    
                    File outputFile = new File(outputDir, fileName);
                    
                    // 尝试保存图片
                    boolean saved = saveImage(match, outputFile);
                    
                    if (saved) {
                        System.out.println("已保存匹配 #" + (i + 1) + " 到文件: " + outputFile.getAbsolutePath());
                    } else {
                        System.out.println("警告: 无法保存匹配 #" + (i + 1) + " 到文件");
                    }
                }
                
                System.out.println("\n图片已保存到目录: " + outputDir.getAbsolutePath());
                System.out.println("您可以在文件浏览器中查看这些图片");
            }
            
        } catch (Exception e) {
            logger.error("程序运行错误", e);
            System.out.println("处理过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    /**
     * 保存图像到文件
     * 使用适合命令行环境的方法
     */
    private static boolean saveImage(FaceMatch match, File outputFile) {
        try {
            // 获取图像数据并将其写入文件
            javafx.scene.image.Image fxImage = match.getFrameImage();
            
            // 创建BufferedImage
            BufferedImage bufferedImage = new BufferedImage(
                (int) fxImage.getWidth(),
                (int) fxImage.getHeight(),
                BufferedImage.TYPE_INT_ARGB);
            
            // 复制像素数据
            for (int x = 0; x < fxImage.getWidth(); x++) {
                for (int y = 0; y < fxImage.getHeight(); y++) {
                    javafx.scene.paint.Color color = fxImage.getPixelReader().getColor(x, y);
                    int argb = ((int)(color.getOpacity() * 255) << 24) |
                               ((int)(color.getRed() * 255)     << 16) |
                               ((int)(color.getGreen() * 255)   << 8)  |
                                (int)(color.getBlue() * 255);
                    bufferedImage.setRGB(x, y, argb);
                }
            }
            
            // 写入文件
            ImageIO.write(bufferedImage, "png", outputFile);
            return true;
            
        } catch (Exception e) {
            logger.error("保存图片失败: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * 格式化时间戳为可读格式
     */
    private static String formatTimeStamp(long millis) {
        long totalSeconds = millis / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        long millisRemaining = millis % 1000;
        
        return String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, millisRemaining);
    }
}
