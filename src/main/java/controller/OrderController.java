package main.java.controller;

import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import main.java.database.OrderDAO;
import main.java.database.PenggunaDAO;
import main.java.model.Customer;
import main.java.model.Driver;
import main.java.model.JenisPembayaran;
import main.java.model.Order;

public class OrderController {

    private static final float HARGA_TETAP = 50000f;

    // ---- form data customer & pesanan ----
    @FXML private TextField namaField;
    @FXML private TextField telpField;
    @FXML private TextField pickupField;
    @FXML private TextField tujuanField;

    // ---- pembayaran ----
    @FXML private ToggleGroup payGroup;
    @FXML private RadioButton gopayRadio;

    // ---- tombol ----
    @FXML private Button btnPesan;

    // ---- kartu driver ----
    @FXML private Label lblDriverNama;
    @FXML private Label lblDriverKendaraan;
    @FXML private Label lblDriverPlat;
    @FXML private Label lblDriverTelp;

    // ---- ringkasan biaya ----
    @FXML private Label lblHarga;
    @FXML private Label lblDiskon;
    @FXML private Label lblTotal;

    @FXML private Label lblStatus;

    private final PenggunaDAO penggunaDAO = new PenggunaDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    // Driver hasil pencarian random (data driver dari tabel driver di PostgreSQL)
    private Driver driverTerpilih;

    @FXML
    public void initialize() {
        resetForm();
        lblStatus.setText("Isi data pesanan, lalu klik \"Cari Driver\".");
    }

    // ================= CARI DRIVER (random) =================
    @FXML
    private void handleCariDriver() {
        String pesan = validasiForm();
        if (pesan != null) {
            Notif.alert(Alert.AlertType.WARNING, "Data belum lengkap", pesan);
            return;
        }

        try {
            Driver d = penggunaDAO.getRandomDriver();
            if (d == null) {
                Notif.alert(Alert.AlertType.WARNING, "Driver kosong",
                        "Belum ada data driver di database.\nTambahkan di Manage Driver atau jalankan database.sql.");
                return;
            }
            driverTerpilih = d;
            lblDriverNama.setText(d.getNama());
            lblDriverKendaraan.setText(d.getJenisKendaraan());
            lblDriverPlat.setText(d.getPlatNomor());
            lblDriverTelp.setText(d.getTelp());
            btnPesan.setDisable(false);

            // harga baru muncul setelah driver ditemukan
            tampilkanRincian((Customer) Session.getPengguna(), HARGA_TETAP);
            lblStatus.setText("Driver ditemukan: " + d.getNama() + ". Pilih pembayaran lalu klik Pesan.");
        } catch (SQLException e) {
            e.printStackTrace();
            lblStatus.setText("Status: koneksi database GAGAL! " + e.getMessage());
        }
    }

    // ================= PESAN -> RATING & TIP -> STRUK =================
    @FXML
    private void handlePesan() {
        String pesan = validasiForm();
        if (pesan != null) {
            Notif.alert(Alert.AlertType.WARNING, "Data belum lengkap", pesan);
            return;
        }
        if (driverTerpilih == null) {
            Notif.alert(Alert.AlertType.WARNING, "Belum ada driver", "Klik \"Cari Driver\" dulu.");
            return;
        }

        Customer customer = (Customer) Session.getPengguna();

        try {
            // 1. simpan pesanan dulu, rating & tip masih kosong (0)
            JenisPembayaran metode = new JenisPembayaran(gopayRadio.isSelected() ? "GoPay" : "Cash");
            Order order = new Order("UR-" + System.currentTimeMillis(), customer, driverTerpilih, metode,
                    pickupField.getText().trim(), tujuanField.getText().trim());
            orderDAO.insert(order);

            // 2. perjalanan selesai -> baru minta rating & tip (boleh dilewati)
            if (RatingDialog.tampil(order)) {
                orderDAO.updateRatingTip(order);
            }

            // 3. bayar, simpan struk ke Transaksi.txt, tampilkan struk
            String hasilBayar = metode.bayar(order.hitungTotal());
            order.cetakStruk();
            lblStatus.setText(hasilBayar + " | Struk tersimpan di Transaksi.txt");
            StrukDialog.tampil(order);

            resetForm();
        } catch (SQLException e) {
            e.printStackTrace();
            lblStatus.setText("Status: gagal menyimpan pesanan! " + e.getMessage());
            Notif.alert(Alert.AlertType.ERROR, "Gagal menyimpan", e.getMessage());
        }
    }

    @FXML
    private void handleReset() {
        resetForm();
    }

    // ================= Helper =================
    private String validasiForm() {
        if (namaField.getText().trim().isEmpty()) return "Nama customer tidak boleh kosong.";
        if (!telpField.getText().trim().matches("08\\d{8,11}"))
            return "Nomor telepon harus diawali 08 dan berjumlah 10-13 digit.";
        if (pickupField.getText().trim().isEmpty()) return "Lokasi pickup tidak boleh kosong.";
        if (tujuanField.getText().trim().isEmpty()) return "Lokasi tujuan tidak boleh kosong.";
        return null;
    }

    private void tampilkanRincian(Customer customer, float harga) {
        float diskon = customer.hitungDiskon(harga);
        lblHarga.setText(Notif.rp(harga));
        lblDiskon.setText("- " + Notif.rp(diskon));
        lblTotal.setText(Notif.rp(harga - diskon));
    }

    private void resetForm() {
        // nama & telepon otomatis dari akun yang login
        namaField.setText(Session.getNama());
        telpField.setText(Session.getPengguna() != null ? Session.getPengguna().getTelp() : "");
        namaField.setDisable(true);
        telpField.setDisable(true);
        pickupField.clear();
        tujuanField.clear();
        gopayRadio.setSelected(true);
        driverTerpilih = null;
        lblDriverNama.setText("-");
        lblDriverKendaraan.setText("-");
        lblDriverPlat.setText("-");
        lblDriverTelp.setText("-");
        btnPesan.setDisable(true);

        // sebelum memesan, semua biaya Rp0
        lblHarga.setText(Notif.rp(0));
        lblDiskon.setText("- " + Notif.rp(0));
        lblTotal.setText(Notif.rp(0));
    }
}
