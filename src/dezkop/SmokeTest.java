package dezkop;

import java.io.File;
import java.util.ArrayList;

/**
 * SmokeTest — uji logika non-GUI dezkop! (login, keranjang, checkout,
 * terima/tolak transaksi, invoice, CRUD admin, exception).
 *
 * <p>Dijalankan dengan: {@code java -cp out dezkop.SmokeTest}.
 * Menggunakan folder data terpisah ({@code data-test}) agar tidak
 * mengotori data asli toko. Keluar dengan kode 0 jika semua tes lulus,
 * 1 jika ada yang gagal.</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class SmokeTest {

    private static int lulus = 0;
    private static int gagal = 0;

    private static void cek(String nama, boolean kondisi) {
        if (kondisi) {
            lulus++;
            System.out.println("[LULUS] " + nama);
        } else {
            gagal++;
            System.out.println("[GAGAL] " + nama);
        }
    }

    private static void cekLempar(String nama, Class<?> jenis, Runnable aksi) {
        try {
            aksi.run();
            cek(nama + " (seharusnya melempar " + jenis.getSimpleName() + ")", false);
        } catch (RuntimeException e) {
            if (jenis.isInstance(e.getCause() != null ? e.getCause() : e)) {
                cek(nama, true);
            } else {
                cek(nama + " (lempar " + e.getClass().getSimpleName() + ")", false);
            }
        } catch (Exception e) {
            cek(nama + " (lempar " + e.getClass().getSimpleName() + ")", false);
        }
    }

    /**
     * Titik masuk smoke test.
     *
     * @param args argumen baris perintah (tidak dipakai)
     */
    public static void main(String[] args) {
        System.setProperty("dezkop.data.dir", "data-test");
        hapusFolder(new File("data-test"));
        DataStore.inisialisasi();

        // --- 1. Login -------------------------------------------------------
        try {
            Akun admin = DataStore.login("admin", "admin123");
            cek("Login admin berhasil", admin instanceof Admin);
        } catch (LoginGagalException e) {
            cek("Login admin berhasil", false);
        }
        try {
            Akun pelanggan = DataStore.login("pelanggan", "pelanggan123");
            cek("Login pelanggan berhasil", pelanggan instanceof Customer);
        } catch (LoginGagalException e) {
            cek("Login pelanggan berhasil", false);
        }
        cekLempar("Login password salah ditolak", LoginGagalException.class, () -> {
            try {
                DataStore.login("admin", "salah");
            } catch (LoginGagalException e) {
                throw new RuntimeException(e);
            }
        });
        cekLempar("Login username tidak ada ditolak", LoginGagalException.class, () -> {
            try {
                DataStore.login("tidakada", "x");
            } catch (LoginGagalException e) {
                throw new RuntimeException(e);
            }
        });

        // --- 2. Katalog -----------------------------------------------------
        ArrayList<Barang> katalog = DataStore.muatBarang();
        cek("Katalog berisi 8 barang", katalog.size() == 8);
        ListBarang listBarang = new ListBarang(katalog);
        Barang dk01 = listBarang.cariById("DK-01");
        cek("Barang DK-01 ditemukan, harga Rp28.000",
                dk01 != null && dk01.getHarga() == 28000);
        cek("Stok awal DK-01 = 48", dk01 != null && dk01.getStok() == 48);

        // --- 3. Keranjang + checkout ---------------------------------------
        Customer customer;
        try {
            customer = (Customer) DataStore.login("pelanggan", "pelanggan123");
        } catch (LoginGagalException e) {
            System.out.println("[GAGAL] Login pelanggan untuk checkout: " + e.getMessage());
            rangkum();
            return;
        }
        CustomerDriver driver = new CustomerDriver(customer, listBarang);
        try {
            driver.tambahKeKeranjang(dk01, 2);
            cek("Tambah 2x DK-01 ke keranjang",
                    customer.getKeranjang().getJumlah(dk01) == 2
                    && customer.getKeranjang().getTotalHarga() == 56000);
        } catch (StokTidakCukupException e) {
            cek("Tambah 2x DK-01 ke keranjang", false);
        }
        cekLempar("Tambah melebihi stok ditolak", StokTidakCukupException.class, () -> {
            try {
                driver.tambahKeKeranjang(dk01, 100);
            } catch (StokTidakCukupException e) {
                throw new RuntimeException(e);
            }
        });

        Transaksi trx = null;
        try {
            trx = driver.checkout(new QRIS("PAY-TEST-1", "QRIS-DEZKOP-001"));
            cek("Checkout QRIS berhasil, status MENUNGGU",
                    trx != null && trx.getStatus().equals("MENUNGGU"));
            cek("Total transaksi Rp56.000", trx != null && trx.getTotal() == 56000);
            cek("Stok DK-01 berkurang jadi 46", dk01.getStok() == 46);
            cek("Keranjang kosong setelah checkout", customer.getKeranjang().isKosong());
        } catch (Exception e) {
            cek("Checkout QRIS berhasil", false);
            System.out.println("  -> " + e);
        }

        // --- 4. Admin terima transaksi -> invoice --------------------------
        try {
            Admin admin = (Admin) DataStore.login("admin", "admin123");
            ArrayList<Transaksi> semuaTrx =
                    DataStore.muatTransaksi(DataStore.muatBarang(), DataStore.muatAkun());
            AdminDriver adminDriver = new AdminDriver(admin,
                    new ListBarang(DataStore.muatBarang()), semuaTrx);
            Transaksi untukDiterima = null;
            for (Transaksi t : semuaTrx) {
                if (trx != null && t.getId().equals(trx.getId())) {
                    untukDiterima = t;
                    break;
                }
            }
            cek("Transaksi tersimpan dan bisa dimuat admin", untukDiterima != null);
            if (untukDiterima != null) {
                Invoice inv = adminDriver.terimaTransaksi(untukDiterima);
                cek("Admin terima transaksi, status DITERIMA",
                        untukDiterima.getStatus().equals("DITERIMA"));
                cek("Invoice dibuat untuk transaksi", inv != null
                        && inv.getTransaksi().getId().equals(untukDiterima.getId()));
                cek("Teks invoice memuat brand dan total",
                        inv != null && inv.teksInvoice().contains("dezkop!")
                        && inv.teksInvoice().contains("56.000"));
                ArrayList<Invoice> tersimpan =
                        DataStore.muatInvoice(DataStore.muatTransaksi(
                                DataStore.muatBarang(), DataStore.muatAkun()));
                cek("Invoice tersimpan di file", tersimpan.size() == 1);
                // Invoice dicatat atas nama pelanggan yang checkout
                // (objek Customer hasil load file — sumber kebenaran adalah file).
                cek("Invoice tercatat atas nama pelanggan",
                        tersimpan.size() == 1
                        && tersimpan.get(0).getTransaksi().getAkun()
                                .getUsername().equals("pelanggan"));
            }
        } catch (Exception e) {
            cek("Admin terima transaksi", false);
            System.out.println("  -> " + e);
            e.printStackTrace(System.out);
        }

        // --- 5. Tolak transaksi mengembalikan stok --------------------------
        try {
            Barang dk02 = listBarang.cariById("DK-02");
            int stokAwal = dk02.getStok();
            driver.tambahKeKeranjang(dk02, 1);
            Transaksi trx2 = driver.checkout(new COD("PAY-TEST-2", "Jl. Merdeka No. 1"));
            cek("Checkout COD berhasil", trx2 != null && trx2.getStatus().equals("MENUNGGU"));
            cek("Stok DK-02 berkurang 1", dk02.getStok() == stokAwal - 1);
            Admin admin = (Admin) DataStore.login("admin", "admin123");
            ArrayList<Transaksi> semuaTrx =
                    DataStore.muatTransaksi(DataStore.muatBarang(), DataStore.muatAkun());
            AdminDriver adminDriver = new AdminDriver(admin,
                    new ListBarang(DataStore.muatBarang()), semuaTrx);
            Transaksi target = null;
            for (Transaksi t : semuaTrx) {
                if (t.getId().equals(trx2.getId())) {
                    target = t;
                }
            }
            adminDriver.tolakTransaksi(target);
            Barang dk02Baru = new ListBarang(DataStore.muatBarang()).cariById("DK-02");
            cek("Tolak transaksi mengembalikan stok", dk02Baru.getStok() == stokAwal);
        } catch (Exception e) {
            cek("Tolak transaksi mengembalikan stok", false);
            System.out.println("  -> " + e);
        }

        // --- 6. Polymorphism pembayaran -------------------------------------
        Pembayaran qris = new QRIS("PAY-X", "QRIS-DEZKOP-001");
        Pembayaran bank = new Bank("PAY-Y", "BCA", "1234567890");
        Pembayaran cod = new COD("PAY-Z", "Jl. Merdeka No. 1");
        cek("Polymorphism: 3 metode bayar() berhasil",
                qris.bayar(10000) && bank.bayar(10000) && cod.bayar(10000));
        cek("Nama metode berbeda-beda",
                qris.getNamaMetode().equals("QRIS")
                && bank.getNamaMetode().equals("TRANSFER BANK")
                && cod.getNamaMetode().equals("COD"));

        // --- 7. Interface Ringkasan + CRUD admin ----------------------------
        cek("Ringkasan Barang/Transaksi/Invoice tersedia",
                dk01.ringkasan().contains("DK-01")
                && trx != null && trx.ringkasan().contains("TRX-"));
        try {
            Admin admin = (Admin) DataStore.login("admin", "admin123");
            AdminDriver adminDriver = new AdminDriver(admin,
                    new ListBarang(DataStore.muatBarang()),
                    DataStore.muatTransaksi(DataStore.muatBarang(), DataStore.muatAkun()));
            Barang baru = new Barang("DK-09", "Cold Brew Test 330ml", 10000, 5,
                    "Barang tes.", "COLD BREW 18 JAM", "ARABIKA GAYO", "GULA 0G",
                    "330ML", "can-original-black.png", "ORIGINAL BLACK");
            adminDriver.tambahBarang(baru);
            cek("Admin tambah barang tersimpan",
                    new ListBarang(DataStore.muatBarang()).cariById("DK-09") != null);
            baru.setHarga(12000);
            adminDriver.ubahBarang(baru);
            cek("Admin ubah harga barang tersimpan",
                    new ListBarang(DataStore.muatBarang()).cariById("DK-09").getHarga() == 12000);
            adminDriver.hapusBarang("DK-09");
            cek("Admin hapus barang tersimpan",
                    new ListBarang(DataStore.muatBarang()).cariById("DK-09") == null);
        } catch (Exception e) {
            cek("CRUD admin", false);
            System.out.println("  -> " + e);
        }

        // --- 8. Semua 14 class diagram ada ---------------------------------
        String[] kelasDiagram = {
            "dezkop.Main", "dezkop.Akun", "dezkop.Driver", "dezkop.Admin",
            "dezkop.Customer", "dezkop.AdminDriver", "dezkop.CustomerDriver",
            "dezkop.Keranjang", "dezkop.Transaksi", "dezkop.Invoice",
            "dezkop.ListBarang", "dezkop.Barang", "dezkop.Pembayaran",
            "dezkop.QRIS", "dezkop.Bank", "dezkop.COD"
        };
        boolean semuaAda = true;
        for (String nama : kelasDiagram) {
            try {
                Class.forName(nama);
            } catch (ClassNotFoundException e) {
                semuaAda = false;
                System.out.println("  class hilang: " + nama);
            }
        }
        cek("Semua 16 class dari class diagram ada", semuaAda);

        rangkum();
    }

    private static void rangkum() {
        System.out.println("----------------------------------------");
        System.out.println("SMOKE TEST: " + lulus + " lulus, " + gagal + " gagal");
        System.out.println(gagal == 0 ? "SEMUA TES LULUS" : "ADA TES GAGAL");
        System.exit(gagal == 0 ? 0 : 1);
    }

    private static void hapusFolder(File folder) {
        if (!folder.exists()) {
            return;
        }
        File[] isi = folder.listFiles();
        if (isi != null) {
            for (File f : isi) {
                if (f.isDirectory()) {
                    hapusFolder(f);
                } else {
                    f.delete();
                }
            }
        }
        folder.delete();
    }
}
