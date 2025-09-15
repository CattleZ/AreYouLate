package com.facefinder;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Optional;

/**
 * 主应用入口类
 */
public class MainApp extends Application {
    private static final Logger logger = LoggerFactory.getLogger(MainApp.class);

    public static void main(String[] args) {
        logger.info("启动应用");
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            // 设置一些JavaFX属性，可能有助于解决MacOS上的问题
            System.setProperty("javafx.sg.warn", "true");
            System.setProperty("javafx.verbose", "true");
            
            // 设置线程异常处理器
            Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
                logger.error("未捕获的异常在线程: " + thread.getName(), throwable);
                Platform.runLater(() -> {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("错误");
                    alert.setHeaderText("发生未处理的异常");
                    alert.setContentText("错误信息: " + throwable.getMessage());
                    alert.showAndWait();
                });
            });
            
            // 加载FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MainView.fxml"));
            Parent root = loader.load();
            
            // 创建场景
            Scene scene = new Scene(root, 800, 600);
            
            // 配置主窗口
            primaryStage.setTitle("人脸时间戳查找器");
            primaryStage.setScene(scene);
            primaryStage.setOnCloseRequest(event -> {
                logger.info("应用程序正在关闭");
                Platform.exit();
            });
            
            // 显示窗口
            primaryStage.show();
            logger.info("应用UI已加载");
        } catch (Exception e) {
            logger.error("应用启动失败", e);
            showErrorAndExit("应用启动失败", e.getMessage());
        }
    }
    
    /**
     * 显示错误对话框并退出应用
     */
    private void showErrorAndExit(String header, String content) {
        try {
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("错误");
                alert.setHeaderText(header);
                alert.setContentText(content);
                Optional<ButtonType> result = alert.showAndWait();
                Platform.exit();
            });
        } catch (Exception e) {
            logger.error("无法显示错误对话框", e);
            System.exit(1);
        }
    }

    @Override
    public void init() throws Exception {
        super.init();
        logger.info("正在初始化应用...");
        
        // 初始化OpenCV
        try {
            // 确保OpenCV只被加载一次
            synchronized (MainApp.class) {
                nu.pattern.OpenCV.loadLocally();
            }
            logger.info("OpenCV已成功加载");
        } catch (Exception e) {
            logger.error("OpenCV加载失败", e);
            throw new RuntimeException("无法初始化OpenCV库，应用无法继续运行", e);
        }
    }
}
