package main.java.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.mindrot.jbcrypt.BCrypt;

import main.java.model.Admin;
import main.java.model.Customer;
import main.java.model.Driver;
import main.java.model.Pengguna;

/*

DAO untuk tabel pengguna:
pengguna (id, nama, telp, role, username, password)
- customer (customer_id)
- driver (driver_id, jenis_kendaraan, plat_nomor)
- admin (admin_id, jabatan)
Password disimpan sebagai HASH BCrypt, bukan teks asli.

 */

public class PenggunaDAO {

    // ================= BCrypt =================
    private String hash(String passwordAsli) {
        return BCrypt.hashpw(passwordAsli, BCrypt.gensalt(12));
    }

    private boolean cocok(String passwordAsli, String hashTersimpan) {
        if (hashTersimpan == null) {
            return false;               // akun lama yang belum punya password
        }
        try {
            return BCrypt.checkpw(passwordAsli, hashTersimpan);
        } catch (IllegalArgumentException e) {
            return false;               // format hash di database tidak valid
        }
    }

    // ================= LOGIN =================
    // Mengembalikan Customer kalau username & password cocok, selain itu null.
    public Customer loginCustomer(String username, String password) throws SQLException {
        String sql = "SELECT p.id, p.nama, p.telp, p.username, p.password FROM pengguna p "
                + "INNER JOIN customer c ON c.customer_id = p.id WHERE p.username = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && cocok(password, rs.getString("password"))) {
                    Customer c = new Customer(rs.getInt("id"), rs.getString("nama"), rs.getString("telp"));
                    c.setUsername(rs.getString("username"));
                    c.setPassword(rs.getString("password"));
                    return c;
                }
            }
        }
        return null;
    }

    // Mengembalikan Driver kalau username & password cocok, selain itu null.
    public Driver loginDriver(String username, String password) throws SQLException {
        String sql = "SELECT p.id, p.nama, p.telp, p.username, p.password, d.jenis_kendaraan, d.plat_nomor "
                + "FROM pengguna p INNER JOIN driver d ON d.driver_id = p.id WHERE p.username = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && cocok(password, rs.getString("password"))) {
                    Driver d = new Driver(rs.getInt("id"), rs.getString("nama"), rs.getString("telp"),
                            rs.getString("jenis_kendaraan"), rs.getString("plat_nomor"));
                    d.setUsername(rs.getString("username"));
                    d.setPassword(rs.getString("password"));
                    return d;
                }
            }
        }
        return null;
    }

    // Mengembalikan Admin kalau username & password cocok, selain itu null.
    public Admin loginAdmin(String username, String password) throws SQLException {
        String sql = "SELECT p.id, p.nama, p.telp, p.username, p.password, a.jabatan "
                + "FROM pengguna p INNER JOIN admin a ON a.admin_id = p.id WHERE p.username = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && cocok(password, rs.getString("password"))) {
                    Admin a = new Admin(rs.getInt("id"), rs.getString("nama"), rs.getString("telp"),
                            rs.getString("jabatan"));
                    a.setUsername(rs.getString("username"));
                    a.setPassword(rs.getString("password"));
                    return a;
                }
            }
        }
        return null;
    }

    // ================= DRIVER =================
    public List<Driver> getAllDriver() throws SQLException {
        List<Driver> list = new ArrayList<>();
        String sql = "SELECT p.id, p.nama, p.telp, p.username, p.password, d.jenis_kendaraan, d.plat_nomor "
                + "FROM pengguna p INNER JOIN driver d ON d.driver_id = p.id ORDER BY p.id";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Driver d = new Driver(rs.getInt("id"), rs.getString("nama"), rs.getString("telp"),
                        rs.getString("jenis_kendaraan"), rs.getString("plat_nomor"));
                d.setUsername(rs.getString("username"));
                d.setPassword(rs.getString("password"));
                list.add(d);
            }
        }
        return list;
    }

    // Memilih driver secara random dari data driver di database
    public Driver getRandomDriver() throws SQLException {
        List<Driver> list = getAllDriver();
        if (list.isEmpty()) {
            return null;
        }
        return list.get(new Random().nextInt(list.size()));
    }

    // Password di object Driver masih teks asli, di-hash di sini sebelum disimpan
    public void insertDriver(Driver d) throws SQLException {
        String hashed = hash(d.getPassword());
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO pengguna (nama, telp, role, username, password) "
                                + "VALUES (?, ?, 'Driver', ?, ?) RETURNING id")) {
                    ps.setString(1, d.getNama());
                    ps.setString(2, d.getTelp());
                    ps.setString(3, d.getUsername());
                    ps.setString(4, hashed);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            d.setId(rs.getInt("id"));
                        }
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO driver (driver_id, jenis_kendaraan, plat_nomor) VALUES (?, ?, ?)")) {
                    ps.setInt(1, d.getId());
                    ps.setString(2, d.getJenisKendaraan());
                    ps.setString(3, d.getPlatNomor());
                    ps.executeUpdate();
                }
                conn.commit();
                d.setPassword(hashed);      // di memori simpan hash saja
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // gantiPassword = true  -> password di object adalah teks asli, di-hash lalu disimpan
    // gantiPassword = false -> kolom password di database tidak diubah
    public void updateDriver(Driver d, boolean gantiPassword) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                updatePengguna(conn, d, gantiPassword);
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE driver SET jenis_kendaraan = ?, plat_nomor = ? WHERE driver_id = ?")) {
                    ps.setString(1, d.getJenisKendaraan());
                    ps.setString(2, d.getPlatNomor());
                    ps.setInt(3, d.getId());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // ================= CUSTOMER =================
    public List<Customer> getAllCustomer() throws SQLException {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT p.id, p.nama, p.telp, p.username, p.password FROM pengguna p "
                + "INNER JOIN customer c ON c.customer_id = p.id ORDER BY p.id";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Customer c = new Customer(rs.getInt("id"), rs.getString("nama"), rs.getString("telp"));
                c.setUsername(rs.getString("username"));
                c.setPassword(rs.getString("password"));
                list.add(c);
            }
        }
        return list;
    }

    // Customer baru: insert ke tabel induk (pengguna) lalu tabel anak (customer).
    // Password di object masih teks asli -> di-hash di sini.
    public void insertCustomer(Customer c) throws SQLException {
        String hashed = hash(c.getPassword());
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO pengguna (nama, telp, role, username, password) "
                                + "VALUES (?, ?, 'Customer', ?, ?) RETURNING id")) {
                    ps.setString(1, c.getNama());
                    ps.setString(2, c.getTelp());
                    ps.setString(3, c.getUsername());
                    ps.setString(4, hashed);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            c.setId(rs.getInt("id"));
                        }
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO customer (customer_id) VALUES (?)")) {
                    ps.setInt(1, c.getId());
                    ps.executeUpdate();
                }
                conn.commit();
                c.setPassword(hashed);      // di memori simpan hash saja
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Dipakai saat daftar: mencari customer lama berdasarkan nomor telepon (null kalau belum ada)
    public Customer findCustomerByTelp(String telp) throws SQLException {
        String sql = "SELECT p.id, p.nama, p.telp, p.username, p.password FROM pengguna p "
                + "INNER JOIN customer c ON c.customer_id = p.id WHERE p.telp = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, telp);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Customer c = new Customer(rs.getInt("id"), rs.getString("nama"), rs.getString("telp"));
                    c.setUsername(rs.getString("username"));
                    c.setPassword(rs.getString("password"));
                    return c;
                }
            }
        }
        return null;
    }

    // ================= ADMIN =================
    public List<Admin> getAllAdmin() throws SQLException {
        List<Admin> list = new ArrayList<>();
        String sql = "SELECT p.id, p.nama, p.telp, p.username, p.password, a.jabatan "
                + "FROM pengguna p INNER JOIN admin a ON a.admin_id = p.id ORDER BY p.id";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Admin a = new Admin(rs.getInt("id"), rs.getString("nama"), rs.getString("telp"),
                        rs.getString("jabatan"));
                a.setUsername(rs.getString("username"));
                a.setPassword(rs.getString("password"));
                list.add(a);
            }
        }
        return list;
    }

    // Password di object Admin masih teks asli, di-hash di sini sebelum disimpan
    public void insertAdmin(Admin a) throws SQLException {
        String hashed = hash(a.getPassword());
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO pengguna (nama, telp, role, username, password) "
                                + "VALUES (?, ?, 'Admin', ?, ?) RETURNING id")) {
                    ps.setString(1, a.getNama());
                    ps.setString(2, a.getTelp());
                    ps.setString(3, a.getUsername());
                    ps.setString(4, hashed);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            a.setId(rs.getInt("id"));
                        }
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO admin (admin_id, jabatan) VALUES (?, ?)")) {
                    ps.setInt(1, a.getId());
                    ps.setString(2, a.getJabatan());
                    ps.executeUpdate();
                }
                conn.commit();
                a.setPassword(hashed);      // di memori simpan hash saja
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // gantiPassword = true  -> password di object adalah teks asli, di-hash lalu disimpan
    // gantiPassword = false -> kolom password di database tidak diubah
    public void updateAdmin(Admin a, boolean gantiPassword) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                updatePengguna(conn, a, gantiPassword);
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE admin SET jabatan = ? WHERE admin_id = ?")) {
                    ps.setString(1, a.getJabatan());
                    ps.setInt(2, a.getId());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Jumlah admin berjabatan Owner (supaya Owner terakhir tidak bisa dihapus/diturunkan)
    public int hitungOwner() throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT count(*) FROM admin WHERE jabatan = 'Owner'");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // ================= Customer & Driver) =================
    public void updatePengguna(Pengguna p, boolean gantiPassword) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            updatePengguna(conn, p, gantiPassword);
        }
    }

    private void updatePengguna(Connection conn, Pengguna p, boolean gantiPassword) throws SQLException {
        if (gantiPassword) {
            String hashed = hash(p.getPassword());
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE pengguna SET nama = ?, telp = ?, username = ?, password = ? WHERE id = ?")) {
                ps.setString(1, p.getNama());
                ps.setString(2, p.getTelp());
                ps.setString(3, p.getUsername());
                ps.setString(4, hashed);
                ps.setInt(5, p.getId());
                ps.executeUpdate();
            }
            p.setPassword(hashed);
        } else {
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE pengguna SET nama = ?, telp = ?, username = ? WHERE id = ?")) {
                ps.setString(1, p.getNama());
                ps.setString(2, p.getTelp());
                ps.setString(3, p.getUsername());
                ps.setInt(4, p.getId());
                ps.executeUpdate();
            }
        }
    }

    // Tabel customer/driver ikut terhapus (ON DELETE CASCADE).
    // Gagal dengan SQLState 23503 kalau pengguna masih punya pesanan.
    public boolean deletePengguna(int id) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM pengguna WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Cek apakah nomor telepon sudah dipakai role yang sama (excludeId = id yang sedang diedit, 0 kalau baru)
    public boolean telpTerpakai(String telp, String role, int excludeId) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT 1 FROM pengguna WHERE telp = ? AND role = ? AND id <> ?")) {
            ps.setString(1, telp);
            ps.setString(2, role);
            ps.setInt(3, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Username harus unik di semua role
    public boolean usernameTerpakai(String username, int excludeId) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT 1 FROM pengguna WHERE username = ? AND id <> ?")) {
            ps.setString(1, username);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}