package main.java.controller;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class Nav {

    public static void tampilLogin(Stage stage) {
        tampil(stage, "/main/resources/login.fxml", "U-RIDE - Account Login", 480, 560);
    }

    public static void tampilRegister(Stage stage) {
        tampil(stage, "/main/resources/Register_form.fxml", "U-RIDE - Daftar Akun", 480, 680);
    }

    public static void tampilMain(Stage stage) {
        tampil(stage, "/main/resources/main_window.fxml", "U-RIDE - Untar Ride", 1250, 780);
    }

    private static void tampil(Stage stage, String fxml, String judul, double lebar, double tinggi) {
        try {
            Parent root = FXMLLoader.load(Nav.class.getResource(fxml));
            stage.setScene(new Scene(root, lebar, tinggi));
            stage.setTitle(judul);
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
            Notif.alert(Alert.AlertType.ERROR, "Gagal membuka halaman", e.getMessage());
        }
    }
}