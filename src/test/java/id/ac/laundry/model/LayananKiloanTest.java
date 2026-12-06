// Package test sama dengan class aplikasi yang diperiksa.
package id.ac.laundry.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

// Class ini mengumpulkan pengujian; assertion gagal jika perilaku tidak sesuai harapan.
class LayananKiloanTest {
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final LayananLaundry layanan = new LayananKiloan("Cuci", 7_000);

    // JUnit mengulang skenario yang sama dengan beberapa input dari anotasi di bawah.
    @ParameterizedTest
    // Setiap baris memasangkan input dengan hasil yang diharapkan.
    @CsvSource({"1,7000", "3,21000", "1.25,8750", "1.000,7000"})
    void menghitungMelaluiKontrakInduk(String berat, long hasil) {
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(hasil, layanan.hitungBiaya(new BigDecimal(berat)));
    }

    // JUnit mengulang skenario yang sama dengan beberapa input dari anotasi di bawah.
    @ParameterizedTest
    // Daftar ini menyediakan input yang akan dicoba satu per satu.
    @ValueSource(strings = {"0", "-1", "0.99", "1.001"})
    void menolakBeratTidakSah(String berat) {
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> layanan.hitungBiaya(new BigDecimal(berat)));
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void pembulatanHalfUpDanOverflow() {
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(10_502, new LayananKiloan("Cuci", 7_001).hitungBiaya(new BigDecimal("1.5")));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class,
                () -> new LayananKiloan("Cuci", Long.MAX_VALUE).hitungBiaya(new BigDecimal("2")));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> layanan.hitungBiaya(null));
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void menolakTarifDanNamaTidakSah() {
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> new LayananKiloan("Cuci", 0));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> new LayananKiloan("Cuci", -1));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> new LayananKiloan(" ", 7_000));
    }
}
