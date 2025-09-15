#!/bin/bash

# 设置JavaFX路径
JAVAFX_PATH="./libs/javafx-sdk-17.0.2/lib"

# 运行应用程序
java --module-path "$JAVAFX_PATH" --add-modules javafx.controls,javafx.fxml -jar target/are-you-late-1.0-SNAPSHOT.jar
