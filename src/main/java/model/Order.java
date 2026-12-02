package main.java.model;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Order implements CetakStruk {

    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private static final String GARIS = "==================================================";
    private static final String STRIP = "--------------------------------------------------";

    private int id;
    private String orderId;
    private float harga;
    private Customer customer;
    private Driver driver;
    private JenisPembayaran pembayaran;
    private String lokasiPickup;
    private String lokasiDropoff;
    private int rating;
    private float tip;
    private LocalDateTime waktuOrder;

    public Order(String orderId, Customer customer, Driver driver,
                 JenisPembayaran pembayaran, String lokasiPickup, String lokasiDropoff) {
        this.orderId = orderId;
        this.customer = customer;
        this.driver = driver;
        this.pembayaran = pembayaran;
        this.lokasiPickup = lokasiPickup;
        this.lokasiDropoff = lokasiDropoff;
        this.harga = 50000;
        this.rating = 0;
        this.tip = 0;
        this.waktuOrder = LocalDateTime.now();
    }

    public Order(int id, String orderId, LocalDateTime waktuOrder, Customer customer, Driver driver,
                 JenisPembayaran pembayaran, String lokasiPickup, String lokasiDropoff,
                 int rating, float tip, float harga) {
        this(orderId, customer, driver, pembayaran, lokasiPickup, lokasiDropoff);
        this.id = id;
        this.waktuOrder = waktuOrder;
        this.rating = rating;
        this.tip = tip;
        this.harga = harga;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getOrderId() { return orderId; }
    public float getHarga() { return harga; }
    public Customer getCustomer() { return customer; }
    public Driver getDriver() { return driver; }
    public JenisPembayaran getPembayaran() { return pembayaran; }
    public String getLokasiPickup() { return lokasiPickup; }
    public String getLokasiDropoff() { return lokasiDropoff; }
    public int getRating() { return rating; }
    public float getTip() { return tip; }
    public LocalDateTime getWaktuOrder() { return waktuOrder; }

    public void setRating(int rating) { this.rating = rating; }
    public void setTip(float tip) { this.tip = tip; }

    // Diskon diambil dari Customer (polymorphism)
    public float hitungDiskon() {
        return customer.hitungDiskon(harga);
    }

    public float hitungTotal() {
        return harga - hitungDiskon() + tip;
    }

    // Implementasi interface: simpan struk ke <folder user>/U-RIDE/Transaksi.txt
    @Override
    public void cetakStruk() {
        try {
            Path file = Paths.get(System.getProperty("user.home"), "U-RIDE", "Transaksi.txt");
            Files.createDirectories(file.getParent());
            try (PrintWriter writer = new PrintWriter(new FileWriter(file.toFile(), true))) {
                writer.println(buatStruk());
                writer.println();
            }
        } catch (IOException e) {
            System.out.println("Gagal menyimpan transaksi: " + e.getMessage());
        }
    }

    private String baris(String label, String isi) {
        return String.format(ID, "%-14s : %s%n", label, isi);
    }

    private String rp(float angka) {
        return String.format(ID, "Rp%,12.0f", angka);
    }

    // Membuat isi struk
    public String buatStruk() {
        StringBuilder s = new StringBuilder();
        s.append(GARIS).append("\n");
        s.append("                  U-RIDE\n");
        s.append("                Untar Ride\n");
        s.append(GARIS).append("\n");
        s.append(baris("ID Pesanan", orderId));
        s.append(baris("Waktu", waktuOrder.format(FMT))).append("\n");

        s.append("CUSTOMER\n").append(STRIP).append("\n");
        s.append(baris("Nama", customer.getNama()));
        s.append(baris("Telepon", customer.getTelp())).append("\n");

        s.append("DRIVER\n").append(STRIP).append("\n");
        s.append(baris("Nama", driver.getNama()));
        s.append(baris("Kendaraan", driver.getJenisKendaraan()));
        s.append(baris("Plat", driver.getPlatNomor())).append("\n");

        s.append("PERJALANAN\n").append(STRIP).append("\n");
        s.append(baris("Jemput", lokasiPickup));
        s.append(baris("Tujuan", lokasiDropoff)).append("\n");

        s.append("PEMBAYARAN\n").append(STRIP).append("\n");
        s.append(baris("Harga", rp(harga)));
        s.append(baris("Diskon", rp(hitungDiskon())));
        s.append(baris("Tip", rp(tip)));
        s.append(STRIP).append("\n");
        s.append(baris("Total", rp(hitungTotal())));
        s.append(baris("Metode", pembayaran.getJenis()));
        s.append(baris("Rating", rating == 0 ? "Belum dinilai" : rating + "/5")).append("\n");

        s.append("Terima kasih telah menggunakan U-RIDE!\n");
        s.append(GARIS);
        return s.toString();
    }
}
