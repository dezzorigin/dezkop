package dezkop;

/**
 * Pengecualian saat login gagal (username tidak ada atau password salah).
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class LoginGagalException extends Exception {

    /**
     * Membuat pengecualian dengan pesan.
     *
     * @param pesan penjelasan kegagalan login
     */
    public LoginGagalException(String pesan) {
        super(pesan);
    }
}
