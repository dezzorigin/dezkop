package dezkop.ui;

import dezkop.Akun;
import dezkop.DataStore;
import dezkop.LoginGagalException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * LoginFrame — jendela login dezkop!.
 *
 * <p>Header memakai gambar hero + panel brand hitam dengan logo "dezkop!".
 * Setelah login berhasil, akun diteruskan ke callback (di {@link dezkop.Main})
 * untuk dibuatkan Driver yang sesuai.</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JLabel lblError = new JLabel(" ");

    /**
     * Membuat jendela login.
     *
     * @param saatSukses callback yang dipanggil dengan akun yang berhasil login
     */
    public LoginFrame(Consumer<Akun> saatSukses) {
        super("dezkop! — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(560, 690);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel utama = new JPanel(new BorderLayout());
        utama.setBackground(Tema.CREAM);
        setContentPane(utama);

        // Hero banner.
        JLabel hero = new JLabel(Tema.muatGambar("hero.png", 560, 187));
        hero.setPreferredSize(new Dimension(560, 187));
        utama.add(hero, BorderLayout.NORTH);

        // Panel brand hitam.
        JPanel brand = new JPanel();
        brand.setBackground(Tema.INK);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        JLabel logo = Tema.labelLogo(44);
        logo.setAlignmentX(LEFT_ALIGNMENT);
        JLabel tagline = new JLabel("COLD BREW ARABIKA GAYO  •  DISEDUH 18 JAM");
        tagline.setFont(Tema.FONT_MONO);
        tagline.setForeground(new Color(0xF5, 0xEF, 0xE6));
        tagline.setAlignmentX(LEFT_ALIGNMENT);
        brand.add(logo);
        brand.add(Box.createVerticalStrut(6));
        brand.add(tagline);

        // Garis oranye + 3 chip varian (isi ruang kosong + preview katalog).
        brand.add(Box.createVerticalStrut(14));
        JPanel garis = new JPanel();
        garis.setBackground(Tema.ORANGE);
        garis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        garis.setAlignmentX(LEFT_ALIGNMENT);
        brand.add(garis);
        brand.add(Box.createVerticalStrut(12));

        JPanel varian = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        varian.setBackground(Tema.INK);
        varian.setAlignmentX(LEFT_ALIGNMENT);
        String[][] daftarVarian = {
            {"ORIGINAL BLACK", "Rp28.000"},
            {"GULA AREN", "Rp32.000"},
            {"VANILLA", "Rp32.000"},
        };
        for (String[] item : daftarVarian) {
            JPanel chip = new JPanel();
            chip.setLayout(new BoxLayout(chip, BoxLayout.Y_AXIS));
            chip.setBackground(Tema.INK);
            chip.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0x3A, 0x35, 0x2E)),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            JLabel nama = new JLabel(item[0]);
            nama.setFont(Tema.FONT_MONO);
            nama.setForeground(new Color(0xF5, 0xEF, 0xE6));
            JLabel harga = new JLabel(item[1]);
            harga.setFont(Tema.FONT_MONO);
            harga.setForeground(Tema.ORANGE);
            chip.add(nama);
            chip.add(Box.createVerticalStrut(2));
            chip.add(harga);
            varian.add(chip);
        }
        brand.add(varian);

        JLabel spek = new JLabel("BATCH 01  •  48 KALENG / VARIAN  •  KIRIM DARI BANDA ACEH");
        spek.setFont(Tema.FONT_MONO);
        spek.setForeground(new Color(0x9A, 0x93, 0x88));
        spek.setAlignmentX(LEFT_ALIGNMENT);
        brand.add(Box.createVerticalStrut(10));
        brand.add(spek);

        utama.add(brand, BorderLayout.CENTER);

        // Form login.
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Tema.CREAM);
        form.setBorder(BorderFactory.createEmptyBorder(20, 40, 8, 40));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblJudul = new JLabel("MASUK KE TOKO");
        lblJudul.setFont(Tema.FONT_SUBJUDUL);
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        form.add(lblJudul, c);

        c.gridwidth = 1;
        c.gridy = 1;
        form.add(new JLabel("USERNAME"), c);
        c.gridx = 1;
        txtUsername.setFont(Tema.FONT_BODY);
        form.add(txtUsername, c);

        c.gridx = 0;
        c.gridy = 2;
        form.add(new JLabel("PASSWORD"), c);
        c.gridx = 1;
        txtPassword.setFont(Tema.FONT_BODY);
        form.add(txtPassword, c);

        lblError.setForeground(Color.RED);
        lblError.setFont(Tema.FONT_BODY);
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        form.add(lblError, c);

        JButton btnMasuk = Tema.buatTombol("MASUK  →", Tema.ORANGE, Color.WHITE);
        btnMasuk.setFont(Tema.FONT_SUBJUDUL);
        c.gridy = 4;
        form.add(btnMasuk, c);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBackground(Tema.CREAM);
        bawah.add(form, BorderLayout.CENTER);

        JLabel demo = new JLabel(
                "<html><center>AKUN DEMO — admin / admin123 (Admin)<br>"
                + "pelanggan / pelanggan123 (Pelanggan)</center></html>",
                SwingConstants.CENTER);
        demo.setFont(Tema.FONT_MONO);
        demo.setForeground(Tema.ABU);
        demo.setBorder(BorderFactory.createEmptyBorder(4, 10, 18, 10));
        bawah.add(demo, BorderLayout.SOUTH);

        utama.add(bawah, BorderLayout.SOUTH);

        Runnable cobaLogin = () -> {
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword());
            if (username.isEmpty() || password.isEmpty()) {
                lblError.setText("Username dan password wajib diisi.");
                return;
            }
            try {
                Akun akun = DataStore.login(username, password);
                dispose();
                saatSukses.accept(akun);
            } catch (LoginGagalException e) {
                lblError.setText(e.getMessage());
            }
        };
        btnMasuk.addActionListener(e -> cobaLogin.run());
        getRootPane().setDefaultButton(btnMasuk);
    }
}
