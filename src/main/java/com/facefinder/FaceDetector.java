package com.facefinder;

import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.objdetect.FaceRecognizerSF;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * 人脸检测与识别类
 */
public class FaceDetector {
    private static final Logger logger = LoggerFactory.getLogger(FaceDetector.class);
    
    // 人脸检测器
    private CascadeClassifier faceDetector;
    
    // 人脸特征提取和比对模型
    private FaceRecognizerSF faceRecognizer;
    
    // 相似度阈值，低于此值视为不匹配
    private final double SIMILARITY_THRESHOLD = 0.4; // 降低阈值以提高匹配率
    
    /**
     * 构造函数，初始化人脸检测器
     */
    public FaceDetector() {
        try {
            // 加载预训练的人脸检测器级联分类器
            faceDetector = loadCascadeClassifier("/haarcascades/haarcascade_frontalface_alt2.xml");
            logger.info("人脸检测器已初始化");
            
            // 注意：在实际应用中，你可能需要使用更先进的模型如DNN或者TensorFlow模型
            // 这里简化处理，仅使用Haar级联分类器
        } catch (Exception e) {
            logger.error("初始化人脸检测器失败", e);
            throw new RuntimeException("无法初始化人脸检测器", e);
        }
    }
    
    /**
     * 从图片中提取人脸特征
     * 
     * @param imagePath 图片路径
     * @return 人脸特征矩阵
     */
    public Mat extractFaceFeatures(String imagePath) {
        logger.info("正在读取图片: {}", imagePath);
        File imageFile = new File(imagePath);
        if (!imageFile.exists() || !imageFile.isFile()) {
            logger.error("图片文件不存在: {}", imagePath);
            throw new IllegalArgumentException("图片文件不存在: " + imagePath);
        }
        
        Mat image = Imgcodecs.imread(imagePath);
        if (image.empty()) {
            logger.error("无法读取图片或图片格式不支持: {}", imagePath);
            throw new IllegalArgumentException("无法读取图片或图片格式不支持: " + imagePath);
        }
        
        logger.info("成功读取图片, 尺寸: {}x{}", image.width(), image.height());
        
        // 转为灰度图
        Mat grayImage = new Mat();
        Imgproc.cvtColor(image, grayImage, Imgproc.COLOR_BGR2GRAY);
        
        // 检测人脸
        MatOfRect faces = new MatOfRect();
        faceDetector.detectMultiScale(grayImage, faces);
        
        Rect[] facesArray = faces.toArray();
        if (facesArray.length == 0) {
            logger.warn("在图片中未检测到人脸: {}", imagePath);
            throw new IllegalArgumentException("在图片中未检测到人脸");
        }
        
        logger.info("在图片中检测到 {} 个人脸", facesArray.length);
        
        // 使用第一个检测到的人脸（假设主要是这个人脸）
        Rect faceRect = facesArray[0];
        Mat faceROI = new Mat(grayImage, faceRect);
        
        // 标准化人脸大小
        Mat normalizedFace = new Mat();
        Imgproc.resize(faceROI, normalizedFace, new Size(100, 100));
        
        // 在实际应用中，这里应该使用更先进的人脸特征提取方法
        // 例如DNN特征提取器或人脸嵌入模型
        // 简化处理，返回归一化后的人脸图像作为"特征"
        return normalizedFace;
    }
    
    /**
     * 比较两个人脸特征的相似度
     * 
     * @param features1 第一个人脸特征
     * @param features2 第二个人脸特征
     * @return 相似度分数 (0-1)，1表示完全匹配
     */
    public double compareFaces(Mat features1, Mat features2) {
        // 简化实现，使用模板匹配计算相似度
        // 在实际应用中，应该使用更先进的人脸比对算法
        
        Mat result = new Mat();
        Imgproc.matchTemplate(features1, features2, result, Imgproc.TM_CCOEFF_NORMED);
        
        double[] minVal = new double[1];
        double[] maxVal = new double[1];
        Point minLoc = new Point();
        Point maxLoc = new Point();
        
        Core.MinMaxLocResult mmr = Core.minMaxLoc(result);
        
        // 返回最大相似度值作为匹配分数
        return mmr.maxVal;
    }
    
    /**
     * 在图像中检测所有人脸
     * 
     * @param image 输入图像
     * @return 人脸矩形区域列表
     */
    public List<Rect> detectFaces(Mat image) {
        // 转为灰度图
        Mat grayImage = new Mat();
        Imgproc.cvtColor(image, grayImage, Imgproc.COLOR_BGR2GRAY);
        
        // 应用直方图均衡化，提高对比度
        Imgproc.equalizeHist(grayImage, grayImage);
        
        // 检测人脸
        MatOfRect faces = new MatOfRect();
        faceDetector.detectMultiScale(
            grayImage,
            faces,
            1.1,
            5,
            0,
            new Size(30, 30),
            new Size()
        );
        
        return faces.toList();
    }
    
    /**
     * 在指定的图像中查找与参考人脸相似的所有人脸
     * 
     * @param image 要搜索的图像
     * @param referenceFaceFeatures 参考人脸特征
     * @return 匹配的人脸及其相似度
     */
    public List<MatchResult> findMatchingFaces(Mat image, Mat referenceFaceFeatures) {
        List<MatchResult> matches = new ArrayList<>();
        List<Rect> faceRects = detectFaces(image);
        
        for (Rect faceRect : faceRects) {
            // 提取人脸区域
            Mat faceROI = new Mat(image, faceRect);
            
            // 转为灰度
            Mat grayFace = new Mat();
            Imgproc.cvtColor(faceROI, grayFace, Imgproc.COLOR_BGR2GRAY);
            
            // 标准化大小
            Mat normalizedFace = new Mat();
            Imgproc.resize(grayFace, normalizedFace, new Size(100, 100));
            
            // 计算相似度
            double similarity = compareFaces(normalizedFace, referenceFaceFeatures);
            
            // 如果相似度超过阈值，添加到结果中
            if (similarity >= SIMILARITY_THRESHOLD) {
                matches.add(new MatchResult(faceRect, similarity));
            }
        }
        
        return matches;
    }
    
    /**
     * 加载级联分类器
     */
    private CascadeClassifier loadCascadeClassifier(String resourcePath) throws IOException {
        // 从资源文件加载级联分类器XML
        Path tempFile = Files.createTempFile("cascade", ".xml");
        try (var inputStream = getClass().getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IOException("无法加载资源: " + resourcePath);
            }
            Files.copy(inputStream, tempFile, StandardCopyOption.REPLACE_EXISTING);
        }
        
        CascadeClassifier classifier = new CascadeClassifier(tempFile.toString());
        if (classifier.empty()) {
            throw new IOException("无法创建级联分类器");
        }
        
        return classifier;
    }
    
    /**
     * 匹配结果类，包含人脸位置和相似度
     */
    public static class MatchResult {
        private final Rect faceRect;
        private final double similarity;
        
        public MatchResult(Rect faceRect, double similarity) {
            this.faceRect = faceRect;
            this.similarity = similarity;
        }
        
        public Rect getFaceRect() {
            return faceRect;
        }
        
        public double getSimilarity() {
            return similarity;
        }
    }
}
