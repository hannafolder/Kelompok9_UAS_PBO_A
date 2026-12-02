package main.java.controller;

import java.sql.SQLException;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import main.java.database.PenggunaDAO;
import main.java.model.Driver;
import main.java.model.Pengguna;

// Manage Driver
public class DriverController implements Refreshable {

    @FXML private TextField namaField;
    @FXML private TextField telpField;
    @FXML private TextField jenisField;
    @FXML private TextField platField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TableView<Driver> driverTable;
    @FXML private TableColumn<Driver, String> colId;
    @FXML private TableColumn<Driver, String> colNama;
    @FXML private TableColumn<Driver, String> colTelp;
    @FXML private TableColumn<Driver, String> colJenis;
    @FXML private TableColumn<Driver, String> colPlat;
    @FXML private TableColumn<Driver, String> colUser;
    @FXML private Label lblStatus;

    private final PenggunaDAO dao = new PenggunaDAO();
    private final ObservableList<Driver> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNama()));
        colTelp.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelp()));
        colJenis.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJenisKendaraan()));
        colPlat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPlatNomor()));
        colUser.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getUsername() == null ? "(belum ada)" : c.getValue().getUsername()));
        driverTable.setItems(data);

        driverTable.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            if (baru != null) {
                namaField.setText(baru.getNama());
                telpField.setText(baru.getTelp());
                jenisField.setText(baru.getJenisKendaraan());
                platField.setText(baru.getPlatNomor());
                usernameField.setText(baru.getUsername() == null ? "" : baru.getUsername());
                passwordField.clear();
            }
        });
        loadData();
    }

    @Override
    public void refresh() {
        loadData();
    }

    private void loadData() {
        try {
            data.setAll(dao.getAllDriver());
            lblStatus.setText("Total driver: " + data.size());
        } catch (SQLException e) {
            e.printStackTrace();
            lblStatus.setText("Koneksi database GAGAL! " + e.getMessage());
        }
    }

    // Membuat object Driver dari isi form; null kalau tidak valid
    private Driver bacaForm() {
        Driver d = new Driver(namaField.getText().trim(), telpField.getText().trim(),
                jenisField.getText().trim(), platField.getText().trim());
        if (!d.validate() || !d.getTelp().matches("08\\d{8,11}")) {
            Notif.alert(Alert.AlertType.WARNING, "Data tidak valid",
                    "Semua kolom wajib diisi dan nomor telepon harus diawali 08 (10-13 digit).");
            return null;
        }
        if (!Pengguna.usernameValid(usernameField.getText().trim())) {
            Notif.alert(Alert.AlertType.WARNING, "Username tidak valid", Pengguna.ATURAN_USERNAME);
            return null;
        }
        d.setUsername(usernameField.getText().trim());
        return d;
    }

    // ================= CREATE =================
    @FXML
    private void handleSubmit() {
        Driver baru = bacaForm();
        if (baru == null) return;

        String password = passwordField.getText();
        if (!Pengguna.passwordValid(password)) {
            Notif.alert(Alert.AlertType.WARNING, "Password tidak valid", Pengguna.ATURAN_PASSWORD);
            return;
        }
        try {
            if (dao.telpTerpakai(baru.getTelp(), "Driver", 0)) {
                Notif.alert(Alert.AlertType.WARNING, "Nomor telepon sudah terdaftar",
                        "Sudah ada driver dengan nomor telepon tersebut.");
                return;
            }
            if (dao.usernameTerpakai(baru.getUsername(), 0)) {
                Notif.alert(Alert.AlertType.WARNING, "Username sudah dipakai", "Pilih username lain.");
                return;
            }
            baru.setPassword(password);       // di-hash BCrypt di dalam DAO
            dao.insertDriver(baru);
            data.add(baru);
            lblStatus.setText("Driver " + baru.getNama() + " ditambahkan.");
            handleClear();
        } catch (SQLException e) {
            e.printStackTrace();
            Notif.alert(Alert.AlertType.ERROR, "Gagal menyimpan", e.getMessage());
        }
    }

    // ================= UPDATE =================
    @FXML
    private void handleUpdate() {
        Driver terpilih = driverTable.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            Notif.alert(Alert.AlertType.INFORMATION, "Belum memilih", "Pilih satu driver di tabel dulu.");
            return;
        }
        Driver baru = bacaForm();
        if (baru == null) return;

        String password = passwordField.getText();
        boolean gantiPassword = !password.isEmpty();
        if (gantiPassword && !Pengguna.passwordValid(password)) {
            Notif.alert(Alert.AlertType.WARNING, "Password tidak valid", Pengguna.ATURAN_PASSWORD);
            return;
        }
        if (!gantiPassword && terpilih.getPassword() == null) {
            Notif.alert(Alert.AlertType.WARNING, "Password kosong",
                    "Driver ini belum punya password. Isi password barunya.");
            return;
        }
        try {
            if (dao.telpTerpakai(baru.getTelp(), "Driver", terpilih.getId())) {
                Notif.alert(Alert.AlertType.WARNING, "Nomor telepon sudah terdaftar",
                        "Nomor itu dipakai driver lain.");
                return;
            }
            if (dao.usernameTerpakai(baru.getUsername(), terpilih.getId())) {
                Notif.alert(Alert.AlertType.WARNING, "Username sudah dipakai", "Pilih username lain.");
                return;
            }
            terpilih.setNama(baru.getNama());
            terpilih.setTelp(baru.getTelp());
            terpilih.setJenisKendaraan(baru.getJenisKendaraan());
            terpilih.setPlatNomor(baru.getPlatNomor());
            terpilih.setUsername(baru.getUsername());
            if (gantiPassword) {
                terpilih.setPassword(password);   // di-hash BCrypt di dalam DAO
            }
            dao.updateDriver(terpilih, gantiPassword);
            lblStatus.setText("Driver " + terpilih.getNama() + " diperbarui.");
            loadData();
            handleClear();
        } catch (SQLException e) {
            e.printStackTrace();
            Notif.alert(Alert.AlertType.ERROR, "Gagal memperbarui", e.getMessage());
            loadData();
        }
    }

    // ================= DELETE =================
    @FXML
    private void handleDelete() {
        Driver terpilih = driverTable.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            Notif.alert(Alert.AlertType.INFORMATION, "Belum memilih", "Pilih satu driver di tabel dulu.");
            return;
        }
        if (!Notif.konfirmasi("Hapus driver " + terpilih.getNama() + "?")) {
            return;
        }
        try {
            if (dao.deletePengguna(terpilih.getId())) {
                data.remove(terpilih);
                lblStatus.setText("Driver dihapus.");
                handleClear();
            }
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                Notif.alert(Alert.AlertType.WARNING, "Tidak bisa dihapus",
                        "Driver ini masih punya riwayat pesanan.\nHapus pesanannya dulu di Manage Penjualan.");
            } else {
                e.printStackTrace();
                Notif.alert(Alert.AlertType.ERROR, "Gagal menghapus", e.getMessage());
            }
        }
    }

    @FXML
    private void handleClear() {
        namaField.clear();
        telpField.clear();
        jenisField.clear();
        platField.clear();
        usernameField.clear();
        passwordField.clear();
        driverTable.getSelectionModel().clearSelection();
    }
}