package main.java.controller;

import java.sql.SQLException;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import main.java.database.PenggunaDAO;
import main.java.model.Admin;
import main.java.model.Pengguna;

/// Manage Admin
public class AdminController implements Refreshable {

    @FXML private TextField namaField;
    @FXML private TextField telpField;
    @FXML private ComboBox<String> jabatanBox;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TableView<Admin> adminTable;
    @FXML private TableColumn<Admin, String> colId;
    @FXML private TableColumn<Admin, String> colNama;
    @FXML private TableColumn<Admin, String> colTelp;
    @FXML private TableColumn<Admin, String> colJabatan;
    @FXML private TableColumn<Admin, String> colUser;
    @FXML private Label lblStatus;

    private final PenggunaDAO dao = new PenggunaDAO();
    private final ObservableList<Admin> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        jabatanBox.getItems().setAll(Admin.DAFTAR_JABATAN);
        jabatanBox.setValue(Admin.DAFTAR_JABATAN[0]);

        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNama()));
        colTelp.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelp()));
        colJabatan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJabatan()));
        colUser.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getUsername() == null ? "(belum ada)" : c.getValue().getUsername()));
        adminTable.setItems(data);

        adminTable.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            if (baru != null) {
                namaField.setText(baru.getNama());
                telpField.setText(baru.getTelp());
                jabatanBox.setValue(baru.getJabatan());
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
            data.setAll(dao.getAllAdmin());
            lblStatus.setText("Total admin: " + data.size());
        } catch (SQLException e) {
            e.printStackTrace();
            lblStatus.setText("Koneksi database GAGAL! " + e.getMessage());
        }
    }

    // Membuat object Admin dari isi form; null kalau tidak valid
    private Admin bacaForm() {
        Admin a = new Admin(namaField.getText().trim(), telpField.getText().trim(),
                jabatanBox.getValue());
        if (!a.validate()) {
            Notif.alert(Alert.AlertType.WARNING, "Data tidak valid",
                    "Nama wajib diisi, jabatan harus dipilih, dan nomor telepon harus diawali 08 (10-13 digit).");
            return null;
        }
        if (!Pengguna.usernameValid(usernameField.getText().trim())) {
            Notif.alert(Alert.AlertType.WARNING, "Username tidak valid", Pengguna.ATURAN_USERNAME);
            return null;
        }
        a.setUsername(usernameField.getText().trim());
        return a;
    }

    private boolean telpKembar(String telp, int excludeId) throws SQLException {
        return !telp.equals("-") && dao.telpTerpakai(telp, "Admin", excludeId);
    }

    // ================= CREATE =================
    @FXML
    private void handleSubmit() {
        Admin baru = bacaForm();
        if (baru == null) return;

        String password = passwordField.getText();
        if (!Pengguna.passwordValid(password)) {
            Notif.alert(Alert.AlertType.WARNING, "Password tidak valid", Pengguna.ATURAN_PASSWORD);
            return;
        }
        try {
            if (telpKembar(baru.getTelp(), 0)) {
                Notif.alert(Alert.AlertType.WARNING, "Nomor telepon sudah terdaftar",
                        "Sudah ada admin dengan nomor telepon tersebut.");
                return;
            }
            if (dao.usernameTerpakai(baru.getUsername(), 0)) {
                Notif.alert(Alert.AlertType.WARNING, "Username sudah dipakai", "Pilih username lain.");
                return;
            }
            baru.setPassword(password);       // di-hash BCrypt di dalam DAO
            dao.insertAdmin(baru);
            data.add(baru);
            lblStatus.setText("Admin " + baru.getNama() + " (" + baru.getJabatan() + ") ditambahkan.");
            handleClear();
        } catch (SQLException e) {
            e.printStackTrace();
            Notif.alert(Alert.AlertType.ERROR, "Gagal menyimpan", e.getMessage());
        }
    }

    // ================= UPDATE =================
    @FXML
    private void handleUpdate() {
        Admin terpilih = adminTable.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            Notif.alert(Alert.AlertType.INFORMATION, "Belum memilih", "Pilih satu admin di tabel dulu.");
            return;
        }
        Admin baru = bacaForm();
        if (baru == null) return;

        String password = passwordField.getText();
        boolean gantiPassword = !password.isEmpty();
        if (gantiPassword && !Pengguna.passwordValid(password)) {
            Notif.alert(Alert.AlertType.WARNING, "Password tidak valid", Pengguna.ATURAN_PASSWORD);
            return;
        }
        if (!gantiPassword && terpilih.getPassword() == null) {
            Notif.alert(Alert.AlertType.WARNING, "Password kosong",
                    "Admin ini belum punya password. Isi password barunya.");
            return;
        }
        try {
            if (terpilih.isOwner() && !baru.isOwner() && dao.hitungOwner() <= 1) {
                Notif.alert(Alert.AlertType.WARNING, "Tidak bisa diubah",
                        "Minimal harus ada satu admin berjabatan Owner.");
                return;
            }
            if (telpKembar(baru.getTelp(), terpilih.getId())) {
                Notif.alert(Alert.AlertType.WARNING, "Nomor telepon sudah terdaftar",
                        "Nomor itu dipakai admin lain.");
                return;
            }
            if (dao.usernameTerpakai(baru.getUsername(), terpilih.getId())) {
                Notif.alert(Alert.AlertType.WARNING, "Username sudah dipakai", "Pilih username lain.");
                return;
            }
            terpilih.setNama(baru.getNama());
            terpilih.setTelp(baru.getTelp());
            terpilih.setJabatan(baru.getJabatan());
            terpilih.setUsername(baru.getUsername());
            if (gantiPassword) {
                terpilih.setPassword(password);   // di-hash BCrypt di dalam DAO
            }
            dao.updateAdmin(terpilih, gantiPassword);

            Pengguna sesi = Session.getPengguna();
            if (sesi != null && sesi.getId() == terpilih.getId()) {
                lblStatus.setText("Akun Anda diperbarui. Login ulang agar perubahan jabatan berlaku.");
            } else {
                lblStatus.setText("Admin " + terpilih.getNama() + " diperbarui.");
            }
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
        Admin terpilih = adminTable.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            Notif.alert(Alert.AlertType.INFORMATION, "Belum memilih", "Pilih satu admin di tabel dulu.");
            return;
        }
        Pengguna sesi = Session.getPengguna();
        if (sesi != null && sesi.getId() == terpilih.getId()) {
            Notif.alert(Alert.AlertType.WARNING, "Tidak bisa dihapus",
                    "Akun yang sedang dipakai login tidak bisa dihapus.");
            return;
        }
        try {
            if (terpilih.isOwner() && dao.hitungOwner() <= 1) {
                Notif.alert(Alert.AlertType.WARNING, "Tidak bisa dihapus",
                        "Minimal harus ada satu admin berjabatan Owner.");
                return;
            }
            if (!Notif.konfirmasi("Hapus admin " + terpilih.getNama() + "?")) {
                return;
            }
            if (dao.deletePengguna(terpilih.getId())) {
                data.remove(terpilih);
                lblStatus.setText("Admin dihapus.");
                handleClear();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Notif.alert(Alert.AlertType.ERROR, "Gagal menghapus", e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        namaField.clear();
        telpField.clear();
        jabatanBox.setValue(Admin.DAFTAR_JABATAN[0]);
        usernameField.clear();
        passwordField.clear();
        adminTable.getSelectionModel().clearSelection();
    }
}