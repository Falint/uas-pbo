// Package mengelompokkan class; nama ini mengikuti susunan folder di dalam src/main/java.
package id.ac.laundry.model;

import java.math.BigDecimal;

// extends membuat layanan kiloan mewarisi state dan method bersama dari LayananLaundry.
public final class LayananKiloan extends LayananLaundry {
    public LayananKiloan(String nama, long tarif) {
        // super memanggil constructor induk untuk memvalidasi dan menyimpan nama serta tarif.
        super(nama, tarif);
    }

    // @Override menandai bahwa method ini mengisi method abstract dari LayananLaundry.
    @Override
    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public String getJenis() {
        return "KILOAN";
    }

    // @Override menandai bahwa method ini mengisi method abstract dari LayananLaundry.
    @Override
    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public String getSatuan() {
        return "kg";
    }

    // @Override menandai bahwa method ini mengisi method abstract dari LayananLaundry.
    @Override
    public long hitungBiaya(BigDecimal jumlah) {
        BigDecimal berat = jumlahPositif(jumlah);
        // compareTo membandingkan nilai; scale menunjukkan jumlah angka pecahan setelah nol belakang dibuang.
        if (berat.compareTo(BigDecimal.ONE) < 0 || berat.scale() > 2) {
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalArgumentException("Berat minimal 1 kg dan maksimal dua angka desimal.");
        }
        // Gunakan perkalian dan pembulatan dari induk, bukan menyalin rumus ke GUI.
        return kalikanTarif(berat);
    }
}
