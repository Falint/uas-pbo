// Package test sama dengan class aplikasi yang diperiksa.
package id.ac.laundry.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

// Class ini mengumpulkan pengujian; assertion gagal jika perilaku tidak sesuai harapan.
class LayananSatuanTest {
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final LayananLaundry layanan = new LayananSatuan("Selimut", 20_000);

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void menghitungJumlahBulatLewatKontrakInduk() {
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(40_000, layanan.hitungBiaya(new BigDecimal("2")));
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(40_000, layanan.hitungBiaya(new BigDecimal("2.0")));
    }

    // JUnit mengulang skenario yang sama dengan beberapa input dari anotasi di bawah.
    @ParameterizedTest
    // Daftar ini menyediakan input yang akan dicoba satu per satu.
    @ValueSource(strings = {"0", "-2", "0.5", "2.1"})
    void menolakJumlahTidakSah(String jumlah) {
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> layanan.hitungBiaya(new BigDecimal(jumlah)));
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void menolakTarifNullDanOverflow() {
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> new LayananSatuan("Selimut", 0));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> layanan.hitungBiaya(null));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class,
                () -> new LayananSatuan("Selimut", Long.MAX_VALUE).hitungBiaya(BigDecimal.TWO));
    }
}
