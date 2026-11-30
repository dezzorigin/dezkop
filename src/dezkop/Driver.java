package dezkop;

/**
 * Driver — kelas abstrak pengendali alur aplikasi.
 *
 * <p>Sesuai class diagram UAS, Driver adalah parent dari {@link AdminDriver}
 * dan {@link CustomerDriver}. Method abstrak {@link #jalankan()} dijalankan
 * berbeda oleh tiap subclass: AdminDriver membuka panel admin, CustomerDriver
 * membuka katalog toko (polymorphism).</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public abstract class Driver {

    /** Akun yang sedang login dan dikendalikan driver ini. */
    protected Akun akun;

    /**
     * Membuat driver untuk akun yang sedang login.
     *
     * @param akun akun yang sedang login
     */
    protected Driver(Akun akun) {
        this.akun = akun;
    }

    public Akun getAkun() {
        return akun;
    }

    /**
     * Menjalankan alur utama untuk akun ini (membuka jendela yang sesuai).
     */
    public abstract void jalankan();
}
