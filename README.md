# dezkop! — Cold Brew Kopi Gayo

Toko online cold brew kopi Arabika Gayo dalam kaleng. Sistem perbelanjaan online dengan Java + GUI — katalog, keranjang, checkout,
dan manajemen pesanan admin. Dibangun oleh **Nabil Aulia Dika**.

> Brand **dezkop!** dibaca "dez kopi" — tanda seru adalah huruf `i` terbalik.

## Cara menjalankan

Butuh **JDK 17 atau lebih baru** (sudah dites dengan Temurin JDK 21).

```bash
# Linux / macOS
./run.sh

# Windows
run.bat

# Manual
javac --release 17 -d out $(find src -name "*.java")
java -cp out dezkop.Main
```

Tidak ada dependency eksternal — murni JDK. Data tersimpan otomatis di folder `data/`
saat aplikasi pertama kali jalan.

## Akun demo

| Peran     | Username    | Password      |
|-----------|-------------|---------------|
| Admin     | `admin`     | `admin123`    |
| Pelanggan | `pelanggan` | `pelanggan123`|

## Alur aplikasi

1. **Login** → 2. **Lihat barang** → 3. **Masuk keranjang** → 4. **Checkout** →
   5. **Pilih metode bayar** → 6. **Admin menerima transaksi** → 7. **Invoice tercetak**
   dan masuk ke history pelanggan.

## Fitur

**Pelanggan**

- Katalog 8 produk dengan gambar kaleng, harga, dan spec-ticket
  (proses seduh, biji, gula, ukuran, stok) + filter rasa
  (SEMUA / ORIGINAL BLACK / GULA AREN / VANILLA / PAKET).
- Tambah ke keranjang (dengan validasi stok), ubah jumlah, hapus item.
- Checkout dengan 3 metode pembayaran: **QRIS**, **Transfer Bank**, **COD**.
- Riwayat belanja + lihat invoice (bisa disimpan sebagai file .txt).

**Admin**

- CRUD barang: tambah, ubah, hapus (tersimpan ke file, langsung terlihat pelanggan).
- Lihat semua transaksi pelanggan; **TERIMA** (invoice otomatis dibuat)
  atau **TOLAK** (stok dikembalikan).

## Barang yang dijual

Lihat `file.txt` (daftar ini juga tersimpan di `data/barang.csv` — file itulah
"database" toko ini).

1. Cold Brew Original Black 330ml — Rp28.000 (stok 48)
2. Cold Brew Gula Aren 330ml — Rp32.000 (stok 48)
3. Cold Brew Vanilla 330ml — Rp32.000 (stok 48)
4. Cold Brew Original Black 1L — Rp75.000 (stok 24)
5. Cold Brew Gula Aren 1L — Rp85.000 (stok 24)
6. Cold Brew Vanilla 1L — Rp85.000 (stok 24)
7. Variety Pack 12x330ml — Rp299.000 (stok 12)
8. Paket Ngopi Bareng 6x330ml — Rp159.000 (stok 12)

## Struktur folder

```
dezkop/
├── src/dezkop/            # Model + logika (sesuai class diagram)
│   ├── Main.java          # Titik masuk; field akun + driverAkun, method login()
│   ├── Akun.java          # Abstract parent Admin + Customer
│   ├── Admin.java / Customer.java
│   ├── Driver.java        # Abstract parent AdminDriver + CustomerDriver
│   ├── AdminDriver.java / CustomerDriver.java
│   ├── Barang.java / ListBarang.java / Keranjang.java
│   ├── Transaksi.java / Invoice.java
│   ├── Pembayaran.java    # Abstract parent QRIS + Bank + COD
│   ├── QRIS.java / Bank.java / COD.java
│   ├── Ringkasan.java     # Interface (ringkasan satu baris)
│   ├── StokTidakCukupException.java / LoginGagalException.java
│   │   └── DataTidakDitemukanException.java
│   ├── DataStore.java     # Persistensi file CSV (data/)
│   └── SmokeTest.java     # Uji logika non-GUI (29 tes)
├── src/dezkop/ui/         # GUI Swing
│   ├── Tema.java          # Token desain (palet, font, gambar)
│   ├── LoginFrame.java / CustomerFrame.java / AdminFrame.java
│   ├── KartuBarang.java / CheckoutDialog.java / InvoiceDialog.java
├── assets/                # Gambar produk (PNG, hasil generate)
├── data/                  # "Database" CSV (dibuat otomatis saat pertama jalan)
│   ├── barang.csv / akun.csv / transaksi.csv / invoice.csv
├── file.txt               # Daftar barang yang dijual (database: data/barang.csv)
├── run.sh / run.bat
└── README.md
```

## Desain

Sistem visual **Twoway** (blaze orange `#FF4D00` + hitam + off-white, headline
condensed raksasa, semua label spek monospace uppercase, kartu spec-ticket,
penanda stok/scarcity) + mekanik toko **Dialed** (flavour switcher, grid produk,
kartu spek/ingredient, FAQ, cart counter). Referensi:
https://twoway-lookbook.framer.website/ dan https://www.dialedcoffee.com/ —
yang diambil bahasa visualnya, bukan efek WebGL/3D (tidak bisa di Java GUI).

## Konsep OOP yang dipakai (penilaian)

- **Abstraction**: `Akun`, `Driver`, `Pembayaran` abstrak; `Ringkasan` interface.
- **Inheritance**: Admin/Customer ← Akun; AdminDriver/CustomerDriver ← Driver;
  QRIS/Bank/COD ← Pembayaran.
- **Polymorphism**: `getPeran()`, `Driver.jalankan()`, `Pembayaran.bayar()` dan
  `getNamaMetode()` berperilaku berbeda per subclass.
- **Encapsulation**: semua field private/protected dengan getter/setter.
- **Collection**: `ArrayList<Barang>`, `ArrayList<Transaksi>`, `ArrayList<Invoice>`,
  `Map<Barang, Integer>` untuk pengelompokan keranjang.
- **Exception**: `StokTidakCukupException`, `LoginGagalException`,
  `DataTidakDitemukanException` (checked) + penanganan `NumberFormatException`
  dan `IOException` di UI dan DataStore.
- **Javadoc** di semua class dan method publik.

## Keputusan desain

- **Field invoice**: dipakai nama diagram, `invoiceSelesai` di Customer
  (PDF langkah 7 bilang `transaksiSelesai`).
- **Barang**: diagram tidak memberi atribut — ditentukan sendiri
  (id, nama, harga, stok, deskripsi, 4 spek, gambar, kategori).
- **Stok**: dikurangi saat checkout; dikembalikan bila admin menolak transaksi.
- **Keranjang**: `ArrayList<Barang>` sesuai diagram — 1 salinan = 1 unit,
  jumlah dihitung dari salinan (ditampilkan berkelompok di UI).
- **Pembayaran**: QRIS menampilkan kode QR tiruan (visual demo, bukan QR asli);
  rekening bank di dialog checkout adalah rekening demo.
- **file.txt**: berisi daftar barang; data "terkoneksi database" lewat
  `data/barang.csv` (file CSV yang dibaca/tulis aplikasi).

## Pengujian

```bash
javac --release 17 -d out $(find src -name "*.java")
java -cp out dezkop.SmokeTest   # 29 tes, semua harus LULUS, exit code 0
```

Smoke test memakai folder `data-test/` terpisah agar tidak mengotori data toko.

## Cara berkontribusi

1. Fork repo ini, buat branch dari `main` (`git checkout -b nama-fitur`).
2. Ubah kode secukupnya, lalu jalankan smoke test (`java -cp out dezkop.SmokeTest` — 29 tes harus lulus).
3. Buka pull request ke `main` dengan penjelasan singkat tentang perubahanmu.

## Catatan

- Versi **website** dezkop! (di sanalah 3D/WebGL bisa hidup) masih dalam rencana.
- Password demo di atas hanya untuk demo; ganti sebelum dipakai serius.

## FAQ

**Apakah datanya tersimpan permanen?**

Ya — semua data toko (barang, akun, transaksi, invoice) tersimpan sebagai file CSV di folder `data/` dan dibaca/tulis otomatis oleh aplikasi.
