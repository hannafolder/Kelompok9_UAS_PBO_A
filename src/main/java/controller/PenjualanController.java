package main.java.controller;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import main.java.database.OrderDAO;
import main.java.model.Order;

// Riwayat pesanan
public class PenjualanController implements Refreshable {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    @FXML private TableView<Order> orderTable;
    @FXML private TableColumn<Order, String> colOrderId;
    @FXML private TableColumn<Order, String> colWaktu;
    @FXML private TableColumn<Order, String> colCustomer;
    @FXML private TableColumn<Order, String> colDriver;
    @FXML private TableColumn<Order, String> colRute;
    @FXML private TableColumn<Order, String> colMetode;
    @FXML private TableColumn<Order, String> colRating;
    @FXML private TableColumn<Order, String> colTip;
    @FXML private TableColumn<Order, String> colTotal;
    @FXML private Label lblJudul;
    @FXML private Button btnRating;
    @FXML private Button btnHapus;
    @FXML private Label lblRingkasan;
    @FXML private Label lblStatus;

    private final OrderDAO orderDAO = new OrderDAO();
    private final ObservableList<Order> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colOrderId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrderId()));
        colWaktu.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getWaktuOrder().format(FMT)));
        colCustomer.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCustomer().getNama()));
        colDriver.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDriver().getNama()));
        colRute.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getLokasiPickup() + " -> " + c.getValue().getLokasiDropoff()));
        colMetode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPembayaran().getJenis()));
        colRating.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getRating() == 0 ? "Belum dinilai" : c.getValue().getRating() + "/5"));
        colTip.setCellValueFactory(c -> new SimpleStringProperty(Notif.rp(c.getValue().getTip())));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(Notif.rp(c.getValue().hitungTotal())));
        orderTable.setItems(data);

        // isi halaman menyesuaikan peran yang login
        Session.Role role = Session.getRole();
        if (role == Session.Role.PELANGGAN) {
            lblJudul.setText("Riwayat Saya");
        } else if (role == Session.Role.DRIVER) {
            lblJudul.setText("Pesanan Saya");
        } else {
            lblJudul.setText("Manage Penjualan");
        }
        // hanya pelanggan (pemilik order) yang menilai
        tampil(btnRating, role == Session.Role.PELANGGAN);
        tampil(btnHapus, role == Session.Role.ADMIN);
        loadData();
    }

    @Override
    public void refresh() {
        loadData();
    }

    // ================= RETRIEVE =================
    private void loadData() {
        try {
            Session.Role role = Session.getRole();
            List<Order> hasil;
            if (role == Session.Role.PELANGGAN) {
                hasil = orderDAO.getOrderByCustomer(Session.getPengguna().getId());
            } else if (role == Session.Role.DRIVER) {
                hasil = orderDAO.getOrderByDriver(Session.getPengguna().getId());
            } else {
                hasil = orderDAO.getAllOrder();
            }
            data.setAll(hasil);

            float total = 0;
            float jumlahRating = 0;
            int dinilai = 0;
            for (Order o : data) {
                total += o.hitungTotal();
                if (o.getRating() > 0) {
                    jumlahRating += o.getRating();
                    dinilai++;
                }
            }

            if (role == Session.Role.DRIVER) {
                String rata = dinilai == 0 ? "-" : String.format("%.1f/5", jumlahRating / dinilai);
                lblRingkasan.setText("Total perjalanan: " + data.size() + "   |   Pendapatan: "
                        + Notif.rp(total) + "   |   Rata-rata rating: " + rata);
            } else if (role == Session.Role.PELANGGAN) {
                lblRingkasan.setText("Total pesanan: " + data.size() + "   |   Total pengeluaran: " + Notif.rp(total));
            } else {
                lblRingkasan.setText("Total pesanan: " + data.size() + "   |   Total pendapatan: " + Notif.rp(total));
            }
            lblStatus.setText("Status: terhubung ke PostgreSQL.");
        } catch (SQLException e) {
            e.printStackTrace();
            lblStatus.setText("Status: koneksi database GAGAL! " + e.getMessage());
        }
    }

    private void tampil(Button tombol, boolean tampilkan) {
        tombol.setVisible(tampilkan);
        tombol.setManaged(tampilkan);
    }

    @FXML
    private void handleLihatStruk() {
        Order o = orderTable.getSelectionModel().getSelectedItem();
        if (o == null) {
            Notif.alert(Alert.AlertType.INFORMATION, "Belum memilih", "Pilih satu baris pesanan dulu.");
            return;
        }
        StrukDialog.tampil(o);
    }

    // ================= UPDATE =================
    @FXML
    private void handleRating() {
        Order o = orderTable.getSelectionModel().getSelectedItem();
        if (o == null) {
            Notif.alert(Alert.AlertType.INFORMATION, "Belum memilih", "Pilih satu baris pesanan dulu.");
            return;
        }
        if (o.getRating() > 0) {
            Notif.alert(Alert.AlertType.INFORMATION, "Sudah dinilai",
                    "Pesanan ini sudah diberi rating, tidak bisa diubah lagi.");
            return;
        }
        if (!RatingDialog.tampil(o)) {
            return;
        }
        try {
            orderDAO.updateRatingTip(o);
            o.cetakStruk();                 // struk terbaru ikut dicatat di Transaksi.txt
            lblStatus.setText("Rating & tip pesanan " + o.getOrderId() + " disimpan.");
            loadData();
            StrukDialog.tampil(o);
        } catch (SQLException e) {
            e.printStackTrace();
            Notif.alert(Alert.AlertType.ERROR, "Gagal menyimpan", e.getMessage());
            loadData();
        }
    }

    // ================= DELETE =================
    @FXML
    private void handleHapus() {
        Order o = orderTable.getSelectionModel().getSelectedItem();
        if (o == null) {
            Notif.alert(Alert.AlertType.INFORMATION, "Belum memilih", "Pilih satu baris pesanan dulu.");
            return;
        }
        if (!Notif.konfirmasi("Hapus pesanan " + o.getOrderId() + "?")) {
            return;
        }
        try {
            if (orderDAO.delete(o.getId())) {
                lblStatus.setText("Pesanan " + o.getOrderId() + " dihapus.");
                loadData();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Notif.alert(Alert.AlertType.ERROR, "Gagal menghapus", e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        loadData();
    }
}
