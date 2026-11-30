package dezkop;

/**
 * Akun pengguna dezkop! — kelas induk (parent) dari {@link Admin} dan {@link Customer}.
 *
 * <p>Sesuai class diagram UAS: field {@code id : String}. Ditambah {@code username},
 * {@code password} dan {@code nama} agar login bisa berjalan, serta method abstrak
 * {@link #getPeran()} sebagai contoh polymorphism (Admin dan Customer
 * mengimplementasikannya secara berbeda).</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public abstract class Akun implements Ringkasan {

    /** ID unik akun, contoh: "ADM-01" atau "CST-01". */
    protected String id;

    /** Username untuk login (unik). */
    protected String username;

    /** Password login (disimpan apa adanya untuk keperluan UAS). */
    protected String password;

    /** Nama tampilan akun. */
    protected String nama;

    /**
     * Membuat akun baru.
     *
     * @param id       ID unik akun
     * @param username username login
     * @param password password login
     * @param nama     nama tampilan
     */
    protected Akun(String id, String username, String password, String nama) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.nama = nama;
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    /**
     * Peran akun, contoh: "ADMIN" atau "PELANGGAN".
     * Diimplementasikan berbeda oleh tiap subclass (polymorphism).
     *
     * @return peran akun
     */
    public abstract String getPeran();

    /**
     * Memeriksa apakah password yang dimasukkan cocok.
     *
     * @param password password yang dimasukkan saat login
     * @return true jika cocok
     */
    public boolean cocokPassword(String password) {
        return this.password != null && this.password.equals(password);
    }

    @Override
    public String ringkasan() {
        return getPeran() + " | " + id + " | " + nama + " (" + username + ")";
    }

    @Override
    public String toString() {
        return ringkasan();
    }

    /**
     * Serialisasi ke satu baris CSV: {@code id|username|password|nama|peran}.
     *
     * @return baris CSV akun ini
     */
    public String toCsv() {
        return DataStore.amankan(id) + "|" + DataStore.amankan(username) + "|"
                + DataStore.amankan(password) + "|" + DataStore.amankan(nama)
                + "|" + getPeran();
    }
}
