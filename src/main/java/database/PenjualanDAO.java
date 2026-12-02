package main.java.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import main.java.model.Customer;
import main.java.model.Driver;
import main.java.model.JenisPembayaran;
import main.java.model.Order;
import main.java.model.Penjualan;

/*
DAO Penjualan (tabel penjualan, relasi 1-1 ke orders).
Baris penjualan dibuat oleh OrderDAO.insert dalam transaksi yang sama dengan order,
dan terhapus otomatis (ON DELETE CASCADE) saat order dihapus.
 */
public class PenjualanDAO {

    // ================= CREATE =================
    // Dipanggil dengan koneksi milik transaksi order (bukan koneksi baru).
    public void insert(Connection conn, Order o) throws SQLException {
        String sql =
            "INSERT INTO penjualan (kode_penjualan, tanggal_waktu, order_id) VALUES (?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, String.format("PJ-%04d", o.getId()));
            ps.setTimestamp(2, Timestamp.valueOf(o.getWaktuOrder()));
            ps.setInt(3, o.getId());
            ps.executeUpdate();
        }
    }

    // ================= RETRIEVE =================

    public List<Penjualan> getAllPenjualan() throws SQLException {

        List<Penjualan> list = new ArrayList<>();

        String sql =
            "SELECT p.id AS pid, p.kode_penjualan, p.tanggal_waktu, " +
            "o.id, o.order_id, o.waktu, " +
            "o.pickup, o.dropoff, o.rating, o.tip, o.harga, " +
            "jp.id AS jpid, jp.jenis, " +
            "c.id AS cid, c.nama AS cnama, c.telp AS ctelp, " +
            "d.id AS did, d.nama AS dnama, d.telp AS dtelp, " +
            "dr.jenis_kendaraan, dr.plat_nomor " +
            "FROM penjualan p " +
            "INNER JOIN orders o ON p.order_id = o.id " +
            "INNER JOIN jenis_pembayaran jp ON o.pembayaran_id = jp.id " +
            "INNER JOIN customer cu ON o.customer = cu.customer_id " +
            "INNER JOIN pengguna c ON cu.customer_id = c.id " +
            "INNER JOIN driver dr ON o.driver = dr.driver_id " +
            "INNER JOIN pengguna d ON dr.driver_id = d.id " +
            "ORDER BY p.id DESC";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Customer customer = new Customer(
                    rs.getInt("cid"),
                    rs.getString("cnama"),
                    rs.getString("ctelp")
                );

                Driver driver = new Driver(
                    rs.getInt("did"),
                    rs.getString("dnama"),
                    rs.getString("dtelp"),
                    rs.getString("jenis_kendaraan"),
                    rs.getString("plat_nomor")
                );

                LocalDateTime waktu = rs.getTimestamp("waktu").toLocalDateTime();

                Order order = new Order(
                    rs.getInt("id"),
                    rs.getString("order_id"),
                    waktu,
                    customer,
                    driver,
                    new JenisPembayaran(rs.getInt("jpid"), rs.getString("jenis")),
                    rs.getString("pickup"),
                    rs.getString("dropoff"),
                    rs.getInt("rating"),
                    rs.getFloat("tip"),
                    rs.getFloat("harga")
                );

                list.add(new Penjualan(
                    rs.getInt("pid"),
                    rs.getString("kode_penjualan"),
                    rs.getTimestamp("tanggal_waktu").toLocalDateTime(),
                    order
                ));
            }
        }

        return list;
    }
}
