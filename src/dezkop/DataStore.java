package dezkop;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

/**
 * DataStore — penyimpanan data dezkop! berbasis file CSV sederhana.
 *
 * <p>Semua data tersimpan di folder {@code data/} (relatif terhadap folder
 * kerja saat aplikasi dijalankan): {@code barang.csv}, {@code akun.csv},
 * {@code transaksi.csv}, dan {@code invoice.csv}. Tanpa database server dan
 * tanpa library eksternal — murni JDK — supaya aslab bisa menjalankan
 * aplikasi tanpa install apa-apa. Folder data bisa diubah lewat system
 * property {@code dezkop.data.dir} (dipakai SmokeTest agar tidak
 * mengotori data asli).</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public final class DataStore {

    /** Folder data (bisa diubah via -Ddezkop.data.dir=...). */
    private static final String DIR_DATA =
            System.getProperty("dezkop.data.dir", "data");

    private static final String FILE_BARANG = "barang.csv";
    private static final String FILE_AKUN = "akun.csv";
    private static final String FILE_TRANSAKSI = "transaksi.csv";
    private static final String FILE_INVOICE = "invoice.csv";

    private DataStore() {
        // Utility class — tidak boleh dibuat objeknya.
    }

    /**
     * Membersihkan teks agar aman disimpan di CSV (pemisah "|").
     *
     * @param teks teks mentah
     * @return teks tanpa karakter "|" dan baris baru
     */
    public static String amankan(String teks) {
        if (teks == null) {
            return "";
        }
        return teks.replace("|", "/").replace("\n", " ").replace("\r", " ").trim();
    }

    /** Folder data sebagai objek File. */
    public static File dirData() {
        return new File(DIR_DATA);
    }

    private static File file(String nama) {
        return new File(dirData(), nama);
    }

    /**
     * Menyiapkan folder data dan mengisi data awal (seed) jika file
     * belum ada: 8 barang katalog + 2 akun demo.
     */
    public static void inisialisasi() {
        dirData().mkdirs();
        if (!file(FILE_BARANG).exists()) {
            simpanBarang(barangSeed());
        }
        if (!file(FILE_AKUN).exists()) {
            ArrayList<Akun> akun = new ArrayList<>();
            akun.add(new Admin("ADM-01", "admin", "admin123", "Admin dezkop!"));
            akun.add(new Customer("CST-01", "pelanggan", "pelanggan123", "Pelanggan"));
            simpanAkun(akun);
        }
        try {
            if (!file(FILE_TRANSAKSI).exists()) {
                file(FILE_TRANSAKSI).createNewFile();
            }
            if (!file(FILE_INVOICE).exists()) {
                file(FILE_INVOICE).createNewFile();
            }
        } catch (IOException e) {
            System.err.println("Gagal menyiapkan file transaksi/invoice: " + e.getMessage());
        }
    }

    /** 8 barang katalog awal dezkop! (cold brew kopi Gayo). */
    private static ArrayList<Barang> barangSeed() {
        ArrayList<Barang> daftar = new ArrayList<>();
        daftar.add(new Barang("DK-01", "Cold Brew Original Black 330ml", 28000, 48,
                "Cold brew klasik tanpa gula, bold dan smooth.",
                "COLD BREW 18 JAM", "ARABIKA GAYO", "GULA 0G", "330ML",
                "can-original-black.png", "ORIGINAL BLACK"));
        daftar.add(new Barang("DK-02", "Cold Brew Gula Aren 330ml", 32000, 48,
                "Cold brew manis legit gula aren asli.",
                "COLD BREW 18 JAM", "ARABIKA GAYO", "GULA AREN", "330ML",
                "can-gula-aren.png", "GULA AREN"));
        daftar.add(new Barang("DK-03", "Cold Brew Vanilla 330ml", 32000, 48,
                "Cold brew lembut dengan sentuhan vanilla.",
                "COLD BREW 18 JAM", "ARABIKA GAYO", "VANILLA", "330ML",
                "can-vanilla.png", "VANILLA"));
        daftar.add(new Barang("DK-04", "Cold Brew Original Black 1L", 75000, 24,
                "Botol 1 liter buat stok ngopi seminggu.",
                "COLD BREW 18 JAM", "ARABIKA GAYO", "GULA 0G", "1L",
                "can-original-black.png", "ORIGINAL BLACK"));
        daftar.add(new Barang("DK-05", "Cold Brew Gula Aren 1L", 85000, 24,
                "Botol 1 liter gula aren, hemat buat rame-rame.",
                "COLD BREW 18 JAM", "ARABIKA GAYO", "GULA AREN", "1L",
                "can-gula-aren.png", "GULA AREN"));
        daftar.add(new Barang("DK-06", "Cold Brew Vanilla 1L", 85000, 24,
                "Botol 1 liter vanilla, hemat buat rame-rame.",
                "COLD BREW 18 JAM", "ARABIKA GAYO", "VANILLA", "1L",
                "can-vanilla.png", "VANILLA"));
        daftar.add(new Barang("DK-07", "Variety Pack 12x330ml", 299000, 12,
                "Isi 12 kaleng: 4 Original Black, 4 Gula Aren, 4 Vanilla.",
                "COLD BREW 18 JAM", "ARABIKA GAYO", "MIX 3 RASA", "12 X 330ML",
                "hero.png", "PAKET"));
        daftar.add(new Barang("DK-08", "Paket Ngopi Bareng 6x330ml", 159000, 12,
                "Isi 6 kaleng mix 3 rasa, buat ngopi bareng.",
                "COLD BREW 18 JAM", "ARABIKA GAYO", "MIX 3 RASA", "6 X 330ML",
                "hero.png", "PAKET"));
        return daftar;
    }

    // ------------------------------------------------------------------ BARANG

    /** Memuat katalog barang dari file. */
    public static ArrayList<Barang> muatBarang() {
        ArrayList<Barang> daftar = new ArrayList<>();
        for (String baris : bacaBaris(file(FILE_BARANG))) {
            try {
                daftar.add(Barang.fromCsv(baris));
            } catch (Exception e) {
                System.err.println("Baris barang dilewati: " + baris);
            }
        }
        return daftar;
    }

    /** Menyimpan katalog barang ke file. */
    public static void simpanBarang(ArrayList<Barang> daftar) {
        ArrayList<String> baris = new ArrayList<>();
        for (Barang b : daftar) {
            baris.add(b.toCsv());
        }
        tulisBaris(file(FILE_BARANG), baris);
    }

    /** ID barang baru berikutnya, contoh: "DK-09". */
    public static String idBarangBaru(ArrayList<Barang> daftar) {
        int maks = 0;
        for (Barang b : daftar) {
            try {
                int n = Integer.parseInt(b.getId().replace("DK-", ""));
                maks = Math.max(maks, n);
            } catch (NumberFormatException ignored) {
                // ID bukan format DK-xx, lewati.
            }
        }
        return String.format("DK-%02d", maks + 1);
    }

    // ------------------------------------------------------------------ AKUN

    /** Memuat semua akun dari file. */
    public static ArrayList<Akun> muatAkun() {
        ArrayList<Akun> daftar = new ArrayList<>();
        for (String baris : bacaBaris(file(FILE_AKUN))) {
            String[] p = baris.split("\\|", -1);
            if (p.length < 5) {
                continue;
            }
            if (p[4].equalsIgnoreCase("ADMIN")) {
                daftar.add(new Admin(p[0], p[1], p[2], p[3]));
            } else {
                daftar.add(new Customer(p[0], p[1], p[2], p[3]));
            }
        }
        return daftar;
    }

    /** Menyimpan semua akun ke file. */
    public static void simpanAkun(ArrayList<Akun> daftar) {
        ArrayList<String> baris = new ArrayList<>();
        for (Akun a : daftar) {
            baris.add(a.toCsv());
        }
        tulisBaris(file(FILE_AKUN), baris);
    }

    /**
     * Login: mencari akun berdasarkan username lalu memeriksa password.
     *
     * @param username username yang dimasukkan
     * @param password password yang dimasukkan
     * @return akun yang berhasil login
     * @throws LoginGagalException jika username tidak ada atau password salah
     */
    public static Akun login(String username, String password)
            throws LoginGagalException {
        for (Akun a : muatAkun()) {
            if (a.getUsername().equals(username)) {
                if (a.cocokPassword(password)) {
                    return a;
                }
                throw new LoginGagalException("Password salah untuk " + username + ".");
            }
        }
        throw new LoginGagalException("Username " + username + " tidak ditemukan.");
    }

    // ------------------------------------------------------------------ TRANSAKSI

    /** Memuat semua transaksi dari file. */
    public static ArrayList<Transaksi> muatTransaksi(
            ArrayList<Barang> semuaBarang, ArrayList<Akun> semuaAkun) {
        ArrayList<Transaksi> daftar = new ArrayList<>();
        for (String baris : bacaBaris(file(FILE_TRANSAKSI))) {
            try {
                String[] p = baris.split("\\|", -1);
                if (p.length < 8) {
                    continue;
                }
                Customer customer = cariCustomer(semuaAkun, p[1]);
                if (customer == null) {
                    continue;
                }
                ArrayList<Barang> items = new ArrayList<>();
                if (!p[7].isEmpty()) {
                    for (String pasangan : p[7].split(";")) {
                        String[] kv = pasangan.split(":", -1);
                        if (kv.length < 2) {
                            continue;
                        }
                        Barang katalog = cariBarang(semuaBarang, kv[0]);
                        if (katalog == null) {
                            continue;
                        }
                        int qty = Integer.parseInt(kv[1]);
                        for (int i = 0; i < qty; i++) {
                            items.add(katalog);
                        }
                    }
                }
                Pembayaran bayar = Pembayaran.fromData(p[5], p[6], "PAY-" + p[0]);
                daftar.add(new Transaksi(customer, items, bayar, p[0], p[2], p[3]));
            } catch (Exception e) {
                System.err.println("Baris transaksi dilewati: " + baris);
            }
        }
        return daftar;
    }

    /** Menyimpan semua transaksi ke file. */
    public static void simpanTransaksi(ArrayList<Transaksi> daftar) {
        ArrayList<String> baris = new ArrayList<>();
        for (Transaksi t : daftar) {
            baris.add(t.toCsv());
        }
        tulisBaris(file(FILE_TRANSAKSI), baris);
    }

    // ------------------------------------------------------------------ INVOICE

    /** Memuat semua invoice dari file. */
    public static ArrayList<Invoice> muatInvoice(ArrayList<Transaksi> semuaTransaksi) {
        ArrayList<Invoice> daftar = new ArrayList<>();
        for (String baris : bacaBaris(file(FILE_INVOICE))) {
            try {
                String[] p = baris.split("\\|", -1);
                if (p.length < 5) {
                    continue;
                }
                Transaksi t = null;
                for (Transaksi x : semuaTransaksi) {
                    if (x.getId().equals(p[1])) {
                        t = x;
                        break;
                    }
                }
                if (t == null) {
                    continue;
                }
                daftar.add(new Invoice(t, p[0], p[2]));
            } catch (Exception e) {
                System.err.println("Baris invoice dilewati: " + baris);
            }
        }
        return daftar;
    }

    /** Menyimpan semua invoice ke file. */
    public static void simpanInvoice(ArrayList<Invoice> daftar) {
        ArrayList<String> baris = new ArrayList<>();
        for (Invoice i : daftar) {
            baris.add(i.toCsv());
        }
        tulisBaris(file(FILE_INVOICE), baris);
    }

    // ------------------------------------------------------------------ BANTUAN FILE

    private static Customer cariCustomer(ArrayList<Akun> semuaAkun, String username) {
        for (Akun a : semuaAkun) {
            if (a instanceof Customer && a.getUsername().equals(username)) {
                return (Customer) a;
            }
        }
        return null;
    }

    private static Barang cariBarang(ArrayList<Barang> semuaBarang, String id) {
        for (Barang b : semuaBarang) {
            if (b.getId().equals(id)) {
                return b;
            }
        }
        return null;
    }

    private static ArrayList<String> bacaBaris(File f) {
        ArrayList<String> hasil = new ArrayList<>();
        if (!f.exists()) {
            return hasil;
        }
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String baris;
            while ((baris = r.readLine()) != null) {
                if (!baris.trim().isEmpty()) {
                    hasil.add(baris);
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca " + f.getName() + ": " + e.getMessage());
        }
        return hasil;
    }

    private static void tulisBaris(File f, ArrayList<String> baris) {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(f))) {
            for (String b : baris) {
                w.write(b);
                w.newLine();
            }
        } catch (IOException e) {
            System.err.println("Gagal menulis " + f.getName() + ": " + e.getMessage());
        }
    }
}
