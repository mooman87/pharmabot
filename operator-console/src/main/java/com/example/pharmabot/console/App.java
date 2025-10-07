package com.example.pharmabot.console;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
  @Override public void start(Stage stage) {
    var root = new MainView().getRoot();
    stage.setScene(new Scene(root, 1100, 700));
    stage.setTitle("PharmaBot Console");
    stage.show();
  }
  public static void main(String[] args) { launch(); }
}