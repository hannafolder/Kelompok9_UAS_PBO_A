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
import main.java.model.Customer;
import main.java.model.Pengguna;

// Manage Customer
public class CustomerController implements Refreshable {

    @FXML private TextField namaField;
    @FXML private TextField telpField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TableView<Customer> customerTable;
    @FXML private TableColumn<Customer, String> colId;
    @FXML private TableColumn<Customer, String> colNama;
    @FXML private TableColumn<Customer, String> colTelp;
    @FXML private TableColumn<Customer, String> colUser;
    @FXML private Label lblStatus;

    private final PenggunaDAO dao = new PenggunaDAO();
    private final ObservableList<Customer> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNama()));
        colTelp.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelp()));
        colUser.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getUsername() == null ? "(belum ada)" : c.getValue().getUsername()));
        customerTable.setItems(data);

        customerTable.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            if (baru != null) {
                namaField.setText(baru.getNama());
                telpField.setText(baru.getTelp());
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

    // ================= RETRIEVE =================
    private void loadData() {
        try {
            data.setAll(dao.getAllCustomer());
            lblStatus.setText("Total customer: " + data.size());
        } catch (SQLException e) {
            e.printStackTrace();
            lblStatus.setText("Koneksi database GAGAL! " + e.getMessage());
        }
    }

    // ================= CREATE =================
    @FXML
    private void handleSubmit() {
        Customer baru = new Customer(namaField.getText().trim(), telpField.getText().trim());
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (!baru.validate()) {
            Notif.alert(Alert.AlertType.WARNING, "Data tidak valid",
                    "Nama wajib diisi dan nomor telepon harus diawali 08 (10-13 digit).");
            return;
        }
        if (!Pengguna.usernameValid(username)) {
            Notif.alert(Alert.AlertType.WARNING, "Username tidak valid", Pengguna.ATURAN_USERNAME);
            return;
        }
        if (!Pengguna.passwordValid(password)) {
            Notif.alert(Alert.AlertType.WARNING, "Password tidak valid", Pengguna.ATURAN_PASSWORD);
            return;
        }
        try {
            if (dao.telpTerpakai(baru.getTelp(), "Customer", 0)) {
                Notif.alert(Alert.AlertType.WARNING, "Nomor telepon sudah terdaftar",
                        "Sudah ada customer dengan nomor telepon tersebut.");
                return;
            }
            if (dao.usernameTerpakai(username, 0)) {
                Notif.alert(Alert.AlertType.WARNING, "Username sudah dipakai", "Pilih username lain.");
                return;
            }
            baru.setUsername(username);
            baru.setPassword(password);       // di-hash BCrypt di dalam DAO
            dao.insertCustomer(baru);
            data.add(baru);
            lblStatus.setText("Customer " + baru.getNama() + " ditambahkan.");
            handleClear();
        } catch (SQLException e) {
            e.printStackTrace();
            Notif.alert(Alert.AlertType.ERROR, "Gagal menyimpan", e.getMessage());
        }
    }

    // ================= UPDATE =================
    @FXML
    private void handleUpdate() {
        Customer terpilih = customerTable.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            Notif.alert(Alert.AlertType.INFORMATION, "Belum memilih", "Pilih satu customer di tabel dulu.");
            return;
        }
        Customer baru = new Customer(namaField.getText().trim(), telpField.getText().trim());
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        boolean gantiPassword = !password.isEmpty();

        if (!baru.validate()) {
            Notif.alert(Alert.AlertType.WARNING, "Data tidak valid",
                    "Nama wajib diisi dan nomor telepon harus diawali 08 (10-13 digit).");
            return;
        }
        if (!Pengguna.usernameValid(username)) {
            Notif.alert(Alert.AlertType.WARNING, "Username tidak valid", Pengguna.ATURAN_USERNAME);
            return;
        }
        if (gantiPassword && !Pengguna.passwordValid(password)) {
            Notif.alert(Alert.AlertType.WARNING, "Password tidak valid", Pengguna.ATURAN_PASSWORD);
            return;
        }
        if (!gantiPassword && terpilih.getPassword() == null) {
            Notif.alert(Alert.AlertType.WARNING, "Password kosong",
                    "Customer ini belum punya password. Isi password barunya.");
            return;
        }
        try {
            if (dao.telpTerpakai(baru.getTelp(), "Customer", terpilih.getId())) {
                Notif.alert(Alert.AlertType.WARNING, "Nomor telepon sudah terdaftar",
                        "Nomor itu dipakai customer lain.");
                return;
            }
            if (dao.usernameTerpakai(username, terpilih.getId())) {
                Notif.alert(Alert.AlertType.WARNING, "Username sudah dipakai", "Pilih username lain.");
                return;
            }
            terpilih.setNama(baru.getNama());
            terpilih.setTelp(baru.getTelp());
            terpilih.setUsername(username);
            if (gantiPassword) {
                terpilih.setPassword(password);   // di-hash BCrypt di dalam DAO
            }
            dao.updatePengguna(terpilih, gantiPassword);
            lblStatus.setText("Customer " + terpilih.getNama() + " diperbarui.");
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
        Customer terpilih = customerTable.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            Notif.alert(Alert.AlertType.INFORMATION, "Belum memilih", "Pilih satu customer di tabel dulu.");
            return;
        }
        if (!Notif.konfirmasi("Hapus customer " + terpilih.getNama() + "?")) {
            return;
        }
        try {
            if (dao.deletePengguna(terpilih.getId())) {
                data.remove(terpilih);
                lblStatus.setText("Customer dihapus.");
                handleClear();
            }
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                Notif.alert(Alert.AlertType.WARNING, "Tidak bisa dihapus",
                        "Customer ini masih punya riwayat pesanan.\nHapus pesanannya dulu di Manage Penjualan.");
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
        usernameField.clear();
        passwordField.clear();
        customerTable.getSelectionModel().clearSelection();
    }
}