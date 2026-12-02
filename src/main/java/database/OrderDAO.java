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

public class OrderDAO {

    private final PenjualanDAO penjualanDAO = new PenjualanDAO();

    // ================= RETRIEVE =================

    public List<Order> getAllOrder() throws SQLException {
        return ambil(null, 0);
    }

    // Riwayat pesanan milik customer
    public List<Order> getOrderByCustomer(int customerId) throws SQLException {
        return ambil("o.customer = ?", customerId);
    }

    // Pesanan yang dikerjakan driver
    public List<Order> getOrderByDriver(int driverId) throws SQLException {
        return ambil("o.driver = ?", driverId);
    }

    private List<Order> ambil(String filter, int id) throws SQLException {

        List<Order> list = new ArrayList<>();

        String sql =
            "SELECT o.id, o.order_id, o.waktu, " +
            "o.pickup, o.dropoff, o.rating, o.tip, o.harga, " +
            "jp.id AS jpid, jp.jenis, " +
            "c.id AS cid, c.nama AS cnama, c.telp AS ctelp, " +
            "d.id AS did, d.nama AS dnama, d.telp AS dtelp, " +
            "dr.jenis_kendaraan, dr.plat_nomor " +
            "FROM orders o " +
            "INNER JOIN jenis_pembayaran jp ON o.pembayaran_id = jp.id " +
            "INNER JOIN customer cu ON o.customer = cu.customer_id " +
            "INNER JOIN pengguna c ON cu.customer_id = c.id " +
            "INNER JOIN driver dr ON o.driver = dr.driver_id " +
            "INNER JOIN pengguna d ON dr.driver_id = d.id " +
            (filter != null ? "WHERE " + filter + " " : "") +
            "ORDER BY o.id DESC";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (filter != null) {
                ps.setInt(1, id);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Customer c = new Customer(
                        rs.getInt("cid"),
                        rs.getString("cnama"),
                        rs.getString("ctelp")
                    );

                    Driver d = new Driver(
                        rs.getInt("did"),
                        rs.getString("dnama"),
                        rs.getString("dtelp"),
                        rs.getString("jenis_kendaraan"),
                        rs.getString("plat_nomor")
                    );

                    JenisPembayaran pembayaran = new JenisPembayaran(
                        rs.getInt("jpid"),
                        rs.getString("jenis")
                    );

                    Timestamp timestamp = rs.getTimestamp("waktu");
                    LocalDateTime waktu = timestamp.toLocalDateTime();

                    Order o = new Order(
                        rs.getInt("id"),
                        rs.getString("order_id"),
                        waktu,
                        c,
                        d,
                        pembayaran,
                        rs.getString("pickup"),
                        rs.getString("dropoff"),
                        rs.getInt("rating"),
                        rs.getFloat("tip"),
                        rs.getFloat("harga")
                    );

                    list.add(o);
                }
            }
        }

        return list;
    }

    // ================= INSERT =================
    // Order dan catatan Penjualan disimpan dalam satu transaksi:
    // kalau salah satu gagal, keduanya dibatalkan.

    public void insert(Order o) throws SQLException {

        // jenis pembayaran dicari lewat nama; kalau tidak ada, kolom NOT NULL menolak
        String sql =
            "INSERT INTO orders " +
            "(order_id, waktu, customer, driver, pembayaran_id, " +
            "pickup, dropoff, rating, tip, harga) " +
            "VALUES (?, ?, ?, ?, (SELECT id FROM jenis_pembayaran WHERE jenis = ?), " +
            "?, ?, ?, ?, ?) RETURNING id";

        try (Connection conn = PostgreSQLConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {

                    ps.setString(1, o.getOrderId());
                    ps.setTimestamp(2, Timestamp.valueOf(o.getWaktuOrder()));
                    ps.setInt(3, o.getCustomer().getId());
                    ps.setInt(4, o.getDriver().getId());
                    ps.setString(5, o.getPembayaran().getJenis());
                    ps.setString(6, o.getLokasiPickup());
                    ps.setString(7, o.getLokasiDropoff());
                    ps.setInt(8, o.getRating());
                    ps.setFloat(9, o.getTip());
                    ps.setFloat(10, o.getHarga());

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            o.setId(rs.getInt("id"));
                        }
                    }
                }

                penjualanDAO.insert(conn, o);

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // ================= UPDATE RATING & TIP =================

    public void updateRatingTip(Order o) throws SQLException {

        String sql =
            "UPDATE orders SET rating = ?, tip = ? WHERE id = ?";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, o.getRating());
            ps.setFloat(2, o.getTip());
            ps.setInt(3, o.getId());

            ps.executeUpdate();
        }
    }

    // ================= DELETE =================
    // Baris penjualan ikut terhapus (ON DELETE CASCADE).

    public boolean delete(int id) throws SQLException {

        String sql = "DELETE FROM orders WHERE id = ?";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }
}
