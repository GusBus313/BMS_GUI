package com.bms.gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class BMS_Application extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/com/bms/gui/BMSView.fxml"));
        stage.setTitle("BMS GUI ");
        stage.setScene(new Scene(root, 1200, 820));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
