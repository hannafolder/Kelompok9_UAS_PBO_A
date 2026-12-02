package main.java.controller;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import main.java.database.PenjualanDAO;
import main.java.model.Order;
import main.java.model.Penjualan;

// Controller untuk menampilkan data Penjualan beserta informasi Order

public class PenjualanTableController {

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("dd/MM/yy HH:mm");

    @FXML private TableView<Penjualan> penjualanTable;

    @FXML private TableColumn<Penjualan, String> colId;
    @FXML private TableColumn<Penjualan, String> colOrderId;
    @FXML private TableColumn<Penjualan, String> colWaktu;
    @FXML private TableColumn<Penjualan, String> colCustomer;
    @FXML private TableColumn<Penjualan, String> colDriver;
    @FXML private TableColumn<Penjualan, String> colRute;
    @FXML private TableColumn<Penjualan, String> colMetode;

    @FXML private Label lblStatus;

    private final PenjualanDAO penjualanDAO = new PenjualanDAO();

    private final ObservableList<Penjualan> data =
        FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        colId.setCellValueFactory(c ->
            new SimpleStringProperty(String.valueOf(c.getValue().getId())));

        colOrderId.setCellValueFactory(c ->
            new SimpleStringProperty(
                c.getValue().getKodePenjualan()
            )
        );

        colWaktu.setCellValueFactory(c -> {
            if (c.getValue().getTanggalWaktu() == null) {
                return new SimpleStringProperty("-");
            }

            return new SimpleStringProperty(
                c.getValue().getTanggalWaktu().format(FMT)
            );
        });

        colCustomer.setCellValueFactory(c -> {
            Order order = c.getValue().getOrder();

            return new SimpleStringProperty(
                order == null ? "-" : order.getCustomer().getNama()
            );
        });

        colDriver.setCellValueFactory(c -> {
            Order order = c.getValue().getOrder();

            return new SimpleStringProperty(
                order == null ? "-" : order.getDriver().getNama()
            );
        });

        colRute.setCellValueFactory(c -> {
            Order order = c.getValue().getOrder();

            return new SimpleStringProperty(
                order == null
                    ? "Informasi Order tidak tersedia"
                    : order.getLokasiPickup() + " -> "
                      + order.getLokasiDropoff()
            );
        });

        colMetode.setCellValueFactory(c -> {
            Order order = c.getValue().getOrder();

            return new SimpleStringProperty(
                order == null
                    ? "-"
                    : order.getPembayaran().getJenis()
            );
        });

        penjualanTable.setItems(data);

        loadData();
    }

    // Mengambil data dari PenjualanDAO
    private void loadData() {

        try {
            List<Penjualan> hasil =
                penjualanDAO.getAllPenjualan();

            data.setAll(hasil);

            lblStatus.setText(
                "Berhasil memuat " + data.size()
                + " data penjualan."
            );

        } catch (SQLException e) {
            e.printStackTrace();

            lblStatus.setText(
                "Gagal mengambil data: " + e.getMessage()
            );
        }
    }

    // Memuat ulang data
    @FXML
    private void handleRefresh() {
        loadData();
    }
}