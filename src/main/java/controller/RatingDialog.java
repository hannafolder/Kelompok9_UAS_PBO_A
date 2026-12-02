package main.java.controller;

import java.util.Optional;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import main.java.model.Order;

// Dialog rating & tip. Muncul setelah pesanan selesai (bukan saat memesan)
// Mengembalikan true kalau user menekan "Kirim" (rating & tip sudah diisi ke object Order)

public class RatingDialog {

    public static boolean tampil(Order order) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Perjalanan selesai");
        dialog.setHeaderText("Bagaimana perjalananmu bersama " + order.getDriver().getNama() + "?");

        ButtonType kirim = new ButtonType("Kirim", ButtonBar.ButtonData.OK_DONE);
        ButtonType lewati = new ButtonType("Lewati", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(kirim, lewati);

        ComboBox<Integer> ratingCombo = new ComboBox<>(FXCollections.observableArrayList(1, 2, 3, 4, 5));
        ratingCombo.setValue(order.getRating() > 0 ? order.getRating() : 5);

        TextField tipField = new TextField();
        tipField.setPromptText("0");
        if (order.getTip() > 0) {
            tipField.setText(String.valueOf((long) order.getTip()));
        }

        Label error = new Label();
        error.setStyle("-fx-text-fill: #e53935;");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(10, 10, 0, 10));
        grid.add(new Label("Rating (1-5)"), 0, 0);
        grid.add(ratingCombo, 1, 0);
        grid.add(new Label("Tip (Rp)"), 0, 1);
        grid.add(tipField, 1, 1);
        grid.add(error, 0, 2, 2, 1);
        dialog.getDialogPane().setContent(grid);

        // Tip yang tidak valid menahan dialog supaya tidak tertutup
        Button tombolKirim = (Button) dialog.getDialogPane().lookupButton(kirim);
        tombolKirim.addEventFilter(ActionEvent.ACTION, ev -> {
            if (bacaTip(tipField.getText()) == null) {
                error.setText("Tip harus berupa bilangan bulat (tanpa desimal) dan tidak negatif.");
                ev.consume();
            }
        });

        Optional<ButtonType> hasil = dialog.showAndWait();
        if (hasil.isPresent() && hasil.get() == kirim) {
            order.setRating(ratingCombo.getValue());
            order.setTip(bacaTip(tipField.getText()));
            return true;
        }
        return false;
    }

    // null = tidak valid; kosong dianggap 0
    private static Float bacaTip(String teks) {
        String t = teks.trim();
        if (t.isEmpty()) {
            return 0f;
        }
        try {
            long v = Long.parseLong(t);      // hanya bilangan bulat
            return v < 0 ? null : (float) v;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
