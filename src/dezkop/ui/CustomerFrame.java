package dezkop.ui;

import dezkop.Barang;
import dezkop.CustomerDriver;
import dezkop.Invoice;
import dezkop.Main;
import dezkop.Transaksi;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * CustomerFrame — jendela utama pelanggan dezkop!.
 *
 * <p>Tiga tampilan (CardLayout): KATALOG (hero + filter rasa ala Dialed +
 * grid kartu produk berspec-ticket ala Twoway), KERANJANG (tabel isi
 * keranjang + checkout), dan RIWAYAT (daftar transaksi + invoice yang
 * sudah diterima admin).</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class CustomerFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final CustomerDriver driver;
    private final CardLayout kartu = new CardLayout();
    private final JPanel panelKartu = new JPanel(kartu);
    private final JPanel gridPanel = new JPanel(new GridLayout(0, 3, 16, 16));
    private JScrollPane scrollGrid;
    private final JLabel lblStatus = new JLabel("Selamat datang di dezkop!");
    private final JButton btnKeranjang = new JButton("KERANJANG (0)");

    private final DefaultTableModel modelKeranjang = new DefaultTableModel(
            new String[]{"BARANG", "HARGA", "QTY", "SUBTOTAL"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final DefaultTableModel modelRiwayat = new DefaultTableModel(
            new String[]{"ID", "TANGGAL", "TOTAL", "METODE", "STATUS"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblKeranjang = new JTable(modelKeranjang);
    private final JTable tblRiwayat = new JTable(modelRiwayat);
    private final JLabel lblTotalKeranjang = new JLabel("TOTAL: Rp0");

    private ArrayList<Barang> keranjangTampil = new ArrayList<>();
    private ArrayList<Transaksi> riwayatTampil = new ArrayList<>();
    private String filterAktif = "SEMUA";

    /**
     * Membuat jendela utama pelanggan.
     *
     * @param driver driver pelanggan yang sedang login
     */
    public CustomerFrame(CustomerDriver driver) {
        super("dezkop! — Toko Cold Brew Kopi Gayo");
        this.driver = driver;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 780);
        setLocationRelativeTo(null);

        JPanel utama = new JPanel(new BorderLayout());
        utama.setBackground(Tema.CREAM);
        setContentPane(utama);

        // ---- Header hitam -------------------------------------------------
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Tema.INK);
        header.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        header.add(Tema.labelLogo(28), BorderLayout.WEST);
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        nav.setBackground(Tema.INK);
        JButton btnKatalog = Tema.buatTombol("KATALOG", Tema.INK, Color.WHITE);
        btnKeranjang.setBackground(Tema.ORANGE);
        btnKeranjang.setForeground(Color.WHITE);
        btnKeranjang.setFont(Tema.FONT_BODY_TEBAL);
        btnKeranjang.setFocusPainted(false);
        JButton btnRiwayat = Tema.buatTombol("RIWAYAT", Tema.INK, Color.WHITE);
        JButton btnKeluar = Tema.buatTombol("KELUAR", Tema.MAROON, Color.WHITE);
        nav.add(btnKatalog);
        nav.add(btnKeranjang);
        nav.add(btnRiwayat);
        nav.add(btnKeluar);
        header.add(nav, BorderLayout.EAST);
        utama.add(header, BorderLayout.NORTH);

        // ---- Tampilan KATALOG ---------------------------------------------
        JPanel katalog = new JPanel(new BorderLayout());
        katalog.setBackground(Tema.CREAM);
        JLabel hero = new JLabel(Tema.muatGambar("hero.png", 1060, 170));
        hero.setPreferredSize(new Dimension(1060, 170));
        katalog.add(hero, BorderLayout.NORTH);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        filterPanel.setBackground(Tema.CREAM);
        String[] filter = {"SEMUA", "ORIGINAL BLACK", "GULA AREN", "VANILLA", "PAKET"};
        for (String f : filter) {
            JButton b = Tema.buatTombol(f, f.equals("SEMUA") ? Tema.ORANGE : Tema.PUTIH,
                    f.equals("SEMUA") ? Color.WHITE : Tema.INK);
            b.addActionListener(e -> {
                filterAktif = f;
                for (java.awt.Component c2 : filterPanel.getComponents()) {
                    if (c2 instanceof JButton) {
                        JButton jb = (JButton) c2;
                        boolean aktif = jb.getText().equals(f);
                        jb.setBackground(aktif ? Tema.ORANGE : Tema.PUTIH);
                        jb.setForeground(aktif ? Color.WHITE : Tema.INK);
                    }
                }
                muatUlangGrid();
            });
            filterPanel.add(b);
        }
        JPanel katalogAtas = new JPanel(new BorderLayout());
        katalogAtas.setBackground(Tema.CREAM);
        katalogAtas.add(filterPanel, BorderLayout.CENTER);
        JLabel judul = new JLabel("  COLD BREW ARABIKA GAYO — DISEDUH 18 JAM");
        judul.setFont(Tema.FONT_MONO);
        katalogAtas.add(judul, BorderLayout.SOUTH);

        gridPanel.setBackground(Tema.CREAM);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(8, 16, 16, 16));
        scrollGrid = new JScrollPane(gridPanel);
        scrollGrid.getVerticalScrollBar().setUnitIncrement(16);
        // Filter di atas, grid mengisi sisa ruang.
        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setBackground(Tema.CREAM);
        tengah.add(katalogAtas, BorderLayout.NORTH);
        tengah.add(scrollGrid, BorderLayout.CENTER);
        katalog.add(tengah, BorderLayout.CENTER);

        // ---- Tampilan KERANJANG -------------------------------------------
        JPanel keranjang = new JPanel(new BorderLayout());
        keranjang.setBackground(Tema.CREAM);
        keranjang.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JLabel judulKeranjang = new JLabel("KERANJANG BELANJA");
        judulKeranjang.setFont(Tema.FONT_SUBJUDUL);
        keranjang.add(judulKeranjang, BorderLayout.NORTH);
        keranjang.add(new JScrollPane(tblKeranjang), BorderLayout.CENTER);
        JPanel bawahKeranjang = new JPanel(new BorderLayout());
        bawahKeranjang.setBackground(Tema.CREAM);
        bawahKeranjang.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        lblTotalKeranjang.setFont(Tema.FONT_SUBJUDUL);
        bawahKeranjang.add(lblTotalKeranjang, BorderLayout.WEST);
        JPanel aksiKeranjang = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksiKeranjang.setBackground(Tema.CREAM);
        JButton btnHapusItem = Tema.buatTombol("HAPUS ITEM", Tema.PUTIH, Tema.INK);
        JButton btnKosongkan = Tema.buatTombol("KOSONGKAN", Tema.PUTIH, Tema.INK);
        JButton btnCheckout = Tema.buatTombol("CHECKOUT  →", Tema.ORANGE, Color.WHITE);
        aksiKeranjang.add(btnHapusItem);
        aksiKeranjang.add(btnKosongkan);
        aksiKeranjang.add(btnCheckout);
        bawahKeranjang.add(aksiKeranjang, BorderLayout.EAST);
        keranjang.add(bawahKeranjang, BorderLayout.SOUTH);

        btnHapusItem.addActionListener(e -> {
            int baris = tblKeranjang.getSelectedRow();
            if (baris < 0) {
                JOptionPane.showMessageDialog(this, "Pilih dulu item yang mau dihapus.");
                return;
            }
            driver.getAkunCustomer().getKeranjang()
                    .hapusSemua(keranjangTampil.get(baris));
            muatUlangKeranjang();
            status("Item dihapus dari keranjang.");
        });
        btnKosongkan.addActionListener(e -> {
            driver.getAkunCustomer().getKeranjang().kosongkan();
            muatUlangKeranjang();
            status("Keranjang dikosongkan.");
        });
        btnCheckout.addActionListener(e -> {
            if (driver.getAkunCustomer().getKeranjang().isKosong()) {
                JOptionPane.showMessageDialog(this, "Keranjang masih kosong.");
                return;
            }
            CheckoutDialog dialog = new CheckoutDialog(this, driver);
            dialog.setVisible(true);
            if (dialog.isSukses()) {
                muatUlangKeranjang();
                muatUlangRiwayat();
                status("Checkout berhasil! Transaksi " + dialog.getIdTransaksi()
                        + " menunggu konfirmasi admin.");
            }
        });

        // ---- Tampilan RIWAYAT ---------------------------------------------
        JPanel riwayat = new JPanel(new BorderLayout());
        riwayat.setBackground(Tema.CREAM);
        riwayat.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JLabel judulRiwayat = new JLabel("RIWAYAT BELANJA & INVOICE");
        judulRiwayat.setFont(Tema.FONT_SUBJUDUL);
        riwayat.add(judulRiwayat, BorderLayout.NORTH);
        riwayat.add(new JScrollPane(tblRiwayat), BorderLayout.CENTER);
        JPanel bawahRiwayat = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        bawahRiwayat.setBackground(Tema.CREAM);
        JButton btnLihatInvoice = Tema.buatTombol("LIHAT INVOICE", Tema.ORANGE, Color.WHITE);
        JButton btnSegarkanRiwayat = Tema.buatTombol("SEGARKAN", Tema.PUTIH, Tema.INK);
        bawahRiwayat.add(btnSegarkanRiwayat);
        bawahRiwayat.add(btnLihatInvoice);
        riwayat.add(bawahRiwayat, BorderLayout.SOUTH);
        btnSegarkanRiwayat.addActionListener(e -> muatUlangRiwayat());
        btnLihatInvoice.addActionListener(e -> {
            int baris = tblRiwayat.getSelectedRow();
            if (baris < 0) {
                JOptionPane.showMessageDialog(this, "Pilih dulu transaksi di tabel.");
                return;
            }
            Transaksi t = riwayatTampil.get(baris);
            if (!t.getStatus().equals("DITERIMA")) {
                JOptionPane.showMessageDialog(this,
                        "Invoice baru tersedia setelah admin menerima transaksi ini.\n"
                        + "Status saat ini: " + t.getStatus());
                return;
            }
            Invoice invoice = null;
            for (Invoice inv : dezkop.DataStore.muatInvoice(
                    dezkop.DataStore.muatTransaksi(
                            driver.getBarang().getBarang(),
                            dezkop.DataStore.muatAkun()))) {
                if (inv.getTransaksi().getId().equals(t.getId())) {
                    invoice = inv;
                }
            }
            if (invoice == null) {
                JOptionPane.showMessageDialog(this, "Invoice belum ditemukan di file.");
                return;
            }
            new InvoiceDialog(this, invoice).setVisible(true);
        });

        panelKartu.add(katalog, "KATALOG");
        panelKartu.add(keranjang, "KERANJANG");
        panelKartu.add(riwayat, "RIWAYAT");
        utama.add(panelKartu, BorderLayout.CENTER);

        // ---- Status bar ----------------------------------------------------
        lblStatus.setFont(Tema.FONT_MONO);
        lblStatus.setBorder(BorderFactory.createEmptyBorder(6, 20, 6, 20));
        utama.add(lblStatus, BorderLayout.SOUTH);

        btnKatalog.addActionListener(e -> {
            driver.muatUlangKatalog();
            muatUlangGrid();
            kartu.show(panelKartu, "KATALOG");
        });
        btnKeranjang.addActionListener(e -> {
            muatUlangKeranjang();
            kartu.show(panelKartu, "KERANJANG");
        });
        btnRiwayat.addActionListener(e -> {
            muatUlangRiwayat();
            kartu.show(panelKartu, "RIWAYAT");
        });
        btnKeluar.addActionListener(e -> {
            dispose();
            new Main().login();
        });

        muatUlangGrid();
        perbaruiTombolKeranjang();
    }

    /** Menampilkan pesan singkat di status bar. */
    public void status(String pesan) {
        lblStatus.setText(pesan);
    }

    /** Memuat ulang grid kartu produk sesuai filter aktif. */
    public void muatUlangGrid() {
        gridPanel.removeAll();
        ArrayList<Barang> daftar = driver.getBarang().saringKategori(filterAktif);
        for (Barang b : daftar) {
            gridPanel.add(new KartuBarang(b, (barang, jumlah) -> {
                try {
                    driver.tambahKeKeranjang(barang, jumlah);
                    perbaruiTombolKeranjang();
                    status("Ditambahkan: " + jumlah + "x " + barang.getNama()
                            + " — keranjang (" + driver.getAkunCustomer()
                            .getKeranjang().getJumlahTotal() + " item).");
                } catch (dezkop.StokTidakCukupException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(),
                            "Stok tidak cukup", JOptionPane.WARNING_MESSAGE);
                }
            }));
        }
        if (daftar.isEmpty()) {
            gridPanel.add(new JLabel("Tidak ada barang pada kategori ini."));
        }
        gridPanel.revalidate();
        gridPanel.repaint();
        // Kembali ke atas grid: viewport kadang terbuka di tengah (baris
        // pertama kepotong), jadi paksa ke posisi atas setelah layout.
        javax.swing.SwingUtilities.invokeLater(() ->
                scrollGrid.getViewport().setViewPosition(new java.awt.Point(0, 0)));
    }

    /** Memperbarui angka di tombol keranjang. */
    public void perbaruiTombolKeranjang() {
        int jumlah = driver.getAkunCustomer().getKeranjang().getJumlahTotal();
        btnKeranjang.setText("KERANJANG (" + jumlah + ")");
    }

    /** Memuat ulang tabel keranjang. */
    public void muatUlangKeranjang() {
        modelKeranjang.setRowCount(0);
        keranjangTampil = new ArrayList<>();
        for (java.util.Map.Entry<Barang, Integer> e
                : driver.getAkunCustomer().getKeranjang().getItemUnik().entrySet()) {
            Barang b = e.getKey();
            int qty = e.getValue();
            modelKeranjang.addRow(new Object[]{b.getNama(),
                    Tema.formatRupiah(b.getHarga()), qty,
                    Tema.formatRupiah(b.getHarga() * qty)});
            keranjangTampil.add(b);
        }
        lblTotalKeranjang.setText("TOTAL: "
                + Tema.formatRupiah(driver.getAkunCustomer().getKeranjang().getTotalHarga()));
        perbaruiTombolKeranjang();
    }

    /** Memuat ulang tabel riwayat transaksi. */
    public void muatUlangRiwayat() {
        modelRiwayat.setRowCount(0);
        riwayatTampil = driver.getRiwayat();
        for (Transaksi t : riwayatTampil) {
            modelRiwayat.addRow(new Object[]{t.getId(), t.getTanggal(),
                    Tema.formatRupiah(t.getTotal()), t.getPembayaran().getNamaMetode(),
                    t.getStatus()});
        }
    }
}
