package dezkop;

import java.util.Objects;

/**
 * Barang yang dijual di dezkop! — satu produk di katalog.
 *
 * <p>Sesuai class diagram UAS, box Barang hanya berisi nama (tanpa atribut
 * bawaan), jadi atribut ditentukan sendiri: ID, nama, harga, stok, deskripsi,
 * dan spec-ticket (proses seduh, biji, gula, ukuran) ala referensi Twoway,
 * plus nama file gambar dan kategori untuk filter rasa.</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class Barang implements Ringkasan {

    /** ID unik barang, contoh: "DK-01". */
    private String id;

    /** Nama barang, contoh: "Cold Brew Original Black 330ml". */
    private String nama;

    /** Harga satuan dalam Rupiah. */
    private int harga;

    /** Jumlah stok yang tersedia. */
    private int stok;

    /** Deskripsi singkat barang. */
    private String deskripsi;

    /** Spec-ticket: proses seduh, contoh: "COLD BREW 18 JAM". */
    private String proses;

    /** Spec-ticket: biji kopi, contoh: "ARABIKA GAYO". */
    private String biji;

    /** Spec-ticket: kadar gula, contoh: "GULA 0G" atau "GULA AREN". */
    private String gula;

    /** Spec-ticket: ukuran kemasan, contoh: "330ML" atau "1L". */
    private String ukuran;

    /** Nama file gambar di folder assets/, contoh: "can-original-black.png". */
    private String gambar;

    /** Kategori untuk filter rasa: ORIGINAL BLACK / GULA AREN / VANILLA / PAKET. */
    private String kategori;

    /**
     * Membuat barang baru.
     *
     * @param id        ID unik barang
     * @param nama      nama barang
     * @param harga     harga satuan (Rupiah)
     * @param stok      stok awal
     * @param deskripsi deskripsi singkat
     * @param proses    spec proses seduh
     * @param biji      spec biji kopi
     * @param gula      spec kadar gula
     * @param ukuran    spec ukuran kemasan
     * @param gambar    nama file gambar di assets/
     * @param kategori  kategori rasa
     */
    public Barang(String id, String nama, int harga, int stok, String deskripsi,
                  String proses, String biji, String gula, String ukuran,
                  String gambar, String kategori) {
        this.id = id;
        this.nama = nama;
        this.harga = harga;
        this.stok = stok;
        this.deskripsi = deskripsi;
        this.proses = proses;
        this.biji = biji;
        this.gula = gula;
        this.ukuran = ukuran;
        this.gambar = gambar;
        this.kategori = kategori;
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public int getHarga() {
        return harga;
    }

    public void setHarga(int harga) {
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getProses() {
        return proses;
    }

    public void setProses(String proses) {
        this.proses = proses;
    }

    public String getBiji() {
        return biji;
    }

    public void setBiji(String biji) {
        this.biji = biji;
    }

    public String getGula() {
        return gula;
    }

    public void setGula(String gula) {
        this.gula = gula;
    }

    public String getUkuran() {
        return ukuran;
    }

    public void setUkuran(String ukuran) {
        this.ukuran = ukuran;
    }

    public String getGambar() {
        return gambar;
    }

    public void setGambar(String gambar) {
        this.gambar = gambar;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    /**
     * Mengurangi stok sebanyak jumlah yang dibeli.
     *
     * @param jumlah jumlah yang dikurangi
     * @throws StokTidakCukupException jika stok kurang dari jumlah
     */
    public void kurangiStok(int jumlah) throws StokTidakCukupException {
        if (jumlah > stok) {
            throw new StokTidakCukupException(
                    "Stok " + nama + " tinggal " + stok + ", diminta " + jumlah + ".");
        }
        stok -= jumlah;
    }

    /**
     * Menambah stok (dipakai saat transaksi ditolak admin).
     *
     * @param jumlah jumlah yang ditambah
     */
    public void tambahStok(int jumlah) {
        stok += jumlah;
    }

    /** Apakah barang masih tersedia. */
    public boolean tersedia() {
        return stok > 0;
    }

    /**
     * Teks spec-ticket ala Twoway, satu baris per spek.
     *
     * @return teks spek barang
     */
    public String teksSpeks() {
        return "PROSES  " + proses + "\n"
                + "BIJI    " + biji + "\n"
                + "GULA    " + gula + "\n"
                + "UKURAN  " + ukuran + "\n"
                + "STOK    " + stok + " KALENG";
    }

    @Override
    public String ringkasan() {
        return id + " | " + nama + " | Rp" + String.format("%,d", harga).replace(',', '.')
                + " | stok " + stok;
    }

    @Override
    public String toString() {
        return ringkasan();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Barang)) {
            return false;
        }
        return Objects.equals(id, ((Barang) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Serialisasi ke satu baris CSV (pemisah "|").
     *
     * @return baris CSV barang ini
     */
    public String toCsv() {
        return DataStore.amankan(id) + "|" + DataStore.amankan(nama) + "|"
                + harga + "|" + stok + "|" + DataStore.amankan(deskripsi) + "|"
                + DataStore.amankan(proses) + "|" + DataStore.amankan(biji) + "|"
                + DataStore.amankan(gula) + "|" + DataStore.amankan(ukuran) + "|"
                + DataStore.amankan(gambar) + "|" + DataStore.amankan(kategori);
    }

    /**
     * Membuat barang dari satu baris CSV.
     *
     * @param baris baris CSV hasil {@link #toCsv()}
     * @return barang hasil parsing
     * @throws IllegalArgumentException jika format baris tidak valid
     */
    public static Barang fromCsv(String baris) {
        String[] p = baris.split("\\|", -1);
        if (p.length < 11) {
            throw new IllegalArgumentException("Baris barang tidak valid: " + baris);
        }
        return new Barang(p[0], p[1], Integer.parseInt(p[2]),
                Integer.parseInt(p[3]), p[4], p[5], p[6], p[7], p[8], p[9], p[10]);
    }
}
