package main.java.controller;

import java.util.Locale;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class Notif {

    private static final Locale ID = Locale.forLanguageTag("id-ID");

    public static void alert(Alert.AlertType tipe, String judul, String isi) {
        Alert a = new Alert(tipe, isi);
        a.setTitle(judul);
        a.setHeaderText(null);
        a.showAndWait();
    }

    public static boolean konfirmasi(String isi) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, isi, ButtonType.YES, ButtonType.NO);
        a.setHeaderText(null);
        a.showAndWait();
        return a.getResult() == ButtonType.YES;
    }

    public static String rp(float angka) {
        return String.format(ID, "Rp%,.0f", angka);
    }
}
