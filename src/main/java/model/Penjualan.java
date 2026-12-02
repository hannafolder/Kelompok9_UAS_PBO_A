package main.java.model;

import java.time.LocalDateTime;

/*
Model Penjualan merepresentasikan catatan transaksi dan memiliki Association (1-1) dengan Order.
*/
public class Penjualan {

    private int id;
    private String kodePenjualan;
    private LocalDateTime tanggalWaktu;
    private Order order;

    // Constructor
    public Penjualan(int id, String kodePenjualan,
                     LocalDateTime tanggalWaktu, Order order) {
        this.id = id;
        this.kodePenjualan = kodePenjualan;
        this.tanggalWaktu = tanggalWaktu;
        this.order = order;
    }

    // Getter
    public int getId() {
        return id;
    }

    public String getKodePenjualan() {
        return kodePenjualan;
    }

    public LocalDateTime getTanggalWaktu() {
        return tanggalWaktu;
    }

    public Order getOrder() {
        return order;
    }
}
