package main.java.controller;

import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Stage;
import main.java.database.PenggunaDAO;
import main.java.model.Customer;
import main.java.model.Driver;
import main.java.model.Admin;

// Account Login
public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML private ToggleGroup roleGroup;
    @FXML private RadioButton radioPelanggan;
    @FXML private RadioButton radioDriver;
    @FXML private RadioButton radioAdmin;

    private final PenggunaDAO dao = new PenggunaDAO();

    @FXML
    public void initialize() {
        usernameField.setOnAction(e -> passwordField.requestFocus());
        passwordField.setOnAction(e -> handleLogin());
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        errorLabel.setText("");

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Username dan password wajib diisi.");
            return;
        }

        try {
            if (radioAdmin.isSelected()) {
                Admin a = dao.loginAdmin(username, password);
                if (a == null) {
                    gagal("Admin");
                    return;
                }
                Session.login(Session.Role.ADMIN, a);
            } else if (radioDriver.isSelected()) {
                Driver d = dao.loginDriver(username, password);
                if (d == null) {
                    gagal("Driver");
                    return;
                }
                Session.login(Session.Role.DRIVER, d);
            } else {
                Customer c = dao.loginCustomer(username, password);
                if (c == null) {
                    gagal("Pelanggan");
                    return;
                }
                Session.login(Session.Role.PELANGGAN, c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            errorLabel.setText("Gagal membaca database: " + e.getMessage());
            return;
        }

        Nav.tampilMain((Stage) usernameField.getScene().getWindow());
    }

    @FXML
    private void handleDaftar() {
        Nav.tampilRegister((Stage) usernameField.getScene().getWindow());
    }

    private void gagal(String peran) {
        errorLabel.setText("Username atau password salah untuk akun " + peran + ".");
        passwordField.clear();
    }
}