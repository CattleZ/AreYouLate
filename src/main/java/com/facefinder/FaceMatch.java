package com.facefinder;

import javafx.scene.image.Image;

/**
 * 人脸匹配结果类
 */
public class FaceMatch {
    private final long timeStamp;       // 时间戳（毫秒）
    private final double confidence;    // 匹配置信度
    private final Image frameImage;     // 帧图像
    
    /**
     * 构造函数
     * 
     * @param timeStamp 时间戳（毫秒）
     * @param confidence 置信度/相似度分数 (0-1)
     * @param frameImage 包含标记人脸的帧图像
     */
    public FaceMatch(long timeStamp, double confidence, Image frameImage) {
        this.timeStamp = timeStamp;
        this.confidence = confidence;
        this.frameImage = frameImage;
    }
    
    /**
     * 获取时间戳
     * 
     * @return 时间戳（毫秒）
     */
    public long getTimeStamp() {
        return timeStamp;
    }
    
    /**
     * 获取匹配置信度
     * 
     * @return 置信度 (0-1)
     */
    public double getConfidence() {
        return confidence;
    }
    
    /**
     * 获取帧图像
     * 
     * @return 帧图像
     */
    public Image getFrameImage() {
        return frameImage;
    }
    
    @Override
    public String toString() {
        return String.format("时间戳: %d ms, 置信度: %.2f", timeStamp, confidence);
    }
}
