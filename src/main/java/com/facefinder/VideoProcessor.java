package com.facefinder;

import javafx.scene.image.Image;
import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.videoio.VideoCapture;
import org.opencv.videoio.Videoio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 视频处理器类，用于分析视频中的人脸
 */
public class VideoProcessor {
    private static final Logger logger = LoggerFactory.getLogger(VideoProcessor.class);
    
    private final FaceDetector faceDetector;
    private Consumer<FaceMatch> onMatchFound;
    private Consumer<Double> onProgressUpdate;
    
    /**
     * 构造函数
     * 
     * @param faceDetector 人脸检测器实例
     */
    public VideoProcessor(FaceDetector faceDetector) {
        this.faceDetector = faceDetector;
    }
    
    /**
     * 设置匹配发现回调
     */
    public void setOnMatchFound(Consumer<FaceMatch> onMatchFound) {
        this.onMatchFound = onMatchFound;
    }
    
    /**
     * 设置进度更新回调
     */
    public void setOnProgressUpdate(Consumer<Double> onProgressUpdate) {
        this.onProgressUpdate = onProgressUpdate;
    }
    
    /**
     * 处理视频，查找特定人脸
     * 
     * @param videoPath 视频文件路径
     * @param referenceImagePath 参考人脸图像路径
     * @return 匹配结果列表
     */
    public List<FaceMatch> processVideo(String videoPath, String referenceImagePath) {
        logger.info("开始处理视频: {}", videoPath);
        List<FaceMatch> matches = new ArrayList<>();
        
        // 提取参考人脸特征
        Mat referenceFaceFeatures;
        try {
            referenceFaceFeatures = faceDetector.extractFaceFeatures(referenceImagePath);
            logger.info("成功提取参考人脸特征");
        } catch (Exception e) {
            logger.error("提取参考人脸特征失败", e);
            throw new RuntimeException("提取参考人脸特征失败: " + e.getMessage(), e);
        }
        
        // 打开视频文件
        VideoCapture videoCapture = new VideoCapture();
        if (!videoCapture.open(videoPath)) {
            logger.error("无法打开视频文件: {}", videoPath);
            throw new RuntimeException("无法打开视频文件: " + videoPath);
        }
        
        try {
            // 获取视频信息
            double fps = videoCapture.get(Videoio.CAP_PROP_FPS);
            int totalFrames = (int) videoCapture.get(Videoio.CAP_PROP_FRAME_COUNT);
            double durationInSeconds = totalFrames / fps;
            
            logger.info("视频信息 - FPS: {}, 总帧数: {}, 时长: {} 秒", fps, totalFrames, durationInSeconds);
            
            // 每隔多少帧检查一次，用于提高处理速度
            int frameStep = (int) (fps / 4); // 每0.25秒检查一次，提高检测频率
            if (frameStep < 1) frameStep = 1;
            
            Mat frame = new Mat();
            int frameCount = 0;
            
            // 处理视频帧
            while (videoCapture.read(frame)) {
                frameCount++;
                
                // 每隔frameStep帧处理一次，提高效率
                if (frameCount % frameStep != 0) {
                    continue;
                }
                
                // 计算当前时间戳
                long timeStampMillis = (long) (frameCount / fps * 1000);
                
                // 更新进度
                double progress = (double) frameCount / totalFrames;
                if (onProgressUpdate != null) {
                    onProgressUpdate.accept(progress);
                }
                
                // 在当前帧中查找匹配的人脸
                List<FaceDetector.MatchResult> frameMatches = faceDetector.findMatchingFaces(frame, referenceFaceFeatures);
                
                if (!frameMatches.isEmpty()) {
                    logger.info("在时间 {} 秒找到 {} 个匹配人脸", timeStampMillis / 1000.0, frameMatches.size());
                    
                    // 处理所有匹配的人脸
                    for (FaceDetector.MatchResult match : frameMatches) {
                        // 标记出人脸位置
                        Mat markedFrame = frame.clone();
                        Rect faceRect = match.getFaceRect();
                        Imgproc.rectangle(
                            markedFrame, 
                            faceRect.tl(), 
                            faceRect.br(), 
                            new Scalar(0, 255, 0), 
                            3
                        );
                        
                        // 添加文本标注
                        String matchText = String.format("相似度: %.2f%%", match.getSimilarity() * 100);
                        Point textPosition = new Point(faceRect.x, faceRect.y - 10);
                        Imgproc.putText(
                            markedFrame,
                            matchText,
                            textPosition,
                            Imgproc.FONT_HERSHEY_SIMPLEX,
                            0.7,
                            new Scalar(0, 255, 0),
                            2
                        );
                        
                        // 转换为JavaFX图像
                        Image frameImage = matToImage(markedFrame);
                        
                        if (frameImage == null) {
                            logger.error("无法将Mat转换为JavaFX图像，跳过此匹配");
                            continue;
                        }
                        
                        logger.info("创建了帧图像，尺寸: {}x{}", frameImage.getWidth(), frameImage.getHeight());
                        
                        // 创建匹配对象
                        FaceMatch faceMatch = new FaceMatch(timeStampMillis, match.getSimilarity(), frameImage);
                        matches.add(faceMatch);
                        
                        // 调用回调
                        if (onMatchFound != null) {
                            onMatchFound.accept(faceMatch);
                        }
                    }
                }
            }
            
            // 按照相似度从大到小排序
            matches.sort((a, b) -> Double.compare(b.getConfidence(), a.getConfidence()));
            
            logger.info("视频处理完成，找到 {} 个匹配", matches.size());
            return matches;
            
        } finally {
            videoCapture.release();
        }
    }
    
    /**
     * 将OpenCV Mat转换为JavaFX Image
     */
    private Image matToImage(Mat frame) {
        try {
            // 创建存储图像数据的缓冲区
            MatOfByte buffer = new MatOfByte();
            Imgcodecs.imencode(".png", frame, buffer);
            
            byte[] imageData = buffer.toArray();
            logger.info("转换Mat到Image，数据大小: {} 字节", imageData.length);
            
            // 创建JavaFX图像
            Image image = new Image(new ByteArrayInputStream(imageData));
            logger.info("成功创建JavaFX图像，尺寸: {}x{}", image.getWidth(), image.getHeight());
            return image;
        } catch (Exception e) {
            logger.error("Mat转换为Image失败", e);
            return null;
        }
    }
}
