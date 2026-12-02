package main.java.view;

import javafx.application.Application;
import javafx.stage.Stage;
import main.java.controller.Nav;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Aplikasi dimulai dari halaman login
        Nav.tampilLogin(primaryStage);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
