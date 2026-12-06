// Package mengelompokkan class; nama ini mengikuti susunan folder di dalam src/main/java.
package id.ac.laundry.penyimpanan;

import id.ac.laundry.model.Pelanggan;
import id.ac.laundry.model.PesananLaundry;
import java.util.List;

// Wadah seluruh data aplikasi yang akan disimpan bersama dalam satu file.
public final class DataLaundry {
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final List<Pelanggan> pelanggan;
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final List<PesananLaundry> pesanan;

    public DataLaundry(List<Pelanggan> pelanggan, List<PesananLaundry> pesanan) {
        // Salin daftar agar pemanggil tidak bisa mengubah isi data dari luar.
        this.pelanggan = List.copyOf(pelanggan);
        // Simpan nilai ke field pesanan milik objek ini.
        this.pesanan = List.copyOf(pesanan);
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public List<Pelanggan> getPelanggan() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return pelanggan;
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public List<PesananLaundry> getPesanan() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return pesanan;
    }

    // static berarti method dapat dipanggil tanpa membuat objek terlebih dahulu.
    public static DataLaundry kosong() {
        return new DataLaundry(List.of(), List.of());
    }
}
