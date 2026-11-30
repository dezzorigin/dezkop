package dezkop.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;

/**
 * Tema — token desain dezkop! (sistem visual Twoway + mekanik Dialed).
 *
 * <p>Palet: cream/off-white (latar), near-black (teks), deep maroon (aksen
 * Dialed), blaze orange (aksen Twoway). Tipografi: SansSerif tebal untuk
 * headline raksasa, Monospaced tebal untuk semua label spek (spec-ticket
 * ala Twoway).</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public final class Tema {

    /** Latar utama: cream / off-white ala Dialed. */
    public static final Color CREAM = new Color(0xF5, 0xEF, 0xE6);

    /** Teks utama: near-black. */
    public static final Color INK = new Color(0x16, 0x13, 0x0F);

    /** Aksen gelap: deep maroon ala Dialed. */
    public static final Color MAROON = new Color(0x5B, 0x1A, 0x1B);

    /** Aksen terang: blaze orange ala Twoway. */
    public static final Color ORANGE = new Color(0xFF, 0x4D, 0x00);

    /** Putih kartu. */
    public static final Color PUTIH = Color.WHITE;

    /** Abu-abu untuk teks sekunder. */
    public static final Color ABU = new Color(0x8A, 0x83, 0x78);

    /** Warna garis/border kartu. */
    public static final Color GARIS = new Color(0xE0, 0xD8, 0xCC);

    /** Headline raksasa ala Twoway. */
    public static final Font FONT_JUDUL = new Font("SansSerif", Font.BOLD, 44);

    /** Judul seksi. */
    public static final Font FONT_SUBJUDUL = new Font("SansSerif", Font.BOLD, 18);

    /** Teks isi. */
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);

    /** Teks isi tebal. */
    public static final Font FONT_BODY_TEBAL = new Font("SansSerif", Font.BOLD, 13);

    /** Label spek monospace uppercase ala spec-ticket Twoway. */
    public static final Font FONT_MONO = new Font("Monospaced", Font.BOLD, 11);

    /** Harga produk. */
    public static final Font FONT_HARGA = new Font("SansSerif", Font.BOLD, 16);

    private Tema() {
        // Utility class — tidak boleh dibuat objeknya.
    }

    /**
     * Format harga Rupiah, contoh: 28000 menjadi "Rp28.000".
     *
     * @param harga harga dalam Rupiah
     * @return teks harga
     */
    public static String formatRupiah(int harga) {
        return "Rp" + String.format("%,d", harga).replace(',', '.');
    }

    /** Label logo "dezkop!" (tanda seru orange). */
    public static JLabel labelLogo(int ukuran) {
        JLabel label = new JLabel("<html><font color=\"#FFFFFF\">dezkop</font>"
                + "<font color=\"#FF4D00\">!</font></html>");
        label.setFont(new Font("SansSerif", Font.BOLD, ukuran));
        return label;
    }

    /**
     * Tombol flat dengan warna latar dan teks tertentu.
     *
     * @param teks teks tombol
     * @param latar warna latar tombol
     * @param teksWarna warna teks tombol
     * @return tombol yang sudah diatur gayanya
     */
    public static JButton buatTombol(String teks, Color latar, Color teksWarna) {
        JButton tombol = new JButton(teks);
        tombol.setBackground(latar);
        tombol.setForeground(teksWarna);
        tombol.setFont(FONT_BODY_TEBAL);
        tombol.setFocusPainted(false);
        tombol.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        tombol.setOpaque(true);
        return tombol;
    }

    /**
     * Memuat gambar produk dari folder assets/ (atau classpath),
     * diskalakan ke ukuran yang diminta. Jika file tidak ditemukan,
     * dibuat gambar pengganti (placeholder) agar UI tetap punya visual.
     *
     * @param namaFile nama file di folder assets/
     * @param lebar    lebar target
     * @param tinggi   tinggi target
     * @return ikon gambar yang siap dipakai
     */
    public static ImageIcon muatGambar(String namaFile, int lebar, int tinggi) {
        BufferedImage gambar = null;
        try {
            File f = new File("assets", namaFile);
            if (f.exists()) {
                gambar = ImageIO.read(f);
            } else if (Tema.class.getResource("/assets/" + namaFile) != null) {
                gambar = ImageIO.read(Tema.class.getResource("/assets/" + namaFile));
            }
        } catch (Exception e) {
            System.err.println("Gagal memuat gambar " + namaFile + ": " + e.getMessage());
        }
        if (gambar == null) {
            gambar = gambarPengganti(namaFile, lebar, tinggi);
        }
        // Render skala SECARA SINKRON ke BufferedImage. Jangan pakai hasil
        // getScaledInstance langsung sebagai ImageIcon: gambar itu dimuat
        // async, sehingga JLabel melayout dengan ukuran 0px sebelum gambar
        // selesai dimuat dan kartu katalog jadi gepeng/ketiban (terbukti
        // 30 Nov 2026: baris pertama katalog tampil tanpa gambar + nama
        // harga ketiban teks). drawImage dari BufferedImage sudah sinkron.
        BufferedImage hasil = new BufferedImage(lebar, tinggi,
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = hasil.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(gambar, 0, 0, lebar, tinggi, null);
        g2.dispose();
        return new ImageIcon(hasil);
    }

    /**
     * Gambar pengganti: panel cream dengan kaleng sederhana + label,
     * dipakai bila file gambar produk tidak ditemukan.
     */
    private static BufferedImage gambarPengganti(String namaFile, int lebar, int tinggi) {
        BufferedImage img = new BufferedImage(lebar, tinggi, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(CREAM);
        g.fillRect(0, 0, lebar, tinggi);
        int cw = lebar / 3;
        int ch = tinggi * 3 / 4;
        int x = (lebar - cw) / 2;
        int y = (tinggi - ch) / 2;
        g.setColor(INK);
        g.fillRoundRect(x, y, cw, ch, 18, 18);
        g.setColor(ORANGE);
        g.fillRect(x + 10, y + ch / 2, cw - 20, 6);
        g.setColor(PUTIH);
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        String teks = "dezkop!";
        int tw = g.getFontMetrics().stringWidth(teks);
        g.drawString(teks, (lebar - tw) / 2, y + ch / 2 - 14);
        g.setColor(ABU);
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        String kecil = namaFile == null ? "" : namaFile;
        int kw = g.getFontMetrics().stringWidth(kecil);
        g.drawString(kecil, (lebar - kw) / 2, tinggi - 14);
        g.dispose();
        return img;
    }
}
