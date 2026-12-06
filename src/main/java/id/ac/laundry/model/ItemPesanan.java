// Package mengelompokkan class; nama ini mengikuti susunan folder di dalam src/main/java.
package id.ac.laundry.model;

import java.math.BigDecimal;

// Satu item adalah satu layanan dengan berat atau jumlah tertentu dalam pesanan.
public final class ItemPesanan {
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final LayananLaundry layanan;
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final BigDecimal jumlah;
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final long subtotal;

    public ItemPesanan(LayananLaundry layanan, BigDecimal jumlah) {
        // Tolak null sebelum data tersebut dipakai oleh objek.
        if (layanan == null) {
            throw new IllegalArgumentException("Layanan wajib dipilih.");
        }
        this.layanan = layanan;
        // Polymorphism: Java memilih override kiloan atau satuan sesuai objek layanan.
        this.subtotal = layanan.hitungBiaya(jumlah);
        // Jumlah disimpan dalam bentuk ringkas, misalnya 1.250 menjadi 1.25.
        this.jumlah = jumlah.stripTrailingZeros();
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public LayananLaundry getLayanan() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return layanan;
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public BigDecimal getJumlah() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return jumlah;
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public long getSubtotal() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return subtotal;
    }
}
