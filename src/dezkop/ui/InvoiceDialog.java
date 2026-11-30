package dezkop.ui;

import dezkop.Invoice;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * InvoiceDialog — menampilkan invoice yang sudah diterbitkan admin.
 *
 * <p>Menampilkan teks struk invoice (monospace) dan bisa menyimpannya
 * sebagai file .txt di folder data/ ("invoice tercetak", langkah 7).</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class InvoiceDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    /**
     * Membuat dialog invoice.
     *
     * @param pemilik frame pemilik dialog
     * @param invoice invoice yang ditampilkan
     */
    public InvoiceDialog(JFrame pemilik, Invoice invoice) {
        super(pemilik, "Invoice " + invoice.getId(), true);
        setSize(520, 640);
        setLocationRelativeTo(pemilik);

        JPanel utama = new JPanel(new BorderLayout());
        utama.setBackground(Tema.CREAM);
        setContentPane(utama);

        JTextArea teks = new JTextArea(invoice.teksInvoice());
        teks.setFont(Tema.FONT_MONO);
        teks.setEditable(false);
        teks.setBackground(Color.WHITE);
        teks.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        utama.add(new JScrollPane(teks), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        bawah.setBackground(Tema.CREAM);
        JButton btnSimpan = Tema.buatTombol("SIMPAN .TXT", Tema.PUTIH, Tema.INK);
        JButton btnTutup = Tema.buatTombol("TUTUP", Tema.ORANGE, Color.WHITE);
        bawah.add(btnSimpan);
        bawah.add(btnTutup);
        utama.add(bawah, BorderLayout.SOUTH);

        btnSimpan.addActionListener(e -> {
            String namaFile = "invoice-" + invoice.getId().replaceAll("[^A-Za-z0-9-]", "-")
                    + ".txt";
            File f = new File("data", namaFile);
            try (FileWriter w = new FileWriter(f)) {
                w.write(invoice.teksInvoice());
                JOptionPane.showMessageDialog(this,
                        "Invoice disimpan ke " + f.getPath());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menyimpan invoice: " + ex.getMessage());
            }
        });
        btnTutup.addActionListener(e -> dispose());
    }
}
