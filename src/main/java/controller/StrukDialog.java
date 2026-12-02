package main.java.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.text.Font;
import main.java.model.Order;

/** Menampilkan struk/invoice dalam popup. */
public class StrukDialog {

    public static void tampil(Order order) {
        TextArea area = new TextArea(order.buatStruk());
        area.setFont(Font.font("Monospaced", 13));
        area.setEditable(false);
        area.setPrefSize(520, 560);

        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("U-RIDE - Invoice Pesanan");
        dialog.setHeaderText(null);
        dialog.getDialogPane().setContent(area);
        dialog.showAndWait();
    }
}
