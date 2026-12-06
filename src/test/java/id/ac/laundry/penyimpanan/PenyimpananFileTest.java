// Package test sama dengan class aplikasi yang diperiksa.
package id.ac.laundry.penyimpanan;

import id.ac.laundry.model.*;
import id.ac.laundry.service.PengelolaLaundry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Class ini mengumpulkan pengujian; assertion gagal jika perilaku tidak sesuai harapan.
class PenyimpananFileTest {
    // JUnit menyediakan folder sementara; test tidak menyentuh data laundry pengguna.
    @TempDir Path direktori;

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void dataDemoYangDibagikanValid() throws IOException {
        Files.copy(Path.of("docs", "data-demo.json"), direktori.resolve("laundry.json"));
        // Resource dalam kurung ditutup otomatis sesudah blok selesai, termasuk ketika test gagal.
        try (PenyimpananFile file = new PenyimpananFile(direktori)) {
            PengelolaLaundry pengelola = new PengelolaLaundry(file);
            // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
            assertEquals(2, pengelola.cariPelanggan("").size());
            // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
            assertEquals(2, pengelola.cariPesanan("").size());
            // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
            assertEquals(48_750, pengelola.cariPesanan("Ayu").getFirst().getTotal());
            // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
            assertEquals(StatusPesanan.SIAP_DIAMBIL, pengelola.cariPesanan("Bima").getFirst().getStatus());
        }
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void simpanMuatDanRestartMenjagaIdentitasHargaStatusPembayaran() throws IOException {
        String id;
        // Resource dalam kurung ditutup otomatis sesudah blok selesai, termasuk ketika test gagal.
        try (PenyimpananFile file = new PenyimpananFile(direktori)) {
            // Skenario hanya lulus bila kondisi berikut bernilai true.
            assertTrue(file.muat().getPelanggan().isEmpty());
            PengelolaLaundry pengelola = new PengelolaLaundry(file);
            Pelanggan pelanggan = pengelola.tambahPelanggan("Ayu <&> Indonesia", "081234567890");
            // List.of membuat daftar awal yang tidak dapat diubah langsung.
            PesananLaundry pesanan = pengelola.buatPesanan(pelanggan.getId(), List.of(
                    new ItemPesanan(new LayananKiloan("Tarif lama", 6_000), new BigDecimal("1.25")),
                    new ItemPesanan(pengelola.getLayanan().getLast(), BigDecimal.ONE)));
            id = pesanan.getId();
            pengelola.bayarPesanan(pesanan.getId(), 27_500);
            pengelola.prosesPesanan(pesanan.getId());
            pengelola.siapkanPesanan(pesanan.getId());
            pengelola.selesaikanPesanan(pesanan.getId());
        }
        // Resource dalam kurung ditutup otomatis sesudah blok selesai, termasuk ketika test gagal.
        try (PenyimpananFile file = new PenyimpananFile(direktori)) {
            DataLaundry pulih = file.muat();
            PesananLaundry pesanan = pulih.getPesanan().getFirst();
            // Pastikan kedua referensi menunjuk objek yang sama, bukan hanya data yang mirip.
            assertSame(pulih.getPelanggan().getFirst(), pesanan.getPelanggan());
            // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
            assertEquals("Ayu <&> Indonesia", pesanan.getPelanggan().getNama());
            // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
            assertEquals("081234567890", pesanan.getPelanggan().getTelepon());
            // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
            assertEquals(id, pesanan.getId());
            // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
            assertEquals(6_000, pesanan.getItems().getFirst().getLayanan().getTarif());
            // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
            assertEquals(27_500, pesanan.getTotal());
            // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
            assertEquals(27_500, pesanan.getPembayaran().getNominal());
            // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
            assertEquals(StatusPesanan.SELESAI, pesanan.getStatus());
            // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
            PengelolaLaundry pengelola = new PengelolaLaundry(file);
            assertEquals(1, pengelola.cariPesanan("").size());
            // Setelah restart, ID baru harus melewati nomor yang sudah tersimpan.
            Pelanggan baru = pengelola.tambahPelanggan("Bima", "089876543210");
            assertEquals("PLG2", baru.getId());
            PesananLaundry pesananBaru = pengelola.buatPesanan(baru.getId(), pesanan.getItems());
            assertEquals("PES2", pesananBaru.getId());
            PesananLaundry lunas = pengelola.bayarPesanan(pesananBaru.getId(), pesananBaru.getTotal());
            assertEquals("BYR2", lunas.getPembayaran().getId());
        }
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void fileRusakDanVersiSalahTidakDitimpa() throws IOException {
        // Resource dalam kurung ditutup otomatis sesudah blok selesai, termasuk ketika test gagal.
        try (PenyimpananFile file = new PenyimpananFile(direktori)) {
            Path target = direktori.resolve("laundry.json");
            // Periksa setiap elemen daftar satu per satu.
            for (String rusak : List.of("{broken", "null", "{\"versi\":2,\"pelanggan\":[],\"pesanan\":[]}",
                    "{\"versi\":1,\"versi\":1,\"pelanggan\":[],\"pesanan\":[]}",
                    "{\"versi\":1,\"pelanggan\":[],\"pesanan\":[]} {}")) {
                // Tulis data uji ke folder sementara untuk memeriksa perilaku pembacaan atau kegagalan.
                Files.writeString(target, rusak);
                // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
                assertThrows(IOException.class, () -> file.muat());
                // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
                assertEquals(rusak, Files.readString(target));
            }
        }
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void idDuplikatReferensiHilangDanJenisTidakDikenalDitolak() throws IOException {
        // Resource dalam kurung ditutup otomatis sesudah blok selesai, termasuk ketika test gagal.
        try (PenyimpananFile file = new PenyimpananFile(direktori)) {
            PengelolaLaundry pengelola = new PengelolaLaundry(file);
            Pelanggan pelanggan = pengelola.tambahPelanggan("Ayu", "081234567890");
            pengelola.buatPesanan(pelanggan.getId(), List.of(new ItemPesanan(pengelola.getLayanan().getFirst(), BigDecimal.ONE)));
            Path target = direktori.resolve("laundry.json");
            String asli = Files.readString(target);
            // Tulis data uji ke folder sementara untuk memeriksa perilaku pembacaan atau kegagalan.
            Files.writeString(target, asli.replace("KILOAN", "TIDAK_ADA"));
            // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
            assertThrows(IOException.class, () -> file.muat());
            // Tulis data uji ke folder sementara untuk memeriksa perilaku pembacaan atau kegagalan.
            Files.writeString(target, asli.replace("DITERIMA", "SELESAI"));
            // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
            assertThrows(IOException.class, () -> file.muat());
            // Tulis data uji ke folder sementara untuk memeriksa perilaku pembacaan atau kegagalan.
            Files.writeString(target, asli.replace("\"pelangganId\" : \"" + pelanggan.getId(),
                    "\"pelangganId\" : \"00000000-0000-0000-0000-000000000000"));
            // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
            assertThrows(IOException.class, () -> file.muat());
            int start = asli.indexOf('{', asli.indexOf("\"pelanggan\""));
            int end = asli.indexOf('}', start) + 1;
            String duplikat = asli.substring(0, end) + "," + asli.substring(start, end) + asli.substring(end);
            // Tulis data uji ke folder sementara untuk memeriksa perilaku pembacaan atau kegagalan.
            Files.writeString(target, duplikat);
            // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
            assertThrows(IOException.class, () -> file.muat());
        }
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void penggantianGagalMenjagaTargetDanMembersihkanTemporaryFile() throws IOException {
        // Resource dalam kurung ditutup otomatis sesudah blok selesai, termasuk ketika test gagal.
        try (PenyimpananFile file = new PenyimpananFile(direktori)) {
            Path target = Files.createDirectory(direktori.resolve("laundry.json"));
            // Tulis data uji ke folder sementara untuk memeriksa perilaku pembacaan atau kegagalan.
            Files.writeString(target.resolve("jangan-hilang.txt"), "data lama");
            // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
            assertThrows(IOException.class, () -> file.simpan(DataLaundry.kosong()));
            // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
            assertEquals("data lama", Files.readString(target.resolve("jangan-hilang.txt")));
            // Resource dalam kurung ditutup otomatis sesudah blok selesai, termasuk ketika test gagal.
            // DirectoryStream membaca daftar nama file tanpa memuat isi berkas.
            try (java.nio.file.DirectoryStream<Path> daftarFile = Files.newDirectoryStream(direktori)) {
                for (Path berkas : daftarFile) {
                    // Tidak boleh ada file sementara yang tertinggal setelah simpan gagal.
                    assertFalse(berkas.getFileName().toString().endsWith(".tmp"));
                }
            }
        }
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void instanceKeduaDitolakDanKunciDilepasSaatDitutup() throws IOException {
        PenyimpananFile pertama = new PenyimpananFile(direktori);
        // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
        try {
            // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
            assertThrows(IOException.class, () -> new PenyimpananFile(direktori));
        } finally {
            pertama.close();
        }
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IOException.class, () -> pertama.muat());
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IOException.class, () -> pertama.simpan(DataLaundry.kosong()));
        // Resource dalam kurung ditutup otomatis sesudah blok selesai, termasuk ketika test gagal.
        try (PenyimpananFile berikut = new PenyimpananFile(direktori)) {
            // Skenario hanya lulus bila kondisi berikut bernilai true.
            assertTrue(berikut.muat().getPesanan().isEmpty());
        }
    }
}
