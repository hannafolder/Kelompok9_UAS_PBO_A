package main.java.model;

public class Customer extends Pengguna {

    public Customer(String nama, String telp) {
        super(nama, telp);
    }

    public Customer(int id, String nama, String telp) {
        super(id, nama, telp);
    }

    // Diskon 10% untuk harga minimal Rp50.000
    @Override
    public float hitungDiskon(float harga) {
        if (harga >= 50000) {
            return harga * 0.10f;
        }
        return 0;
    }

    // Nama wajib diisi, telepon diawali 08 dan 10-13 digit
    @Override
    public boolean validate() {
        return getNama() != null && !getNama().trim().isEmpty()
                && getTelp() != null && getTelp().matches("08\\d{8,11}");
    }

    @Override
    public String toString() {
        return getNama() + " (" + getTelp() + ")";
    }
}
