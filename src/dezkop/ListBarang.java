package dezkop;

import java.util.ArrayList;

/**
 * ListBarang — wadah katalog barang (collection).
 *
 * <p>Sesuai class diagram UAS: {@code barang : ArrayList<Barang>}.</p>
 *
 * @author Nabil Aulia Dika (solo)
 * @version 1.0
 */
public class ListBarang {

    /** Daftar barang di katalog. */
    private ArrayList<Barang> barang;

    /** Membuat katalog kosong. */
    public ListBarang() {
        this.barang = new ArrayList<>();
    }

    /**
     * Membuat katalog dari daftar yang sudah ada.
     *
     * @param barang daftar barang awal
     */
    public ListBarang(ArrayList<Barang> barang) {
        this.barang = barang;
    }

    public ArrayList<Barang> getBarang() {
        return barang;
    }

    public void setBarang(ArrayList<Barang> barang) {
        this.barang = barang;
    }

    /** Menambah barang ke katalog. */
    public void tambah(Barang barang) {
        this.barang.add(barang);
    }

    /** Menghapus barang dari katalog. */
    public void hapus(Barang barang) {
        this.barang.remove(barang);
    }

    /** Jumlah barang di katalog. */
    public int jumlah() {
        return barang.size();
    }

    /**
     * Mencari barang berdasarkan ID.
     *
     * @param id ID barang
     * @return barang yang cocok, atau null jika tidak ada
     */
    public Barang cariById(String id) {
        for (Barang b : barang) {
            if (b.getId().equals(id)) {
                return b;
            }
        }
        return null;
    }

    /**
     * Menyaring katalog berdasarkan kategori rasa.
     *
     * @param kategori kategori rasa, atau "SEMUA" untuk semua barang
     * @return daftar barang yang cocok
     */
    public ArrayList<Barang> saringKategori(String kategori) {
        if (kategori == null || kategori.equalsIgnoreCase("SEMUA")) {
            return new ArrayList<>(barang);
        }
        ArrayList<Barang> hasil = new ArrayList<>();
        for (Barang b : barang) {
            if (b.getKategori().equalsIgnoreCase(kategori)) {
                hasil.add(b);
            }
        }
        return hasil;
    }
}
