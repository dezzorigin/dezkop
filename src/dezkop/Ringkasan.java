package dezkop;

/**
 * Ringkasan — interface untuk objek yang bisa menampilkan ringkasan
 * satu baris tentang dirinya (dipakai di tabel, list, dan log).
 *
 * <p>Contoh penerapan interface (penilaian: Abstraction/Interface):
 * diimplementasikan oleh {@link Akun}, {@link Barang}, {@link Transaksi},
 * dan {@link Invoice}.</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public interface Ringkasan {

    /**
     * Ringkasan satu baris tentang objek ini.
     *
     * @return teks ringkasan
     */
    String ringkasan();
}
