package dezkop;

/**
 * Pembayaran — kelas abstrak metode pembayaran.
 *
 * <p>Sesuai class diagram UAS: {@code id : String}, parent dari
 * {@link QRIS}, {@link Bank}, dan {@link COD}. Method abstrak
 * {@link #bayar(double)} diimplementasikan berbeda oleh tiap subclass
 * (polymorphism): QRIS memproses kode QR, Bank memproses transfer,
 * COD mencatat pembayaran di tempat.</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public abstract class Pembayaran {

    /** ID unik pembayaran, contoh: "PAY-QRIS-001". */
    protected String id;

    /**
     * Membuat metode pembayaran baru.
     *
     * @param id ID unik pembayaran
     */
    protected Pembayaran(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    /**
     * Nama metode pembayaran, contoh: "QRIS", "TRANSFER BANK", "COD".
     *
     * @return nama metode
     */
    public abstract String getNamaMetode();

    /**
     * Detail metode pembayaran untuk ditampilkan di invoice,
     * contoh: kode QR, nama bank + rekening, atau alamat COD.
     *
     * @return detail metode
     */
    public abstract String getDetail();

    /**
     * Memproses pembayaran sebesar total yang diberikan.
     *
     * @param total total yang harus dibayar (Rupiah)
     * @return true jika pembayaran berhasil diproses
     */
    public abstract boolean bayar(double total);

    /**
     * Membuat objek pembayaran dari data CSV transaksi.
     * Format detail: untuk QRIS berisi kode QR, Bank berisi
     * "NamaBank|NoRekening", COD berisi alamat.
     *
     * @param metode nama metode ("QRIS", "TRANSFER BANK", atau "COD")
     * @param detail detail metode dari file
     * @param id     ID pembayaran
     * @return objek pembayaran yang sesuai
     */
    public static Pembayaran fromData(String metode, String detail, String id) {
        if (metode == null) {
            return new COD(id, "");
        }
        switch (metode.toUpperCase()) {
            case "QRIS":
                return new QRIS(id, detail);
            case "TRANSFER BANK": {
                // Detail tersimpan sebagai "NamaBank NoRekening".
                int spasi = detail.lastIndexOf(' ');
                String bank = spasi > 0 ? detail.substring(0, spasi) : "BCA";
                String rek = spasi > 0 ? detail.substring(spasi + 1) : "-";
                return new Bank(id, bank, rek);
            }
            default:
                return new COD(id, detail);
        }
    }
}
