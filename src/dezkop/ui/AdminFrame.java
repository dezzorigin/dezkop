package dezkop.ui;

import dezkop.AdminDriver;
import dezkop.Barang;
import dezkop.DataStore;
import dezkop.DataTidakDitemukanException;
import dezkop.Invoice;
import dezkop.Main;
import dezkop.Transaksi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * AdminFrame — panel admin dezkop!.
 *
 * <p>Dua tab: BARANG (tabel katalog + form tambah/ubah/hapus barang) dan
 * TRANSAKSI (tabel semua transaksi pelanggan + tombol TERIMA / TOLAK).
 * Menerima transaksi akan membuat {@link Invoice} untuk pelanggan.</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class AdminFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final AdminDriver driver;

    private final DefaultTableModel modelBarang = new DefaultTableModel(
            new String[]{"ID", "NAMA", "HARGA", "STOK", "KATEGORI"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final DefaultTableModel modelTransaksi = new DefaultTableModel(
            new String[]{"ID", "PELANGGAN", "TANGGAL", "TOTAL", "METODE", "STATUS"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblBarang = new JTable(modelBarang);
    private final JTable tblTransaksi = new JTable(modelTransaksi);

    private ArrayList<Barang> barangTampil = new ArrayList<>();
    private ArrayList<Transaksi> trxTampil = new ArrayList<>();

    // Form barang.
    private final JTextField txtNama = new JTextField(22);
    private final JTextField txtHarga = new JTextField(22);
    private final JTextField txtStok = new JTextField(22);
    private final JTextField txtDeskripsi = new JTextField(22);
    private final JTextField txtProses = new JTextField(22);
    private final JTextField txtBiji = new JTextField(22);
    private final JTextField txtGula = new JTextField(22);
    private final JTextField txtUkuran = new JTextField(22);
    private final JComboBox<String> cbGambar = new JComboBox<>(new String[]{
            "can-original-black.png", "can-gula-aren.png", "can-vanilla.png", "hero.png"});
    private final JComboBox<String> cbKategori = new JComboBox<>(new String[]{
            "ORIGINAL BLACK", "GULA AREN", "VANILLA", "PAKET"});
    /** ID barang yang sedang dipilih; null berarti form untuk barang baru. */
    private String idTerpilih = null;

    /**
     * Membuat panel admin.
     *
     * @param driver driver admin yang sedang login
     */
    public AdminFrame(AdminDriver driver) {
        super("dezkop! — Panel Admin");
        this.driver = driver;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);

        JPanel utama = new JPanel(new BorderLayout());
        utama.setBackground(Tema.CREAM);
        setContentPane(utama);

        // ---- Header --------------------------------------------------------
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Tema.INK);
        header.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        header.add(Tema.labelLogo(28), BorderLayout.WEST);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setBackground(Tema.INK);
        JLabel lblAdmin = new JLabel("PANEL ADMIN");
        lblAdmin.setFont(Tema.FONT_MONO);
        lblAdmin.setForeground(Color.WHITE);
        kanan.add(lblAdmin);
        JButton btnKeluar = Tema.buatTombol("KELUAR", Tema.MAROON, Color.WHITE);
        btnKeluar.addActionListener(e -> {
            dispose();
            new Main().login();
        });
        kanan.add(btnKeluar);
        header.add(kanan, BorderLayout.EAST);
        utama.add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("BARANG", panelBarang());
        tabs.addTab("TRANSAKSI", panelTransaksi());
        utama.add(tabs, BorderLayout.CENTER);

        muatUlangBarang();
        muatUlangTransaksi();
    }

    // ------------------------------------------------------------------ BARANG

    private JPanel panelBarang() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Tema.CREAM);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        panel.add(new JScrollPane(tblBarang), BorderLayout.CENTER);
        panel.add(panelFormBarang(), BorderLayout.EAST);

        tblBarang.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int baris = tblBarang.getSelectedRow();
            if (baris < 0 || baris >= barangTampil.size()) {
                return;
            }
            isiForm(barangTampil.get(baris));
        });
        return panel;
    }

    private JPanel panelFormBarang() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Tema.CREAM);
        form.setBorder(BorderFactory.createTitledBorder("FORM BARANG"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.gridy = 0;

        String[][] field = {
                {"Nama", null}, {"Harga (Rp)", null}, {"Stok", null},
                {"Deskripsi", null}, {"Proses", null}, {"Biji", null},
                {"Gula", null}, {"Ukuran", null}
        };
        JTextField[] input = {txtNama, txtHarga, txtStok, txtDeskripsi,
                txtProses, txtBiji, txtGula, txtUkuran};
        for (int i = 0; i < field.length; i++) {
            c.gridx = 0;
            c.gridy = i;
            form.add(new JLabel(field[i][0]), c);
            c.gridx = 1;
            form.add(input[i], c);
        }
        int baris = field.length;
        c.gridx = 0;
        c.gridy = baris++;
        form.add(new JLabel("Gambar"), c);
        c.gridx = 1;
        form.add(cbGambar, c);
        c.gridx = 0;
        c.gridy = baris++;
        form.add(new JLabel("Kategori"), c);
        c.gridx = 1;
        form.add(cbKategori, c);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 10));
        aksi.setBackground(Tema.CREAM);
        JButton btnBaru = Tema.buatTombol("BARU", Tema.PUTIH, Tema.INK);
        JButton btnSimpan = Tema.buatTombol("SIMPAN", Tema.ORANGE, Color.WHITE);
        JButton btnHapus = Tema.buatTombol("HAPUS", Tema.MAROON, Color.WHITE);
        aksi.add(btnBaru);
        aksi.add(btnSimpan);
        aksi.add(btnHapus);
        c.gridx = 0;
        c.gridy = baris;
        c.gridwidth = 2;
        form.add(aksi, c);

        btnBaru.addActionListener(e -> bersihkanForm());
        btnSimpan.addActionListener(e -> simpanForm());
        btnHapus.addActionListener(e -> hapusTerpilih());
        return form;
    }

    private void isiForm(Barang b) {
        idTerpilih = b.getId();
        txtNama.setText(b.getNama());
        txtHarga.setText(String.valueOf(b.getHarga()));
        txtStok.setText(String.valueOf(b.getStok()));
        txtDeskripsi.setText(b.getDeskripsi());
        txtProses.setText(b.getProses());
        txtBiji.setText(b.getBiji());
        txtGula.setText(b.getGula());
        txtUkuran.setText(b.getUkuran());
        cbGambar.setSelectedItem(b.getGambar());
        cbKategori.setSelectedItem(b.getKategori());
    }

    private void bersihkanForm() {
        idTerpilih = null;
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        txtDeskripsi.setText("");
        txtProses.setText("COLD BREW 18 JAM");
        txtBiji.setText("ARABIKA GAYO");
        txtGula.setText("");
        txtUkuran.setText("330ML");
        cbGambar.setSelectedIndex(0);
        cbKategori.setSelectedIndex(0);
        tblBarang.clearSelection();
    }

    private void simpanForm() {
        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama barang wajib diisi.");
            return;
        }
        int harga;
        int stok;
        try {
            harga = Integer.parseInt(txtHarga.getText().trim());
            stok = Integer.parseInt(txtStok.getText().trim());
            if (harga < 0 || stok < 0) {
                throw new NumberFormatException("negatif");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Harga dan stok harus angka bulat >= 0.");
            return;
        }
        try {
            if (idTerpilih == null) {
                String idBaru = DataStore.idBarangBaru(driver.getListBarang().getBarang());
                Barang baru = new Barang(idBaru, nama, harga, stok,
                        txtDeskripsi.getText().trim(), txtProses.getText().trim(),
                        txtBiji.getText().trim(), txtGula.getText().trim(),
                        txtUkuran.getText().trim(),
                        (String) cbGambar.getSelectedItem(),
                        (String) cbKategori.getSelectedItem());
                driver.tambahBarang(baru);
                JOptionPane.showMessageDialog(this,
                        "Barang baru ditambahkan: " + idBaru);
            } else {
                Barang ubah = new Barang(idTerpilih, nama, harga, stok,
                        txtDeskripsi.getText().trim(), txtProses.getText().trim(),
                        txtBiji.getText().trim(), txtGula.getText().trim(),
                        txtUkuran.getText().trim(),
                        (String) cbGambar.getSelectedItem(),
                        (String) cbKategori.getSelectedItem());
                driver.ubahBarang(ubah);
                JOptionPane.showMessageDialog(this, "Barang " + idTerpilih + " diubah.");
            }
            bersihkanForm();
            muatUlangBarang();
        } catch (DataTidakDitemukanException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void hapusTerpilih() {
        if (idTerpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih dulu barang di tabel.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus barang " + idTerpilih + " (" + txtNama.getText() + ")?",
                "Hapus barang", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            driver.hapusBarang(idTerpilih);
            bersihkanForm();
            muatUlangBarang();
        } catch (DataTidakDitemukanException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // ------------------------------------------------------------------ TRANSAKSI

    private JPanel panelTransaksi() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Tema.CREAM);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        panel.add(new JScrollPane(tblTransaksi), BorderLayout.CENTER);
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        aksi.setBackground(Tema.CREAM);
        JButton btnSegarkan = Tema.buatTombol("SEGARKAN", Tema.PUTIH, Tema.INK);
        JButton btnTolak = Tema.buatTombol("TOLAK", Tema.MAROON, Color.WHITE);
        JButton btnTerima = Tema.buatTombol("TERIMA  ✓", Tema.ORANGE, Color.WHITE);
        aksi.add(btnSegarkan);
        aksi.add(btnTolak);
        aksi.add(btnTerima);
        panel.add(aksi, BorderLayout.SOUTH);

        btnSegarkan.addActionListener(e -> muatUlangTransaksi());
        btnTerima.addActionListener(e -> {
            Transaksi t = transaksiTerpilih();
            if (t == null) {
                return;
            }
            if (!t.getStatus().equals("MENUNGGU")) {
                JOptionPane.showMessageDialog(this,
                        "Transaksi ini sudah " + t.getStatus() + ".");
                return;
            }
            Invoice invoice = driver.terimaTransaksi(t);
            muatUlangTransaksi();
            JOptionPane.showMessageDialog(this,
                    "Transaksi " + t.getId() + " DITERIMA.\n"
                    + "Invoice " + invoice.getId() + " diterbitkan untuk pelanggan.");
        });
        btnTolak.addActionListener(e -> {
            Transaksi t = transaksiTerpilih();
            if (t == null) {
                return;
            }
            if (!t.getStatus().equals("MENUNGGU")) {
                JOptionPane.showMessageDialog(this,
                        "Transaksi ini sudah " + t.getStatus() + ".");
                return;
            }
            int jawab = JOptionPane.showConfirmDialog(this,
                    "Tolak transaksi " + t.getId() + "? Stok akan dikembalikan.",
                    "Tolak transaksi", JOptionPane.YES_NO_OPTION);
            if (jawab == JOptionPane.YES_OPTION) {
                driver.tolakTransaksi(t);
                muatUlangTransaksi();
                muatUlangBarang();
            }
        });
        return panel;
    }

    private Transaksi transaksiTerpilih() {
        int baris = tblTransaksi.getSelectedRow();
        if (baris < 0 || baris >= trxTampil.size()) {
            JOptionPane.showMessageDialog(this, "Pilih dulu transaksi di tabel.");
            return null;
        }
        return trxTampil.get(baris);
    }

    // ------------------------------------------------------------------ MUAT ULANG

    /** Memuat ulang tabel barang dari driver. */
    public void muatUlangBarang() {
        driver.muatUlang();
        modelBarang.setRowCount(0);
        barangTampil = driver.getListBarang().getBarang();
        for (Barang b : barangTampil) {
            modelBarang.addRow(new Object[]{b.getId(), b.getNama(),
                    Tema.formatRupiah(b.getHarga()), b.getStok(), b.getKategori()});
        }
    }

    /** Memuat ulang tabel transaksi dari driver. */
    public void muatUlangTransaksi() {
        driver.muatUlang();
        modelTransaksi.setRowCount(0);
        trxTampil = driver.getListTransaksi();
        for (Transaksi t : trxTampil) {
            modelTransaksi.addRow(new Object[]{t.getId(), t.getAkun().getUsername(),
                    t.getTanggal(), Tema.formatRupiah(t.getTotal()),
                    t.getPembayaran().getNamaMetode(), t.getStatus()});
        }
    }
}
