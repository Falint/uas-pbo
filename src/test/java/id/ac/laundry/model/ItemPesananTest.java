// Package test sama dengan class aplikasi yang diperiksa.
package id.ac.laundry.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

// Class ini mengumpulkan pengujian; assertion gagal jika perilaku tidak sesuai harapan.
class ItemPesananTest {
    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void menyimpanTarifDanSubtotalYangDisepakati() {
        LayananLaundry lama = new LayananKiloan("Cuci", 7_000);
        ItemPesanan item = new ItemPesanan(lama, new BigDecimal("1.25"));
        LayananLaundry baru = new LayananKiloan("Cuci", 9_000);
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(8_750, item.getSubtotal());
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(7_000, item.getLayanan().getTarif());
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(11_250, baru.hitungBiaya(item.getJumlah()));
        // Pastikan kedua referensi menunjuk objek yang sama, bukan hanya data yang mirip.
        assertSame(lama, item.getLayanan());
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void itemTidakSahTidakBisaDibentuk() {
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> new ItemPesanan(null, BigDecimal.ONE));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class,
                () -> new ItemPesanan(new LayananSatuan("Selimut", 20_000), new BigDecimal("1.5")));
    }
}
