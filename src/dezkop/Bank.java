package dezkop;

/**
 * Pembayaran Transfer Bank — bayar ke rekening toko.
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class Bank extends Pembayaran {

    /** Nama bank tujuan, contoh: "BCA". */
    private String namaBank;

    /** Nomor rekening tujuan. */
    private String nomorRekening;

    /**
     * Membuat pembayaran transfer bank.
     *
     * @param id            ID unik pembayaran
     * @param namaBank      nama bank tujuan
     * @param nomorRekening nomor rekening tujuan
     */
    public Bank(String id, String namaBank, String nomorRekening) {
        super(id);
        this.namaBank = namaBank;
        this.nomorRekening = nomorRekening;
    }

    public String getNamaBank() {
        return namaBank;
    }

    public String getNomorRekening() {
        return nomorRekening;
    }

    @Override
    public String getNamaMetode() {
        return "TRANSFER BANK";
    }

    @Override
    public String getDetail() {
        // Dipisah spasi (bukan "|") agar aman disimpan di CSV transaksi.
        return namaBank + " " + nomorRekening;
    }

    @Override
    public boolean bayar(double total) {
        // Simulasi: pelanggan transfer sejumlah total ke rekening toko.
        return total > 0 && nomorRekening != null && !nomorRekening.isEmpty();
    }
}
