package dezkop;

import java.util.ArrayList;

/**
 * Akun Customer (pelanggan) dezkop!.
 *
 * <p>Sesuai class diagram UAS: {@code keranjang : Keranjang} dan
 * {@code invoiceSelesai : ArrayList<Invoice>} — invoice masuk ke daftar ini
 * setelah transaksi diterima admin (langkah 7 alur aplikasi).</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class Customer extends Akun {

    /** Keranjang belanja milik pelanggan ini. */
    private Keranjang keranjang;

    /** Invoice dari transaksi yang sudah diterima admin. */
    private ArrayList<Invoice> invoiceSelesai;

    /**
     * Membuat akun pelanggan baru.
     *
     * @param id       ID unik akun
     * @param username username login
     * @param password password login
     * @param nama     nama tampilan
     */
    public Customer(String id, String username, String password, String nama) {
        super(id, username, password, nama);
        this.keranjang = new Keranjang();
        this.invoiceSelesai = new ArrayList<>();
    }

    public Keranjang getKeranjang() {
        return keranjang;
    }

    public void setKeranjang(Keranjang keranjang) {
        this.keranjang = keranjang;
    }

    public ArrayList<Invoice> getInvoiceSelesai() {
        return invoiceSelesai;
    }

    public void setInvoiceSelesai(ArrayList<Invoice> invoiceSelesai) {
        this.invoiceSelesai = invoiceSelesai;
    }

    /**
     * Menambahkan invoice ke daftar invoice selesai.
     *
     * @param invoice invoice yang transaksinya sudah diterima admin
     */
    public void tambahInvoiceSelesai(Invoice invoice) {
        invoiceSelesai.add(invoice);
    }

    @Override
    public String getPeran() {
        return "PELANGGAN";
    }
}
