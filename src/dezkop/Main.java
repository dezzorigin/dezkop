package dezkop;

import java.util.ArrayList;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main — titik masuk aplikasi dezkop!.
 *
 * <p>Sesuai class diagram UAS: field {@code akun : Akun} dan
 * {@code driverAkun : Driver}, serta method {@code login : void} di
 * compartment terpisah. Alur: inisialisasi data → tampilkan jendela login →
 * setelah login berhasil, buat Driver yang sesuai (AdminDriver atau
 * CustomerDriver) lalu jalankan.</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class Main {

    /** Akun yang sedang login. */
    private Akun akun;

    /** Driver untuk akun yang sedang login. */
    private Driver driverAkun;

    /**
     * Menampilkan jendela login. Setelah login berhasil, akun dan driver
     * diisi lalu driver dijalankan.
     */
    public void login() {
        dezkop.ui.LoginFrame frame = new dezkop.ui.LoginFrame(akunLogin -> {
            this.akun = akunLogin;
            ArrayList<Barang> daftarBarang = DataStore.muatBarang();
            if (akunLogin instanceof Admin) {
                ArrayList<Transaksi> daftarTransaksi =
                        DataStore.muatTransaksi(daftarBarang, DataStore.muatAkun());
                driverAkun = new AdminDriver((Admin) akunLogin,
                        new ListBarang(daftarBarang), daftarTransaksi);
            } else {
                driverAkun = new CustomerDriver((Customer) akunLogin,
                        new ListBarang(daftarBarang));
            }
            driverAkun.jalankan();
        });
        frame.setVisible(true);
    }

    public Akun getAkun() {
        return akun;
    }

    public Driver getDriverAkun() {
        return driverAkun;
    }

    /**
     * Titik masuk aplikasi.
     *
     * @param args argumen baris perintah (tidak dipakai)
     */
    public static void main(String[] args) {
        DataStore.inisialisasi();
        // Nimbus: tampilan widget modern bawaan JDK (tombol membulat,
        // field/tabel lebih halus) — ganti Look & Feel sistem yang
        // tampilannya kaku ala Windows 7. Tanpa dependensi eksternal.
        boolean nimbus = false;
        try {
            for (UIManager.LookAndFeelInfo info
                    : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    nimbus = true;
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Nimbus tidak tersedia: " + e.getMessage());
        }
        if (!nimbus) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("Look and feel sistem tidak tersedia, pakai default.");
            }
        }
        Main app = new Main();
        SwingUtilities.invokeLater(app::login);
    }
}
