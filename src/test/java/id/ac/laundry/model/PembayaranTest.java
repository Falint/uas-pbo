// Package test sama dengan class aplikasi yang diperiksa.
package id.ac.laundry.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

// Class ini mengumpulkan pengujian; assertion gagal jika perilaku tidak sesuai harapan.
class PembayaranTest {
    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void nominalWaktuDanIdentitasTerjaga() {
        String id = "CONTOH1";
        Instant waktu = Instant.parse("2026-11-27T12:00:00Z");
        Pembayaran bayar = new Pembayaran(id, 21_000, waktu);
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(id, bayar.getId());
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(21_000, bayar.getNominal());
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(waktu, bayar.getWaktu());
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> new Pembayaran(id, 0, waktu));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> new Pembayaran(id, -1, waktu));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> new Pembayaran(null, 1, waktu));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> new Pembayaran(id, 1, null));
    }
}
