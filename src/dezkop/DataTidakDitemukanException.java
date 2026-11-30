package dezkop;

/**
 * Pengecualian saat data yang dicari (barang, akun, transaksi) tidak ada.
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class DataTidakDitemukanException extends Exception {

    /**
     * Membuat pengecualian dengan pesan.
     *
     * @param pesan penjelasan data yang tidak ditemukan
     */
    public DataTidakDitemukanException(String pesan) {
        super(pesan);
    }
}
