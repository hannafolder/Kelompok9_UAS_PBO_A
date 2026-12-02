package main.java.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import main.java.model.JenisPembayaran;

// DAO untuk tabel jenis_pembayaran
public class JenisPembayaranDAO {

    // ================= RETRIEVE =================

    public List<JenisPembayaran> getAll() throws SQLException {
        List<JenisPembayaran> list = new ArrayList<>();
        String sql = "SELECT id, jenis FROM jenis_pembayaran ORDER BY id";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new JenisPembayaran(rs.getInt("id"), rs.getString("jenis")));
            }
        }
        return list;
    }

    // null kalau jenis tidak ada di database
    public JenisPembayaran getByJenis(String jenis) throws SQLException {
        String sql = "SELECT id, jenis FROM jenis_pembayaran WHERE jenis = ?";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, jenis);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new JenisPembayaran(rs.getInt("id"), rs.getString("jenis"));
                }
            }
        }
        return null;
    }
}
