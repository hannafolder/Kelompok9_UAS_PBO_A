package main.java.controller;

import main.java.model.Admin;
import main.java.model.Pengguna;

// Menyimpan siapa yang sedang login
public class Session {

    public enum Role { PELANGGAN, DRIVER, ADMIN }

    private static Role role;
    private static Pengguna pengguna;

    public static void login(Role r, Pengguna p) {
        role = r;
        pengguna = p;
    }

    public static void logout() {
        role = null;
        pengguna = null;
    }

    public static Role getRole() { return role; }
    public static Pengguna getPengguna() { return pengguna; }

    public static String getNama() {
        return pengguna != null ? pengguna.getNama() : "Admin";
    }

    // Jabatan admin yang sedang login ("" kalau bukan admin)
    public static String getJabatan() {
        return pengguna instanceof Admin ? ((Admin) pengguna).getJabatan() : "";
    }

    public static boolean isOwner() {
        return pengguna instanceof Admin && ((Admin) pengguna).isOwner();
    }
}