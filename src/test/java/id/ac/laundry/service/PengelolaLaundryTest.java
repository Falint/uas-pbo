// Package test sama dengan class aplikasi yang diperiksa.
package id.ac.laundry.service;

import id.ac.laundry.model.*;
import id.ac.laundry.penyimpanan.DataLaundry;
import id.ac.laundry.penyimpanan.PenyimpananLaundry;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Class ini mengumpulkan pengujian; assertion gagal jika perilaku tidak sesuai harapan.
class PengelolaLaundryTest {
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final Memori penyimpanan = new Memori();

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void pelangganDanPencarianMenggunakanDataBersama() throws IOException {
        PengelolaLaundry pengelola = new PengelolaLaundry(penyimpanan);
        Pelanggan ayu = pengelola.tambahPelanggan("Ayu", "081234567890");
        pengelola.tambahPelanggan("Bima", "089876543210");
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(2, pengelola.cariPelanggan(" ").size());
        // Pastikan kedua referensi menunjuk objek yang sama, bukan hanya data yang mirip.
        assertSame(ayu, pengelola.cariPelanggan("AYU").getFirst());
        // Pastikan kedua referensi menunjuk objek yang sama, bukan hanya data yang mirip.
        assertSame(ayu, pengelola.cariPelanggan("081234").getFirst());
        // Skenario hanya lulus bila kondisi berikut bernilai true.
        assertTrue(pengelola.cariPelanggan("Tidak ada").isEmpty());
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(UnsupportedOperationException.class, () -> pengelola.cariPelanggan("").clear());
        // Pastikan nilainya berbeda; ID pelanggan yang berlainan tidak boleh sama.
        assertNotEquals(ayu.getId(), pengelola.cariPelanggan("Bima").getFirst().getId());
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void alurPesananDanPencarianSampaiSelesai() throws IOException {
        PengelolaLaundry pengelola = new PengelolaLaundry(penyimpanan);
        Pelanggan pelanggan = pengelola.tambahPelanggan("Ayu", "081234567890");
        // List.of membuat daftar awal yang tidak dapat diubah langsung.
        PesananLaundry pesanan = pengelola.buatPesanan(pelanggan.getId(), List.of(new ItemPesanan(pengelola.getLayanan().getFirst(), BigDecimal.TWO)));
        // Pastikan kedua referensi menunjuk objek yang sama, bukan hanya data yang mirip.
        assertSame(pelanggan, pesanan.getPelanggan());
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(14_000, pesanan.getTotal());
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(1, pengelola.cariPesanan("ayu").size());
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(1, pengelola.cariPesanan(pesanan.getId()).size());
        // Skenario hanya lulus bila kondisi berikut bernilai true.
        assertTrue(pengelola.cariPesanan("tidak ada").isEmpty());
        pengelola.prosesPesanan(pesanan.getId());
        pengelola.siapkanPesanan(pesanan.getId());
        pengelola.bayarPesanan(pesanan.getId(), 14_000);
        pengelola.selesaikanPesanan(pesanan.getId());
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(StatusPesanan.SELESAI, pengelola.cariPesanan("").getFirst().getStatus());
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> pengelola.prosesPesanan("CONTOH1"));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class,
                () -> pengelola.buatPesanan("CONTOH1", List.of(new ItemPesanan(pengelola.getLayanan().getFirst(), BigDecimal.ONE))));
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void gagalSimpanTidakMengubahDataAktifAtauPembayaran() throws IOException {
        PengelolaLaundry pengelola = new PengelolaLaundry(penyimpanan);
        Pelanggan pelanggan = pengelola.tambahPelanggan("Ayu", "081234567890");
        // List.of membuat daftar awal yang tidak dapat diubah langsung.
        PesananLaundry awal = pengelola.buatPesanan(pelanggan.getId(), List.of(new ItemPesanan(pengelola.getLayanan().getFirst(), BigDecimal.ONE)));
        penyimpanan.gagal = true;
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IOException.class, () -> pengelola.tambahPelanggan("Bima", "089876543210"));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IOException.class, () -> pengelola.bayarPesanan(awal.getId(), 7_000));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IOException.class, () -> pengelola.prosesPesanan(awal.getId()));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IOException.class,
                () -> pengelola.buatPesanan(pelanggan.getId(), awal.getItems()));
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(1, pengelola.cariPelanggan("").size());
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(1, pengelola.cariPesanan("").size());
        // Pastikan kedua referensi menunjuk objek yang sama, bukan hanya data yang mirip.
        assertSame(awal, pengelola.cariPesanan("").getFirst());
        assertFalse(awal.isLunas());
        penyimpanan.gagal = false;
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(StatusPesanan.DIPROSES, pengelola.prosesPesanan(awal.getId()).getStatus());
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void idDuplikatDanReferensiTidakSahDitolakSaatMuat() {
        Pelanggan pelanggan = new Pelanggan("CONTOH1", "Ayu", "081234567890");
        // List.of membuat daftar awal yang tidak dapat diubah langsung.
        penyimpanan.data = new DataLaundry(List.of(pelanggan, pelanggan), List.of());
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IOException.class, () -> new PengelolaLaundry(penyimpanan));
        // List.of membuat daftar awal yang tidak dapat diubah langsung.
        PesananLaundry pesanan = new PesananLaundry("CONTOH1", pelanggan, List.of(
                new ItemPesanan(new LayananKiloan("Cuci", 7_000), BigDecimal.ONE)), Instant.now());
        // List.of membuat daftar awal yang tidak dapat diubah langsung.
        penyimpanan.data = new DataLaundry(List.of(), List.of(pesanan));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IOException.class, () -> new PengelolaLaundry(penyimpanan));
        // List.of membuat daftar awal yang tidak dapat diubah langsung.
        penyimpanan.data = new DataLaundry(List.of(pelanggan), List.of(pesanan, pesanan));
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IOException.class, () -> new PengelolaLaundry(penyimpanan));
    }

    private static final class Memori implements PenyimpananLaundry {
        private DataLaundry data = DataLaundry.kosong();
        private boolean gagal;
        // Anotasi ini memastikan method berikut mengganti method dari class induk atau interface.
        @Override
        public DataLaundry muat() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return data;
        }
        // Anotasi ini memastikan method berikut mengganti method dari class induk atau interface.
        @Override
        public void simpan(DataLaundry baru) throws IOException {
            if (gagal) {
                // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
                throw new IOException("Simulasi disk gagal.");
            }
            data = baru;
        }
        // Anotasi ini memastikan method berikut mengganti method dari class induk atau interface.
        @Override
        public void close() {}
    }
}
