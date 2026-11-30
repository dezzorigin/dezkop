package dezkop;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Invoice — bukti pembayaran yang tercetak setelah transaksi diterima admin.
 *
 * <p>Sesuai class diagram UAS: {@code transaksi : Transaksi} dan
 * {@code pembayaran : Pembayaran}. Invoice dibuat oleh
 * {@link AdminDriver#terimaTransaksi(Transaksi)} dan masuk ke daftar
 * {@code invoiceSelesai} milik pelanggan (langkah 7 alur aplikasi).</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class Invoice implements Ringkasan {

    /** Nomor invoice, contoh: "INV-20261130-001". */
    private String id;

    /** Transaksi yang menjadi dasar invoice ini. */
    private Transaksi transaksi;

    /** Metode pembayaran yang dipakai transaksi ini. */
    private Pembayaran pembayaran;

    /** Waktu invoice diterbitkan, format "yyyy-MM-dd HH:mm". */
    private String tanggal;

    /** Total yang dibayar (Rupiah). */
    private int total;

    /** Penghitung agar nomor invoice unik walau dibuat dalam detik yang sama. */
    private static int penghitung = 0;

    /**
     * Membuat invoice baru untuk transaksi yang sudah diterima.
     *
     * @param transaksi transaksi yang sudah berstatus DITERIMA
     */
    public Invoice(Transaksi transaksi) {
        this(transaksi,
                "INV-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))
                        + "-" + String.format("%03d", ++penghitung),
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
    }

    /**
     * Membuat invoice dari data yang sudah ada (untuk load dari file).
     *
     * @param transaksi transaksi yang menjadi dasar invoice
     * @param id        nomor invoice
     * @param tanggal   waktu invoice diterbitkan
     */
    public Invoice(Transaksi transaksi, String id, String tanggal) {
        this.transaksi = transaksi;
        this.pembayaran = transaksi.getPembayaran();
        this.id = id;
        this.tanggal = tanggal;
        this.total = transaksi.getTotal();
    }

    public String getId() {
        return id;
    }

    public Transaksi getTransaksi() {
        return transaksi;
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    public String getTanggal() {
        return tanggal;
    }

    public int getTotal() {
        return total;
    }

    /**
     * Teks invoice siap cetak/tampil (format struk).
     *
     * @return teks invoice lengkap
     */
    public String teksInvoice() {
        StringBuilder sb = new StringBuilder();
        String garis = "========================================";
        sb.append(garis).append("\n");
        sb.append("              dezkop!              \n");
        sb.append("   COLD BREW ARABIKA GAYO - BANDA ACEH\n");
        sb.append(garis).append("\n");
        sb.append("INVOICE   : ").append(id).append("\n");
        sb.append("TANGGAL   : ").append(tanggal).append("\n");
        sb.append("PELANGGAN : ").append(transaksi.getAkun().getNama())
                .append(" (").append(transaksi.getAkun().getUsername()).append(")\n");
        sb.append("TRANSAKSI : ").append(transaksi.getId()).append("\n");
        sb.append("PEMBAYARAN: ").append(pembayaran.getNamaMetode())
                .append(" - ").append(pembayaran.getDetail()).append("\n");
        sb.append(garis).append("\n");
        java.util.Map<Barang, Integer> unik = new java.util.LinkedHashMap<>();
        for (Barang b : transaksi.getBarang()) {
            unik.put(b, unik.getOrDefault(b, 0) + 1);
        }
        for (java.util.Map.Entry<Barang, Integer> e : unik.entrySet()) {
            Barang b = e.getKey();
            int qty = e.getValue();
            sb.append(String.format("%-28s %2dx Rp%,d%n", b.getNama(), qty,
                    b.getHarga() * qty).replace(',', '.'));
        }
        sb.append(garis).append("\n");
        sb.append(String.format("TOTAL     : Rp%,d%n", total).replace(',', '.'));
        sb.append("STATUS    : LUNAS (DITERIMA ADMIN)\n");
        sb.append(garis).append("\n");
        sb.append("      Terima kasih sudah ngopi di dezkop!\n");
        sb.append("        dezkop! - dez kopi, diseduh 18 jam\n");
        return sb.toString();
    }

    @Override
    public String ringkasan() {
        return id + " | " + transaksi.getId() + " | " + tanggal + " | Rp"
                + String.format("%,d", total).replace(',', '.');
    }

    @Override
    public String toString() {
        return ringkasan();
    }

    /**
     * Serialisasi ke satu baris CSV: {@code id|transaksiId|tanggal|total|metode}.
     *
     * @return baris CSV invoice ini
     */
    public String toCsv() {
        return DataStore.amankan(id) + "|" + DataStore.amankan(transaksi.getId()) + "|"
                + DataStore.amankan(tanggal) + "|" + total + "|"
                + DataStore.amankan(pembayaran.getNamaMetode());
    }
}
