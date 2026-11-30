package dezkop;

/**
 * Pembayaran QRIS — bayar dengan memindai kode QR.
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class QRIS extends Pembayaran {

    /** Kode QR toko dezkop! yang dipindai pelanggan. */
    private String kodeQr;

    /**
     * Membuat pembayaran QRIS.
     *
     * @param id     ID unik pembayaran
     * @param kodeQr kode QR toko
     */
    public QRIS(String id, String kodeQr) {
        super(id);
        this.kodeQr = kodeQr;
    }

    public String getKodeQr() {
        return kodeQr;
    }

    @Override
    public String getNamaMetode() {
        return "QRIS";
    }

    @Override
    public String getDetail() {
        return kodeQr;
    }

    @Override
    public boolean bayar(double total) {
        // Simulasi: pelanggan memindai kode QR dan membayar sejumlah total.
        return total > 0 && kodeQr != null && !kodeQr.isEmpty();
    }
}
