package main.java.controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.Node;
import javafx.stage.Stage;

// Halaman utama
public class MainWindowController {

    @FXML private TabPane tabPane;
    @FXML private Label lblUser;
    @FXML private Label lblRole;

    @FXML private Button btnPesan;
    @FXML private Button btnRiwayat;
    @FXML private Button btnCustomer;
    @FXML private Button btnDriver;
    @FXML private Button btnPenjualan;
    @FXML private Button btnPenjualanBaru;
    @FXML private Button btnAdmin;

    private final Map<String, Tab> tabs = new HashMap<>();

    @FXML
    public void initialize() {

        Session.Role role = Session.getRole();

        if (role == null) {
            return;
        }

        lblUser.setText("Halo, " + Session.getNama());

        tampil(btnPesan, role == Session.Role.PELANGGAN);
        tampil(btnRiwayat, role != Session.Role.ADMIN);
        tampil(btnCustomer, role == Session.Role.ADMIN);
        tampil(btnDriver, role == Session.Role.ADMIN);
        tampil(btnAdmin, Session.isOwner());
        tampil(btnPenjualan, role == Session.Role.ADMIN);
        tampil(btnPenjualanBaru, role == Session.Role.ADMIN);

        switch (role) {

            case PELANGGAN:
                lblRole.setText("Pelanggan");
                btnRiwayat.setText("Riwayat Saya");
                handlePesan();
                break;

            case DRIVER:
                lblRole.setText("Driver");
                btnRiwayat.setText("Pesanan Saya");
                handleRiwayat();
                break;

            default:
                lblRole.setText("Admin (" + Session.getJabatan() + ")");
                handlePenjualan();
                break;
        }
    }

    private void tampil(Node node, boolean tampilkan) {
        node.setVisible(tampilkan);
        node.setManaged(tampilkan);
    }

    // ================= NAVIGASI HALAMAN =================

    @FXML
    private void handlePesan() {
        bukaTab("Pesan Ride", "/main/resources/order_form.fxml");
    }

    @FXML
    private void handleRiwayat() {

        String judul = Session.getRole() == Session.Role.DRIVER
                ? "Pesanan Saya"
                : "Riwayat Saya";

        bukaTab(judul, "/main/resources/manage_penjualan.fxml");
    }

    @FXML
    private void handleCustomer() {
        bukaTab("Manage Customer",
                "/main/resources/customer_table.fxml");
    }

    @FXML
    private void handleDriver() {
        bukaTab("Manage Driver",
                "/main/resources/driver_table.fxml");
    }

    @FXML
    private void handleAdmin() {
        bukaTab("Manage Admin",
                "/main/resources/admin_table.fxml");
    }

    @FXML
    private void handlePenjualan() {
        bukaTab("Manage Penjualan",
                "/main/resources/manage_penjualan.fxml");
    }

    @FXML
    private void handlePenjualanBaru() {
        bukaTab("Data Penjualan",
                "/main/resources/penjualan_table.fxml");
    }

    // ================= LOGOUT =================

    @FXML
    private void handleLogout() {

        if (!Notif.konfirmasi(
                "Keluar dari akun " + Session.getPengguna() + "?")) {
            return;
        }

        Session.logout();

        Nav.tampilLogin(
            (Stage) tabPane.getScene().getWindow()
        );
    }

    // ================= MEMBUKA TAB =================

    private void bukaTab(String judul, String fxmlFile) {

        Tab ada = tabs.get(judul);

        if (ada != null) {
            tabPane.getSelectionModel().select(ada);
            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader(
                getClass().getResource(fxmlFile)
            );

            Parent konten = loader.load();

            Tab tab = new Tab(judul, konten);

            Object controller = loader.getController();

            if (controller instanceof Refreshable) {

                Refreshable r = (Refreshable) controller;

                tab.setOnSelectionChanged(e -> {
                    if (tab.isSelected()) {
                        r.refresh();
                    }
                });
            }

            tab.setOnClosed(e -> tabs.remove(judul));

            tabs.put(judul, tab);

            tabPane.getTabs().add(tab);
            tabPane.getSelectionModel().select(tab);

        } catch (IOException e) {

            e.printStackTrace();

            Notif.alert(
                Alert.AlertType.ERROR,
                "Gagal membuka halaman",
                e.getMessage()
            );
        }
    }
}