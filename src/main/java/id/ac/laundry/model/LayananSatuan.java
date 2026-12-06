// Package mengelompokkan class; nama ini mengikuti susunan folder di dalam src/main/java.
package id.ac.laundry.model;

import java.math.BigDecimal;

// Layanan satuan memakai kontrak induk yang sama, tetapi mempunyai aturan jumlah sendiri.
public final class LayananSatuan extends LayananLaundry {
    public LayananSatuan(String nama, long tarif) {
        // Constructor induk memeriksa nama dan tarif yang dipakai layanan ini.
        super(nama, tarif);
    }

    // @Override menandai bahwa method ini mengisi method abstract dari LayananLaundry.
    @Override
    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public String getJenis() {
        return "SATUAN";
    }

    // @Override menandai bahwa method ini mengisi method abstract dari LayananLaundry.
    @Override
    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public String getSatuan() {
        return "pcs";
    }

    // @Override menandai bahwa method ini mengisi method abstract dari LayananLaundry.
    @Override
    public long hitungBiaya(BigDecimal jumlah) {
        BigDecimal banyak = jumlahPositif(jumlah);
        // Pecahan bermakna tidak boleh ada; 2.0 sah, sedangkan 2.1 ditolak.
        if (banyak.scale() > 0) {
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalArgumentException("Jumlah satuan harus bilangan bulat positif.");
        }
        return kalikanTarif(banyak);
    }
}
