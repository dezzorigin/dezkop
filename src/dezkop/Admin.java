package dezkop;

/**
 * Akun Admin dezkop! — pengelola toko.
 *
 * <p>Admin dapat menambah, menghapus, dan mengubah barang, serta melihat
 * dan menerima transaksi pelanggan. Sesuai class diagram UAS, box Admin
 * hanya berisi nama (tanpa atribut tambahan).</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class Admin extends Akun {

    /**
     * Membuat akun admin baru.
     *
     * @param id       ID unik akun
     * @param username username login
     * @param password password login
     * @param nama     nama tampilan
     */
    public Admin(String id, String username, String password, String nama) {
        super(id, username, password, nama);
    }

    @Override
    public String getPeran() {
        return "ADMIN";
    }
}
