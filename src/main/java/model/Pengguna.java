package main.java.model;

// ABSTRACT CLASS
public abstract class Pengguna {

    // Aturan username & password
    private static final String USERNAME_REGEX = "^[A-Za-z0-9._@-]{4,30}$";
    private static final String PASSWORD_REGEX =
            "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*()+=._-])(?=\\S+$).{8,20}$";

    public static final String ATURAN_USERNAME =
            "Username 4-30 karakter: huruf, angka, titik, underscore, strip, atau @.";
    public static final String ATURAN_PASSWORD =
            "Password 8-20 karakter, wajib ada huruf besar, huruf kecil, angka, "
            + "dan simbol (!@#$%^&*()+=._-), tanpa spasi.";

    private int id;
    private String nama;
    private String telp;
    private String username;
    private String password;

    public Pengguna(String nama, String telp) {
        this.nama = nama;
        this.telp = telp;
    }

    public Pengguna(int id, String nama, String telp) {
        this(nama, telp);
        this.id = id;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getTelp() { return telp; }
    public void setTelp(String telp) { this.telp = telp; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public static boolean usernameValid(String username) {
        return username != null && username.matches(USERNAME_REGEX);
    }

    public static boolean passwordValid(String password) {
        return password != null && password.matches(PASSWORD_REGEX);
    }

    // ABSTRACT METHOD
    public abstract float hitungDiskon(float harga);

    // ABSTRACT METHOD
    public abstract boolean validate();
}