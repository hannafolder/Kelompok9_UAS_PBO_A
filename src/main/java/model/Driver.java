package main.java.model;

public class Driver extends Pengguna {

    private String jenisKendaraan;
    private String platNomor;

    public Driver(String nama, String telp, String jenisKendaraan, String platNomor) {
        super(nama, telp);
        this.jenisKendaraan = jenisKendaraan;
        this.platNomor = platNomor;
    }

    public Driver(int id, String nama, String telp, String jenisKendaraan, String platNomor) {
        super(id, nama, telp);
        this.jenisKendaraan = jenisKendaraan;
        this.platNomor = platNomor;
    }

    public String getJenisKendaraan() { return jenisKendaraan; }
    public void setJenisKendaraan(String jenisKendaraan) { this.jenisKendaraan = jenisKendaraan; }

    public String getPlatNomor() { return platNomor; }
    public void setPlatNomor(String platNomor) { this.platNomor = platNomor; }

    @Override
    public float hitungDiskon(float harga) {
        return 0;
    }

    @Override
    public boolean validate() {
        return getNama() != null && !getNama().trim().isEmpty()
                && jenisKendaraan != null && !jenisKendaraan.trim().isEmpty()
                && platNomor != null && !platNomor.trim().isEmpty();
    }

    @Override
    public String toString() {
        return getNama() + " - " + jenisKendaraan + " (" + platNomor + ")";
    }
}
