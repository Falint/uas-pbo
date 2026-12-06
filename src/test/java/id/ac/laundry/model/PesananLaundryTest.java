// Package test sama dengan class aplikasi yang diperiksa.
package id.ac.laundry.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Class ini mengumpulkan pengujian; assertion gagal jika perilaku tidak sesuai harapan.
class PesananLaundryTest {
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final Instant waktu = Instant.parse("2026-11-27T12:00:00Z");
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final Pelanggan pelanggan = new Pelanggan("CONTOH1", "Ayu", "081234567890");

    private PesananLaundry pesanan() {
        return new PesananLaundry("CONTOH1", pelanggan, List.of(
                new ItemPesanan(new LayananKiloan("Cuci", 7_000), new BigDecimal("3")),
                new ItemPesanan(new LayananSatuan("Selimut", 20_000), BigDecimal.TWO)), waktu);
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void totalCampuranDanRelasiPelangganBenar() {
        PesananLaundry pesanan = pesanan();
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(61_000, pesanan.getTotal());
        // Pastikan kedua referensi menunjuk objek yang sama, bukan hanya data yang mirip.
        assertSame(pelanggan, pesanan.getPelanggan());
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(StatusPesanan.DITERIMA, pesanan.getStatus());
        assertFalse(pesanan.isLunas());
        // API pembayaran mengembalikan null sampai pembayaran dicatat.
        assertNull(pesanan.getPembayaran());
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void collectionInternalTerlindungiDanPesananKosongDitolak() {
        ArrayList<ItemPesanan> items = new ArrayList<>(pesanan().getItems());
        PesananLaundry pesanan = new PesananLaundry("CONTOH1", pelanggan, items, waktu);
        items.clear();
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(2, pesanan.getItems().size());
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(UnsupportedOperationException.class, () -> pesanan.getItems().clear());
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class,
                () -> new PesananLaundry("CONTOH1", pelanggan, List.of(), waktu));
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void alurLengkapTidakMengubahVersiLama() {
        PesananLaundry awal = pesanan();
        PesananLaundry proses = awal.proses();
        PesananLaundry siap = proses.siapkan();
        PesananLaundry lunas = siap.bayar("BYR1", 61_000, waktu.plusSeconds(60));
        PesananLaundry selesai = lunas.selesaikan();
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(StatusPesanan.DITERIMA, awal.getStatus());
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(StatusPesanan.DIPROSES, proses.getStatus());
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(StatusPesanan.SELESAI, selesai.getStatus());
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(61_000, selesai.getPembayaran().getNominal());
        // Pemeriksaan boolean dan objek pembayaran harus menunjukkan keadaan yang sama.
        assertTrue(selesai.isLunas());
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(awal.getId(), selesai.getId());
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalStateException.class, () -> selesai.selesaikan());
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalStateException.class, () -> selesai.proses());
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void pembayaranBolehDiAwalTetapiTidakBerulangAtauSalah() {
        PesananLaundry awal = pesanan();
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> awal.bayar("BYR1", 60_999, waktu));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> awal.bayar("BYR1", 61_001, waktu));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> awal.bayar("BYR1", 0, waktu));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> awal.bayar("BYR1", 61_000, waktu.minusSeconds(1)));
        PesananLaundry lunas = awal.bayar("BYR1", 61_000, waktu);
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalStateException.class, () -> lunas.bayar("BYR1", 61_000, waktu));
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(StatusPesanan.SELESAI, lunas.proses().siapkan().selesaikan().getStatus());
        assertFalse(awal.isLunas());
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void statusTidakBolehMelompatDanPengambilanHarusLunas() {
        PesananLaundry awal = pesanan();
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalStateException.class, () -> awal.siapkan());
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalStateException.class, () -> awal.selesaikan());
        PesananLaundry siap = awal.proses().siapkan();
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalStateException.class, () -> siap.selesaikan());
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(StatusPesanan.SIAP_DIAMBIL, siap.getStatus());
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void totalOverflowDanStatePulihanTidakValidDitolak() {
        ItemPesanan besar = new ItemPesanan(new LayananSatuan("Besar", Long.MAX_VALUE), BigDecimal.ONE);
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> new PesananLaundry(
                "CONTOH1", pelanggan, List.of(besar, besar), waktu));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> PesananLaundry.pulihkan(
                "CONTOH1", pelanggan, pesanan().getItems(), waktu, StatusPesanan.SELESAI, null));
    }
}
