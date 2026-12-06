// Package test sama dengan class aplikasi yang diperiksa.
package id.ac.laundry.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;


import static org.junit.jupiter.api.Assertions.*;

// Class ini mengumpulkan pengujian; assertion gagal jika perilaku tidak sesuai harapan.
class PelangganTest {
    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void menyimpanIdentitasDanAwalanNol() {
        String id = "CONTOH1";
        Pelanggan pelanggan = new Pelanggan(id, "  Tenyom  ", "081234567890");
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(id, pelanggan.getId());
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals("Tenyom", pelanggan.getNama());
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals("081234567890", pelanggan.getTelepon());
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals("+6281234567890", new Pelanggan(id, "Tenyom", "+6281234567890").getTelepon());
    }

    // JUnit mengulang skenario yang sama dengan beberapa input dari anotasi di bawah.
    @ParameterizedTest
    // Tambahkan null dan teks kosong sebagai kasus pengujian.
    @NullAndEmptySource
    // Daftar ini menyediakan input yang akan dicoba satu per satu.
    @ValueSource(strings = {" ", "\t"})
    void menolakNamaKosong(String nama) {
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> new Pelanggan("CONTOH1", nama, "081234567890"));
    }

    // JUnit mengulang skenario yang sama dengan beberapa input dari anotasi di bawah.
    @ParameterizedTest
    // Tambahkan null dan teks kosong sebagai kasus pengujian.
    @NullAndEmptySource
    // Daftar ini menyediakan input yang akan dicoba satu per satu.
    @ValueSource(strings = {"123", "08123456abc", "0812-3456", "1234567890123456"})
    void menolakTeleponTidakValid(String telepon) {
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> new Pelanggan("CONTOH1", "Ayu", telepon));
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void menolakIdNull() {
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> new Pelanggan(null, "Ayu", "081234567890"));
    }
}
