package dezkop;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * Transaksi — satu pesanan pelanggan dari checkout.
 *
 * <p>Sesuai class diagram UAS: {@code akun : Customer} dan
 * {@code barang : ArrayList<Barang>}. Ditambah ID, tanggal, status
 * (MENUNGGU / DITERIMA / DITOLAK), dan metode {@link Pembayaran} yang
 * dipilih saat checkout (langkah 4–5 alur aplikasi).</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class Transaksi implements Ringkasan {

    /** ID unik transaksi, contoh: "TRX-20261130-001". */
    private String id;

    /** Pelanggan yang membuat transaksi ini. */
    private Customer akun;

    /** Barang yang dibeli (salinan ganda = jumlah lebih dari satu). */
    private ArrayList<Barang> barang;

    /** Waktu checkout, format "yyyy-MM-dd HH:mm". */
    private String tanggal;

    /** Status: MENUNGGU, DITERIMA, atau DITOLAK. */
    private String status;

    /** Metode pembayaran yang dipilih pelanggan. */
    private Pembayaran pembayaran;

    /** Total harga transaksi (Rupiah), dihitung saat dibuat. */
    private int total;

    /** Penghitung agar ID unik walau dibuat dalam detik yang sama. */
    private static int penghitung = 0;

    /**
     * Membuat transaksi baru berstatus MENUNGGU.
     *
     * @param akun       pelanggan pembeli
     * @param barang     barang yang dibeli
     * @param pembayaran metode pembayaran yang dipilih
     */
    public Transaksi(Customer akun, ArrayList<Barang> barang, Pembayaran pembayaran) {
        this(akun, barang, pembayaran,
                "TRX-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))
                        + "-" + String.format("%03d", ++penghitung),
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                "MENUNGGU");
    }

    /**
     * Membuat transaksi dari data yang sudah ada (untuk load dari file).
     *
     * @param akun       pelanggan pembeli
     * @param barang     barang yang dibeli
     * @param pembayaran metode pembayaran yang dipilih
     * @param id         ID transaksi
     * @param tanggal    waktu transaksi
     * @param status     status transaksi
     */
    public Transaksi(Customer akun, ArrayList<Barang> barang, Pembayaran pembayaran,
                     String id, String tanggal, String status) {
        this.akun = akun;
        this.barang = barang;
        this.pembayaran = pembayaran;
        this.id = id;
        this.tanggal = tanggal;
        this.status = status;
        int jumlah = 0;
        for (Barang b : barang) {
            jumlah += b.getHarga();
        }
        this.total = jumlah;
    }

    public String getId() {
        return id;
    }

    public Customer getAkun() {
        return akun;
    }

    public ArrayList<Barang> getBarang() {
        return barang;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    public void setPembayaran(Pembayaran pembayaran) {
        this.pembayaran = pembayaran;
    }

    public int getTotal() {
        return total;
    }

    /** Jumlah total unit barang di transaksi ini. */
    public int getJumlahItem() {
        return barang.size();
    }

    @Override
    public String ringkasan() {
        return id + " | " + akun.getUsername() + " | " + tanggal + " | "
                + status + " | Rp" + String.format("%,d", total).replace(',', '.');
    }

    @Override
    public String toString() {
        return ringkasan();
    }

    /**
     * Serialisasi ke satu baris CSV.
     * Format: {@code id|username|tanggal|status|total|metode|detailBayar|idBarang:qty;...}
     *
     * @return baris CSV transaksi ini
     */
    public String toCsv() {
        StringBuilder items = new StringBuilder();
        java.util.Map<Barang, Integer> unik = new java.util.LinkedHashMap<>();
        for (Barang b : barang) {
            unik.put(b, unik.getOrDefault(b, 0) + 1);
        }
        for (java.util.Map.Entry<Barang, Integer> e : unik.entrySet()) {
            if (items.length() > 0) {
                items.append(";");
            }
            items.append(e.getKey().getId()).append(":").append(e.getValue());
        }
        return DataStore.amankan(id) + "|" + DataStore.amankan(akun.getUsername()) + "|"
                + DataStore.amankan(tanggal) + "|" + DataStore.amankan(status) + "|"
                + total + "|" + DataStore.amankan(pembayaran.getNamaMetode()) + "|"
                + DataStore.amankan(pembayaran.getDetail()) + "|"
                + DataStore.amankan(items.toString());
    }
}
