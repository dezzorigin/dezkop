package dezkop.ui;

import dezkop.Barang;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;

/**
 * KartuBarang — satu kartu produk di katalog (gaya Twoway + Dialed).
 *
 * <p>Gambar produk di atas, nama + harga di bawahnya, lalu spec-ticket
 * monospace (proses, biji, gula, ukuran, stok) ala Twoway, dan tombol
 * "+ KERANJANG" dengan pemilih jumlah.</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class KartuBarang extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Aksi saat tombol tambah ditekan. */
    public interface AksiTambah {
        /**
         * Dipanggil saat pelanggan menambah barang ke keranjang.
         *
         * @param barang barang yang ditambah
         * @param jumlah jumlah unit
         */
        void tambah(Barang barang, int jumlah);
    }

    /**
     * Membuat kartu untuk satu barang.
     *
     * @param barang barang yang ditampilkan
     * @param aksi   aksi saat tombol "+ KERANJANG" ditekan
     */
    public KartuBarang(Barang barang, AksiTambah aksi) {
        setLayout(new BorderLayout(0, 0));
        setBackground(Tema.PUTIH);
        setBorder(BorderFactory.createLineBorder(Tema.INK, 2));

        // Gambar produk.
        JLabel gambar = new JLabel(Tema.muatGambar(barang.getGambar(), 300, 220));
        gambar.setHorizontalAlignment(SwingConstants.CENTER);
        gambar.setBackground(Tema.CREAM);
        gambar.setOpaque(true);
        // Ukuran eksplisit: jaga layout kartu tetap utuh apa pun kondisi gambar.
        gambar.setPreferredSize(new Dimension(300, 220));
        add(gambar, BorderLayout.NORTH);

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBackground(Tema.PUTIH);
        isi.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel lblNama = new JLabel("<html><b>" + barang.getNama() + "</b></html>");
        lblNama.setFont(Tema.FONT_BODY_TEBAL);
        lblNama.setAlignmentX(LEFT_ALIGNMENT);
        isi.add(lblNama);

        JLabel lblHarga = new JLabel(Tema.formatRupiah(barang.getHarga()));
        lblHarga.setFont(Tema.FONT_HARGA);
        lblHarga.setForeground(Tema.ORANGE);
        lblHarga.setAlignmentX(LEFT_ALIGNMENT);
        isi.add(lblHarga);

        JLabel lblDeskripsi = new JLabel("<html>" + barang.getDeskripsi() + "</html>");
        lblDeskripsi.setFont(Tema.FONT_BODY);
        lblDeskripsi.setForeground(Tema.ABU);
        lblDeskripsi.setAlignmentX(LEFT_ALIGNMENT);
        isi.add(lblDeskripsi);

        // Spec-ticket monospace ala Twoway.
        JTextArea spek = new JTextArea(barang.teksSpeks());
        spek.setFont(Tema.FONT_MONO);
        spek.setEditable(false);
        spek.setBackground(Tema.CREAM);
        spek.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.GARIS, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        spek.setAlignmentX(LEFT_ALIGNMENT);
        spek.setMaximumSize(new Dimension(Short.MAX_VALUE, 110));
        isi.add(spek);

        JPanel barisBawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        barisBawah.setBackground(Tema.PUTIH);
        barisBawah.setAlignmentX(LEFT_ALIGNMENT);
        if (barang.tersedia()) {
            JSpinner spinner = new JSpinner(
                    new SpinnerNumberModel(1, 1, barang.getStok(), 1));
            spinner.setPreferredSize(new Dimension(64, 32));
            JButton btnTambah = Tema.buatTombol("+ KERANJANG", Tema.ORANGE, Color.WHITE);
            btnTambah.addActionListener(e ->
                    aksi.tambah(barang, (Integer) spinner.getValue()));
            barisBawah.add(spinner);
            barisBawah.add(btnTambah);
        } else {
            JLabel habis = new JLabel("STOK HABIS");
            habis.setFont(Tema.FONT_BODY_TEBAL);
            habis.setForeground(Color.RED);
            barisBawah.add(habis);
        }
        isi.add(barisBawah);

        add(isi, BorderLayout.CENTER);
    }
}
