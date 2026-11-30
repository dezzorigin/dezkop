package dezkop;

/**
 * Pengecualian saat stok barang tidak mencukupi permintaan.
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class StokTidakCukupException extends Exception {

    /**
     * Membuat pengecualian dengan pesan.
     *
     * @param pesan penjelasan kekurangan stok
     */
    public StokTidakCukupException(String pesan) {
        super(pesan);
    }
}
