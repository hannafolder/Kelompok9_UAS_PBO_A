package main.java.controller;

import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import main.java.database.PenggunaDAO;
import main.java.model.Customer;
import main.java.model.Pengguna;

// Daftar akun pelanggan baru
public class RegisterController {

    @FXML private TextField namaField;
    @FXML private TextField telpField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField konfirmasiField;
    @FXML private Label errorLabel;

    private final PenggunaDAO dao = new PenggunaDAO();

    @FXML
    private void handleDaftar() {
        String nama = namaField.getText().trim();
        String telp = telpField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        errorLabel.setText("");

        Customer baru = new Customer(nama, telp);
        if (!baru.validate()) {
            errorLabel.setText("Nama wajib diisi dan nomor telepon harus diawali 08 (10-13 digit).");
            return;
        }
        if (!Pengguna.usernameValid(username)) {
            errorLabel.setText(Pengguna.ATURAN_USERNAME);
            return;
        }
        if (!Pengguna.passwordValid(password)) {
            errorLabel.setText(Pengguna.ATURAN_PASSWORD);
            return;
        }
        if (!password.equals(konfirmasiField.getText())) {
            errorLabel.setText("Konfirmasi password tidak sama.");
            return;
        }

        try {
            // Nomor yang sama bisa dipakai lagi hanya kalau akun lama belum punya password
            Customer lama = dao.findCustomerByTelp(telp);
            if (lama != null && lama.getPassword() != null) {
                errorLabel.setText("Nomor telepon sudah terdaftar. Silakan Sign In.");
                return;
            }
            if (dao.usernameTerpakai(username, lama != null ? lama.getId() : 0)) {
                errorLabel.setText("Username sudah dipakai, pilih yang lain.");
                return;
            }

            Customer akun;
            if (lama != null) {
                // akun dari versi sebelum ada password: lengkapi username & password-nya
                lama.setNama(nama);
                lama.setUsername(username);
                lama.setPassword(password);
                dao.updatePengguna(lama, true);
                akun = lama;
            } else {
                baru.setUsername(username);
                baru.setPassword(password);
                dao.insertCustomer(baru);
                akun = baru;
            }

            Session.login(Session.Role.PELANGGAN, akun);
            Nav.tampilMain((Stage) namaField.getScene().getWindow());
        } catch (SQLException e) {
            e.printStackTrace();
            errorLabel.setText("Gagal menyimpan: " + e.getMessage());
        }
    }

    @FXML
    private void handleKembali() {
        Nav.tampilLogin((Stage) namaField.getScene().getWindow());
    }
}