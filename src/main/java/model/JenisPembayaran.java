package main.java.model;

import java.util.Locale;

public class JenisPembayaran {

    private static final Locale ID = Locale.forLanguageTag("id-ID");

    private int id;
    private String jenis;

    public JenisPembayaran(String jenis) {
        this.jenis = jenis;
    }

    // Konstruktor dengan id (dipakai saat data dari database)
    public JenisPembayaran(int id, String jenis) {
        this(jenis);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getJenis() {
        return jenis;
    }

    // Mengembalikan pesan hasil pembayaran (ditampilkan di GUI)
    public String bayar(float jumlah) {
        if (jenis.equalsIgnoreCase("GoPay")) {
            return String.format(ID, "Pembayaran GoPay berhasil. Saldo berkurang Rp%,.0f", jumlah);
        }
        return String.format(ID, "Pembayaran Cash berhasil: Rp%,.0f", jumlah);
    }

    @Override
    public String toString() {
        return jenis;
    }
}
