package dezkop;

import java.util.ArrayList;

/**
 * Driver untuk akun Admin — mengendalikan semua urusan admin.
 *
 * <p>Sesuai class diagram UAS: {@code akun : Admin},
 * {@code listBarang : ListBarang}, dan
 * {@code listTransaksi : ArrayList<Transaksi>}.</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class AdminDriver extends Driver {

    /** Akun admin yang sedang login. */
    private Admin akunAdmin;

    /** Daftar barang yang dijual di toko. */
    private ListBarang listBarang;

    /** Daftar semua transaksi pelanggan. */
    private ArrayList<Transaksi> listTransaksi;

    /**
     * Membuat driver admin.
     *
     * @param akun         akun admin yang sedang login
     * @param listBarang   daftar barang toko
     * @param listTransaksi daftar transaksi pelanggan
     */
    public AdminDriver(Admin akun, ListBarang listBarang,
                       ArrayList<Transaksi> listTransaksi) {
        super(akun);
        this.akunAdmin = akun;
        this.listBarang = listBarang;
        this.listTransaksi = listTransaksi;
    }

    public Admin getAkunAdmin() {
        return akunAdmin;
    }

    public ListBarang getListBarang() {
        return listBarang;
    }

    public ArrayList<Transaksi> getListTransaksi() {
        return listTransaksi;
    }

    /**
     * Menambah barang baru ke katalog, lalu menyimpan ke file.
     *
     * @param barang barang baru
     */
    public void tambahBarang(Barang barang) {
        listBarang.tambah(barang);
        DataStore.simpanBarang(listBarang.getBarang());
    }

    /**
     * Menghapus barang dari katalog berdasarkan ID, lalu menyimpan ke file.
     *
     * @param idBarang ID barang yang dihapus
     * @throws DataTidakDitemukanException jika ID tidak ada di katalog
     */
    public void hapusBarang(String idBarang) throws DataTidakDitemukanException {
        Barang barang = listBarang.cariById(idBarang);
        if (barang == null) {
            throw new DataTidakDitemukanException(
                    "Barang dengan ID " + idBarang + " tidak ditemukan.");
        }
        listBarang.hapus(barang);
        DataStore.simpanBarang(listBarang.getBarang());
    }

    /**
     * Mengubah data barang yang sudah ada, lalu menyimpan ke file.
     *
     * @param barang barang yang sudah diubah (dicari berdasarkan ID-nya)
     * @throws DataTidakDitemukanException jika ID tidak ada di katalog
     */
    public void ubahBarang(Barang barang) throws DataTidakDitemukanException {
        Barang lama = listBarang.cariById(barang.getId());
        if (lama == null) {
            throw new DataTidakDitemukanException(
                    "Barang dengan ID " + barang.getId() + " tidak ditemukan.");
        }
        lama.setNama(barang.getNama());
        lama.setHarga(barang.getHarga());
        lama.setStok(barang.getStok());
        lama.setDeskripsi(barang.getDeskripsi());
        lama.setProses(barang.getProses());
        lama.setBiji(barang.getBiji());
        lama.setGula(barang.getGula());
        lama.setUkuran(barang.getUkuran());
        lama.setGambar(barang.getGambar());
        lama.setKategori(barang.getKategori());
        DataStore.simpanBarang(listBarang.getBarang());
    }

    /**
     * Menerima transaksi pelanggan: status menjadi DITERIMA dan sebuah
     * {@link Invoice} dibuat lalu disimpan. Invoice juga dimasukkan ke
     * daftar invoiceSelesai milik pelanggan (langkah 7 alur aplikasi).
     *
     * @param transaksi transaksi yang diterima
     * @return invoice yang dibuat untuk transaksi ini
     */
    public Invoice terimaTransaksi(Transaksi transaksi) {
        transaksi.setStatus("DITERIMA");
        Invoice invoice = new Invoice(transaksi);
        transaksi.getAkun().tambahInvoiceSelesai(invoice);
        DataStore.simpanTransaksi(listTransaksi);
        ArrayList<Invoice> semuaInvoice = DataStore.muatInvoice(listTransaksi);
        semuaInvoice.add(invoice);
        DataStore.simpanInvoice(semuaInvoice);
        return invoice;
    }

    /**
     * Menolak transaksi pelanggan: status menjadi DITOLAK dan stok barang
     * dikembalikan ke katalog.
     *
     * @param transaksi transaksi yang ditolak
     */
    public void tolakTransaksi(Transaksi transaksi) {
        transaksi.setStatus("DITOLAK");
        for (Barang barang : transaksi.getBarang()) {
            Barang katalog = listBarang.cariById(barang.getId());
            if (katalog != null) {
                katalog.tambahStok(1);
            }
        }
        DataStore.simpanTransaksi(listTransaksi);
        DataStore.simpanBarang(listBarang.getBarang());
    }

    /** Memuat ulang data barang dan transaksi dari file. */
    public void muatUlang() {
        listBarang = new ListBarang(DataStore.muatBarang());
        listTransaksi = DataStore.muatTransaksi(
                listBarang.getBarang(), DataStore.muatAkun());
    }

    @Override
    public void jalankan() {
        dezkop.ui.AdminFrame frame = new dezkop.ui.AdminFrame(this);
        frame.setVisible(true);
    }
}
