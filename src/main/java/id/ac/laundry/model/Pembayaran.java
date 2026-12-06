// Package mengelompokkan class; nama ini mengikuti susunan folder di dalam src/main/java.
package id.ac.laundry.model;

import java.time.Instant;

// Catatan satu pembayaran yang sah; nominal dan waktunya tidak bisa diganti sesudah dibuat.
public final class Pembayaran {
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final String id;
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final long nominal;
    // Instant mewakili satu titik waktu yang tidak bergantung zona waktu tampilan.
    private final Instant waktu;

    public Pembayaran(String id, long nominal, Instant waktu) {
        // Tolak null sebelum data tersebut dipakai oleh objek.
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID pembayaran wajib diisi.");
        }
        this.id = id;
        if (nominal <= 0) {
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalArgumentException("Nominal pembayaran harus lebih dari nol.");
        }
        // Simpan nilai ke field nominal milik objek ini.
        this.nominal = nominal;
        // Tolak null sebelum data tersebut dipakai oleh objek.
        if (waktu == null) {
            throw new IllegalArgumentException("Waktu pembayaran wajib diisi.");
        }
        this.waktu = waktu;
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public String getId() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return id;
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public long getNominal() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return nominal;
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public Instant getWaktu() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return waktu;
    }
}
