package dezkop;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Keranjang belanja pelanggan.
 *
 * <p>Sesuai class diagram UAS: {@code barang : ArrayList<Barang>}.
 * Satu salinan barang di list = 1 unit; membeli 3 unit berarti barang yang
 * sama muncul 3 kali. Method {@link #getItemUnik()} mengelompokkan salinan
 * menjadi pasangan barang-jumlah untuk ditampilkan di UI.</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class Keranjang {

    /** Isi keranjang; salinan ganda berarti jumlah lebih dari satu. */
    private ArrayList<Barang> barang;

    /** Membuat keranjang kosong. */
    public Keranjang() {
        this.barang = new ArrayList<>();
    }

    public ArrayList<Barang> getBarang() {
        return barang;
    }

    public void setBarang(ArrayList<Barang> barang) {
        this.barang = barang;
    }

    /**
     * Menambah barang ke keranjang sebanyak jumlah yang diminta.
     *
     * @param barang barang yang ditambah
     * @param jumlah jumlah unit
     */
    public void tambah(Barang barang, int jumlah) {
        for (int i = 0; i < jumlah; i++) {
            this.barang.add(barang);
        }
    }

    /** Menghapus semua salinan barang dari keranjang. */
    public void hapusSemua(Barang barang) {
        this.barang.removeIf(b -> b.getId().equals(barang.getId()));
    }

    /** Mengosongkan keranjang. */
    public void kosongkan() {
        barang.clear();
    }

    /** Apakah keranjang kosong. */
    public boolean isKosong() {
        return barang.isEmpty();
    }

    /** Jumlah total unit di keranjang. */
    public int getJumlahTotal() {
        return barang.size();
    }

    /**
     * Jumlah unit satu barang di keranjang.
     *
     * @param barang barang yang dihitung
     * @return jumlah unitnya
     */
    public int getJumlah(Barang barang) {
        int jumlah = 0;
        for (Barang b : this.barang) {
            if (b.getId().equals(barang.getId())) {
                jumlah++;
            }
        }
        return jumlah;
    }

    /** Total harga seluruh isi keranjang (Rupiah). */
    public int getTotalHarga() {
        int total = 0;
        for (Barang b : barang) {
            total += b.getHarga();
        }
        return total;
    }

    /**
     * Isi keranjang yang sudah dikelompokkan: satu barang unik dengan
     * jumlahnya, urutan sesuai pertama kali ditambah.
     *
     * @return map barang unik ke jumlah unit
     */
    public Map<Barang, Integer> getItemUnik() {
        Map<Barang, Integer> hasil = new LinkedHashMap<>();
        for (Barang b : barang) {
            hasil.put(b, hasil.getOrDefault(b, 0) + 1);
        }
        return hasil;
    }
}
