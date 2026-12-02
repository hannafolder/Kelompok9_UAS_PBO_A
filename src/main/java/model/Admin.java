package main.java.model;

public class Admin extends Pengguna {

    // Pilihan jabatan admin (dipakai ComboBox dan validasi)
    public static final String[] DAFTAR_JABATAN = {"Administrator", "Owner", "Manager"};

    private String jabatan;

    public Admin(String nama, String telp, String jabatan) {
        super(nama, telp);
        this.jabatan = jabatan;
    }

    public Admin(int id, String nama, String telp, String jabatan) {
        super(id, nama, telp);
        this.jabatan = jabatan;
    }

    public String getJabatan() { return jabatan; }
    public void setJabatan(String jabatan) { this.jabatan = jabatan; }

    public boolean isOwner() {
        return "Owner".equals(jabatan);
    }

    // Admin tidak mendapat diskon
    @Override
    public float hitungDiskon(float harga) {
        return 0;
    }

    // Nama wajib diisi, jabatan harus salah satu pilihan, telepon diawali 08 (atau "-")
    @Override
    public boolean validate() {
        boolean jabatanValid = false;
        for (String j : DAFTAR_JABATAN) {
            if (j.equals(jabatan)) {
                jabatanValid = true;
            }
        }
        return getNama() != null && !getNama().trim().isEmpty()
                && jabatanValid
                && getTelp() != null
                && (getTelp().equals("-") || getTelp().matches("08\\d{8,11}"));
    }

    @Override
    public String toString() {
        return getNama() + " - " + jabatan;
    }
}