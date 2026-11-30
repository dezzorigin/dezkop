package dezkop;

/**
 * Pembayaran COD (Cash On Delivery) — bayar tunai saat barang diterima.
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class COD extends Pembayaran {

    /** Alamat pengiriman/penjemputan pelanggan. */
    private String alamat;

    /**
     * Membuat pembayaran COD.
     *
     * @param id     ID unik pembayaran
     * @param alamat alamat pelanggan
     */
    public COD(String id, String alamat) {
        super(id);
        this.alamat = alamat;
    }

    public String getAlamat() {
        return alamat;
    }

    @Override
    public String getNamaMetode() {
        return "COD";
    }

    @Override
    public String getDetail() {
        return alamat == null ? "" : alamat;
    }

    @Override
    public boolean bayar(double total) {
        // COD: pembayaran dicatat, uang diterima saat barang sampai.
        return total > 0;
    }
}
