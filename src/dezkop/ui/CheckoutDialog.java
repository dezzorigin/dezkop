package dezkop.ui;

import dezkop.Bank;
import dezkop.COD;
import dezkop.CustomerDriver;
import dezkop.Pembayaran;
import dezkop.QRIS;
import dezkop.StokTidakCukupException;
import dezkop.Transaksi;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

/**
 * CheckoutDialog — dialog checkout pelanggan.
 *
 * <p>Menampilkan total belanja, pilihan metode pembayaran (QRIS / Transfer
 * Bank / COD — tiga subclass {@link Pembayaran}), dan detail tiap metode.
 * Menekan BAYAR akan memanggil {@link CustomerDriver#checkout(Pembayaran)}.</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class CheckoutDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    /** Rekening toko per bank (rekening demo untuk UAS). */
    private static final Map<String, String> REKENING = new LinkedHashMap<>();

    static {
        REKENING.put("BCA", "1234567890");
        REKENING.put("BRI", "002101001234567");
        REKENING.put("MANDIRI", "1370012345678");
        REKENING.put("BSI", "7212345678");
    }

    private boolean sukses = false;
    private String idTransaksi = "";

    private final JComboBox<String> cbBank = new JComboBox<>(
            REKENING.keySet().toArray(new String[0]));
    private final JLabel lblRekening = new JLabel();
    private final JTextField txtAlamat = new JTextField(24);

    /**
     * Membuat dialog checkout.
     *
     * @param pemilik frame pemilik dialog
     * @param driver  driver pelanggan yang sedang checkout
     */
    public CheckoutDialog(CustomerFrame pemilik, CustomerDriver driver) {
        super(pemilik, "Checkout — dezkop!", true);
        setSize(480, 620);
        setLocationRelativeTo(pemilik);
        setResizable(false);

        JPanel utama = new JPanel(new BorderLayout());
        utama.setBackground(Tema.CREAM);
        setContentPane(utama);

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBackground(Tema.CREAM);
        isi.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));

        JLabel judul = new JLabel("CHECKOUT");
        judul.setFont(Tema.FONT_SUBJUDUL);
        isi.add(judul);

        int total = driver.getAkunCustomer().getKeranjang().getTotalHarga();
        JLabel lblTotal = new JLabel("TOTAL BAYAR: " + Tema.formatRupiah(total));
        lblTotal.setFont(Tema.FONT_HARGA);
        lblTotal.setForeground(Tema.ORANGE);
        isi.add(lblTotal);
        isi.add(new JLabel(" "));
        isi.add(new JLabel("PILIH METODE PEMBAYARAN:"));

        JRadioButton rbQris = new JRadioButton("QRIS");
        JRadioButton rbBank = new JRadioButton("TRANSFER BANK");
        JRadioButton rbCod = new JRadioButton("COD (BAYAR DI TEMPAT)");
        for (JRadioButton rb : new JRadioButton[]{rbQris, rbBank, rbCod}) {
            rb.setFont(Tema.FONT_BODY_TEBAL);
            rb.setBackground(Tema.CREAM);
        }
        ButtonGroup grup = new ButtonGroup();
        grup.add(rbQris);
        grup.add(rbBank);
        grup.add(rbCod);
        rbQris.setSelected(true);

        JPanel radioPanel = new JPanel(new GridLayout(1, 3, 8, 0));
        radioPanel.setBackground(Tema.CREAM);
        radioPanel.add(rbQris);
        radioPanel.add(rbBank);
        radioPanel.add(rbCod);
        isi.add(radioPanel);

        // Detail tiap metode (CardLayout).
        CardLayout kartuDetail = new CardLayout();
        JPanel panelDetail = new JPanel(kartuDetail);
        panelDetail.setBackground(Tema.CREAM);

        JPanel detailQris = new JPanel(new BorderLayout());
        detailQris.setBackground(Tema.CREAM);
        detailQris.add(new JLabel("Pindai kode QR toko di bawah ini:"), BorderLayout.NORTH);
        detailQris.add(new PanelQr("QRIS-DEZKOP-001"), BorderLayout.CENTER);
        JLabel lblKodeQr = new JLabel("KODE: QRIS-DEZKOP-001", JLabel.CENTER);
        lblKodeQr.setFont(Tema.FONT_MONO);
        detailQris.add(lblKodeQr, BorderLayout.SOUTH);

        JPanel detailBank = new JPanel();
        detailBank.setLayout(new BoxLayout(detailBank, BoxLayout.Y_AXIS));
        detailBank.setBackground(Tema.CREAM);
        detailBank.add(new JLabel("Pilih bank tujuan transfer:"));
        detailBank.add(cbBank);
        lblRekening.setFont(Tema.FONT_MONO);
        detailBank.add(lblRekening);
        cbBank.addActionListener(e -> perbaruiRekening());
        perbaruiRekening();

        JPanel detailCod = new JPanel();
        detailCod.setLayout(new BoxLayout(detailCod, BoxLayout.Y_AXIS));
        detailCod.setBackground(Tema.CREAM);
        detailCod.add(new JLabel("Alamat pengiriman (Banda Aceh & sekitarnya):"));
        detailCod.add(txtAlamat);
        detailCod.add(new JLabel("Bayar tunai saat barang diterima."));

        panelDetail.add(detailQris, "QRIS");
        panelDetail.add(detailBank, "BANK");
        panelDetail.add(detailCod, "COD");
        isi.add(panelDetail);

        rbQris.addActionListener(e -> kartuDetail.show(panelDetail, "QRIS"));
        rbBank.addActionListener(e -> kartuDetail.show(panelDetail, "BANK"));
        rbCod.addActionListener(e -> kartuDetail.show(panelDetail, "COD"));

        utama.add(isi, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        bawah.setBackground(Tema.CREAM);
        JButton btnBatal = Tema.buatTombol("BATAL", Tema.PUTIH, Tema.INK);
        JButton btnBayar = Tema.buatTombol("BAYAR  →", Tema.ORANGE, Color.WHITE);
        bawah.add(btnBatal);
        bawah.add(btnBayar);
        utama.add(bawah, BorderLayout.SOUTH);

        btnBatal.addActionListener(e -> dispose());
        btnBayar.addActionListener(e -> {
            String capWaktu = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            Pembayaran bayar;
            if (rbQris.isSelected()) {
                bayar = new QRIS("PAY-" + capWaktu, "QRIS-DEZKOP-001");
            } else if (rbBank.isSelected()) {
                String bank = (String) cbBank.getSelectedItem();
                bayar = new Bank("PAY-" + capWaktu, bank, REKENING.get(bank));
            } else {
                String alamat = txtAlamat.getText().trim();
                if (alamat.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Isi dulu alamat pengiriman untuk COD.");
                    return;
                }
                bayar = new COD("PAY-" + capWaktu, alamat);
            }
            if (!bayar.bayar(total)) {
                JOptionPane.showMessageDialog(this,
                        "Pembayaran gagal diproses, coba lagi.");
                return;
            }
            try {
                Transaksi trx = driver.checkout(bayar);
                sukses = true;
                idTransaksi = trx.getId();
                JOptionPane.showMessageDialog(this,
                        "Checkout berhasil!\nTransaksi " + trx.getId()
                        + " menunggu konfirmasi admin.\n"
                        + "Invoice akan muncul di Riwayat setelah admin menerima.",
                        "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } catch (StokTidakCukupException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Stok tidak cukup", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Keranjang kosong", JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    private void perbaruiRekening() {
        String bank = (String) cbBank.getSelectedItem();
        lblRekening.setText("REKENING " + bank + ": " + REKENING.get(bank)
                + " a.n. dezkop!");
    }

    /** Apakah checkout berhasil dilakukan. */
    public boolean isSukses() {
        return sukses;
    }

    /** ID transaksi yang dibuat (kosong jika gagal/batal). */
    public String getIdTransaksi() {
        return idTransaksi;
    }

    /**
     * Panel kode QR tiruan (pola kotak deterministik dari kode toko) —
     * visualisasi untuk demo, bukan kode QR asli yang bisa dipindai.
     */
    private static class PanelQr extends JPanel {

        private static final long serialVersionUID = 1L;
        private final String kode;

        PanelQr(String kode) {
            this.kode = kode;
            setPreferredSize(new Dimension(200, 200));
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(Tema.INK, 2));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int sel = 8;
            int n = 21;
            int awal = (getWidth() - n * sel) / 2;
            int atas = (getHeight() - n * sel) / 2;
            long benih = kode.hashCode();
            java.util.Random acak = new java.util.Random(benih);
            g.setColor(Tema.INK);
            for (int y = 0; y < n; y++) {
                for (int x = 0; x < n; x++) {
                    boolean pojok = (x < 7 && y < 7) || (x >= n - 7 && y < 7)
                            || (x < 7 && y >= n - 7);
                    boolean isi = pojok ? ((x % 6 == 0 || x % 6 == 6 || y % 6 == 0
                            || y % 6 == 6 || (x >= 2 && x <= 4 && y >= 2 && y <= 4)))
                            : acak.nextBoolean();
                    if (isi) {
                        g.fillRect(awal + x * sel, atas + y * sel, sel, sel);
                    }
                }
            }
        }
    }
}
