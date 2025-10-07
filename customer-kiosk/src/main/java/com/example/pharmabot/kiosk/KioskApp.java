package com.example.pharmabot.kiosk;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class KioskApp extends Application {
  @Override
  public void start(Stage stage) {
    Parent root = new KioskView().getRoot();  
    stage.setScene(new Scene(root, 700, 550));
    stage.setTitle("PharmaBot Customer Kiosk");
    stage.show();
  }

  public static void main(String[] args) {
    launch();
  }
}
