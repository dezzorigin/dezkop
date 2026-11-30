package dezkop;

import java.util.ArrayList;

/**
 * Driver untuk akun Customer — mengendalikan alur belanja pelanggan.
 *
 * <p>Sesuai class diagram UAS: {@code akun : Customer},
 * {@code transaksi : Transaksi} (transaksi aktif/terakhir pelanggan), dan
 * {@code barang : ListBarang} (katalog yang dilihat pelanggan).</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class CustomerDriver extends Driver {

    /** Akun pelanggan yang sedang login. */
    private Customer akunCustomer;

    /** Transaksi aktif/terakhir pelanggan ini. */
    private Transaksi transaksi;

    /** Katalog barang yang dilihat pelanggan. */
    private ListBarang barang;

    /**
     * Membuat driver pelanggan.
     *
     * @param akun   akun pelanggan yang sedang login
     * @param barang katalog barang toko
     */
    public CustomerDriver(Customer akun, ListBarang barang) {
        super(akun);
        this.akunCustomer = akun;
        this.barang = barang;
    }

    public Customer getAkunCustomer() {
        return akunCustomer;
    }

    public Transaksi getTransaksi() {
        return transaksi;
    }

    public ListBarang getBarang() {
        return barang;
    }

    /**
     * Menambah barang ke keranjang pelanggan.
     *
     * @param barang barang yang dibeli
     * @param jumlah jumlah yang dibeli
     * @throws StokTidakCukupException jika jumlah melebihi stok
     */
    public void tambahKeKeranjang(Barang barang, int jumlah)
            throws StokTidakCukupException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        int sudahDiKeranjang = akunCustomer.getKeranjang().getJumlah(barang);
        if (sudahDiKeranjang + jumlah > barang.getStok()) {
            throw new StokTidakCukupException(
                    "Stok " + barang.getNama() + " tinggal " + barang.getStok()
                    + ", sudah ada " + sudahDiKeranjang + " di keranjang.");
        }
        akunCustomer.getKeranjang().tambah(barang, jumlah);
    }

    /**
     * Checkout: membuat transaksi dari isi keranjang, mengurangi stok,
     * menyimpan transaksi ke file, lalu mengosongkan keranjang.
     *
     * @param pembayaran metode pembayaran yang dipilih pelanggan
     * @return transaksi yang baru dibuat (status MENUNGGU)
     * @throws StokTidakCukupException jika ada barang yang stoknya kurang
     * @throws IllegalStateException    jika keranjang kosong
     */
    public Transaksi checkout(Pembayaran pembayaran)
            throws StokTidakCukupException {
        Keranjang keranjang = akunCustomer.getKeranjang();
        if (keranjang.isKosong()) {
            throw new IllegalStateException("Keranjang masih kosong.");
        }
        for (Barang item : keranjang.getBarang()) {
            Barang katalog = barang.cariById(item.getId());
            if (katalog == null || katalog.getStok() < 1) {
                throw new StokTidakCukupException(
                        "Stok " + item.getNama() + " tidak mencukupi.");
            }
        }
        // Kurangi stok satu per satu (setiap salinan di keranjang = 1 unit).
        for (Barang item : keranjang.getBarang()) {
            barang.cariById(item.getId()).kurangiStok(1);
        }
        transaksi = new Transaksi(akunCustomer,
                new ArrayList<>(keranjang.getBarang()), pembayaran);
        ArrayList<Transaksi> semua = DataStore.muatTransaksi(
                barang.getBarang(), DataStore.muatAkun());
        semua.add(transaksi);
        DataStore.simpanTransaksi(semua);
        DataStore.simpanBarang(barang.getBarang());
        keranjang.kosongkan();
        return transaksi;
    }

    /**
     * Riwayat transaksi pelanggan ini (diambil dari file).
     *
     * @return daftar transaksi milik pelanggan ini
     */
    public ArrayList<Transaksi> getRiwayat() {
        ArrayList<Transaksi> semua = DataStore.muatTransaksi(
                barang.getBarang(), DataStore.muatAkun());
        ArrayList<Transaksi> milikku = new ArrayList<>();
        for (Transaksi t : semua) {
            if (t.getAkun().getUsername().equals(akunCustomer.getUsername())) {
                milikku.add(t);
            }
        }
        return milikku;
    }

    /** Memuat ulang katalog dari file. */
    public void muatUlangKatalog() {
        barang = new ListBarang(DataStore.muatBarang());
    }

    @Override
    public void jalankan() {
        dezkop.ui.CustomerFrame frame = new dezkop.ui.CustomerFrame(this);
        frame.setVisible(true);
    }
}
