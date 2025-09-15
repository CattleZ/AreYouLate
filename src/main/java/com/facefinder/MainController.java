package com.facefinder;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.List;

/**
 * 主视图控制器类
 */
public class MainController {
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);

    @FXML
    private Button selectVideoButton;
    
    @FXML
    private Button selectReferenceImageButton;
    
    @FXML
    private Button startProcessingButton;
    
    @FXML
    private ImageView referenceImageView;
    
    @FXML
    private ImageView currentFrameView;
    
    @FXML
    private ListView<String> resultListView;
    
    @FXML
    private ProgressBar progressBar;
    
    @FXML
    private Label statusLabel;
    
    private File videoFile;
    private File referenceImageFile;
    private FaceDetector faceDetector;
    private VideoProcessor videoProcessor;
    
    @FXML
    public void initialize() {
        logger.info("初始化控制器");
        faceDetector = new FaceDetector();
        videoProcessor = new VideoProcessor(faceDetector);
        startProcessingButton.setDisable(true);
        
        // 注册视频处理事件监听器
        videoProcessor.setOnMatchFound(match -> {
            String timeStamp = formatTimeStamp(match.getTimeStamp());
            String confidence = String.format("%.2f", match.getConfidence() * 100);
            String resultText = String.format("时间: %s, 相似度: %s%%", timeStamp, confidence);
            
            // 在JavaFX应用线程中更新UI
            javafx.application.Platform.runLater(() -> {
                resultListView.getItems().add(resultText);
                currentFrameView.setImage(match.getFrameImage());
            });
        });
        
        // 注册进度更新监听器
        videoProcessor.setOnProgressUpdate(progress -> {
            javafx.application.Platform.runLater(() -> {
                progressBar.setProgress(progress);
                statusLabel.setText(String.format("处理进度: %.1f%%", progress * 100));
            });
        });
    }
    
    @FXML
    private void handleSelectVideo(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("选择视频文件");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("视频文件", "*.mp4", "*.avi", "*.mov", "*.mkv")
        );
        
        videoFile = fileChooser.showOpenDialog(selectVideoButton.getScene().getWindow());
        if (videoFile != null) {
            logger.info("已选择视频文件: {}", videoFile.getAbsolutePath());
            statusLabel.setText("已选择视频: " + videoFile.getName());
            updateStartButtonState();
        }
    }
    
    @FXML
    private void handleSelectReferenceImage(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("选择参考人脸图片");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("图片文件", "*.jpg", "*.jpeg", "*.png", "*.bmp")
        );
        
        referenceImageFile = fileChooser.showOpenDialog(selectReferenceImageButton.getScene().getWindow());
        if (referenceImageFile != null) {
            logger.info("已选择参考图片: {}", referenceImageFile.getAbsolutePath());
            Image image = new Image(referenceImageFile.toURI().toString());
            referenceImageView.setImage(image);
            statusLabel.setText("已选择参考图片: " + referenceImageFile.getName());
            updateStartButtonState();
        }
    }
    
    @FXML
    private void handleStartProcessing(ActionEvent event) {
        if (videoFile == null || referenceImageFile == null) {
            showAlert(Alert.AlertType.ERROR, "错误", "请先选择视频和参考图片");
            return;
        }
        
        // 清空之前的结果
        resultListView.getItems().clear();
        currentFrameView.setImage(null);
        
        // 禁用按钮，避免重复处理
        startProcessingButton.setDisable(true);
        selectVideoButton.setDisable(true);
        selectReferenceImageButton.setDisable(true);
        
        // 启动处理线程
        new Thread(() -> {
            try {
                statusLabel.setText("正在处理视频...");
                List<FaceMatch> matches = videoProcessor.processVideo(
                    videoFile.getAbsolutePath(), 
                    referenceImageFile.getAbsolutePath()
                );
                
                javafx.application.Platform.runLater(() -> {
                    statusLabel.setText(String.format("处理完成，找到 %d 个匹配", matches.size()));
                    selectVideoButton.setDisable(false);
                    selectReferenceImageButton.setDisable(false);
                    startProcessingButton.setDisable(false);
                });
            } catch (Exception e) {
                logger.error("视频处理过程中出错", e);
                javafx.application.Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "处理错误", "视频处理过程中出错: " + e.getMessage());
                    statusLabel.setText("处理失败");
                    selectVideoButton.setDisable(false);
                    selectReferenceImageButton.setDisable(false);
                    startProcessingButton.setDisable(false);
                });
            }
        }).start();
    }
    
    private void updateStartButtonState() {
        startProcessingButton.setDisable(videoFile == null || referenceImageFile == null);
    }
    
    private String formatTimeStamp(long millis) {
        long totalSeconds = millis / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        long millisRemaining = millis % 1000;
        
        return String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, millisRemaining);
    }
    
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
