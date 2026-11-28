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

class PenyimpananFileTest {
    @TempDir Path direktori;

    @Test
    void dataDemoYangDibagikanValid() throws IOException {
        Files.copy(Path.of("docs", "data-demo.json"), direktori.resolve("laundry.json"));
        try (var file = new PenyimpananFile(direktori)) {
            var app = new PengelolaLaundry(file);
            assertEquals(2, app.cariPelanggan("").size());
            assertEquals(2, app.cariPesanan("").size());
            assertEquals(48_750, app.cariPesanan("Ayu").getFirst().getTotal());
            assertEquals(StatusPesanan.SIAP_DIAMBIL, app.cariPesanan("Bima").getFirst().getStatus());
        }
    }

    @Test
    void simpanMuatDanRestartMenjagaIdentitasHargaStatusPembayaran() throws IOException {
        String id;
        try (var file = new PenyimpananFile(direktori)) {
            assertTrue(file.muat().pelanggan().isEmpty());
            var app = new PengelolaLaundry(file);
            var orang = app.tambahPelanggan("Ayu <&> Indonesia", "081234567890");
            var order = app.buatPesanan(orang.getId(), List.of(
                    new ItemPesanan(new LayananKiloan("Tarif lama", 6_000), new BigDecimal("1.25")),
                    new ItemPesanan(app.getLayanan().getLast(), BigDecimal.ONE)));
            id = order.getId().toString();
            app.bayarPesanan(order.getId(), 27_500);
            app.prosesPesanan(order.getId());
            app.siapkanPesanan(order.getId());
            app.selesaikanPesanan(order.getId());
        }
        try (var file = new PenyimpananFile(direktori)) {
            DataLaundry pulih = file.muat();
            var order = pulih.pesanan().getFirst();
            assertSame(pulih.pelanggan().getFirst(), order.getPelanggan());
            assertEquals("Ayu <&> Indonesia", order.getPelanggan().getNama());
            assertEquals("081234567890", order.getPelanggan().getTelepon());
            assertEquals(id, order.getId().toString());
            assertEquals(6_000, order.getItems().getFirst().getLayanan().getTarif());
            assertEquals(27_500, order.getTotal());
            assertEquals(27_500, order.getPembayaran().orElseThrow().getNominal());
            assertEquals(StatusPesanan.SELESAI, order.getStatus());
            assertEquals(1, new PengelolaLaundry(file).cariPesanan("").size());
        }
    }

    @Test
    void fileRusakDanVersiSalahTidakDitimpa() throws IOException {
        try (var file = new PenyimpananFile(direktori)) {
            Path target = direktori.resolve("laundry.json");
            for (String rusak : List.of("{broken", "null", "{\"versi\":2,\"pelanggan\":[],\"pesanan\":[]}",
                    "{\"versi\":1,\"versi\":1,\"pelanggan\":[],\"pesanan\":[]}",
                    "{\"versi\":1,\"pelanggan\":[],\"pesanan\":[]} {}")) {
                Files.writeString(target, rusak);
                assertThrows(IOException.class, file::muat);
                assertEquals(rusak, Files.readString(target));
            }
        }
    }

    @Test
    void idDuplikatReferensiHilangDanJenisTidakDikenalDitolak() throws IOException {
        try (var file = new PenyimpananFile(direktori)) {
            var app = new PengelolaLaundry(file);
            var orang = app.tambahPelanggan("Ayu", "081234567890");
            app.buatPesanan(orang.getId(), List.of(new ItemPesanan(app.getLayanan().getFirst(), BigDecimal.ONE)));
            Path target = direktori.resolve("laundry.json");
            String asli = Files.readString(target);
            Files.writeString(target, asli.replace("KILOAN", "TIDAK_ADA"));
            assertThrows(IOException.class, file::muat);
            Files.writeString(target, asli.replace("DITERIMA", "SELESAI"));
            assertThrows(IOException.class, file::muat);
            Files.writeString(target, asli.replace("\"pelangganId\" : \"" + orang.getId(),
                    "\"pelangganId\" : \"00000000-0000-0000-0000-000000000000"));
            assertThrows(IOException.class, file::muat);
            int start = asli.indexOf('{', asli.indexOf("\"pelanggan\""));
            int end = asli.indexOf('}', start) + 1;
            String duplikat = asli.substring(0, end) + "," + asli.substring(start, end) + asli.substring(end);
            Files.writeString(target, duplikat);
            assertThrows(IOException.class, file::muat);
        }
    }

    @Test
    void penggantianGagalMenjagaTargetDanMembersihkanTemporaryFile() throws IOException {
        try (var file = new PenyimpananFile(direktori)) {
            Path target = Files.createDirectory(direktori.resolve("laundry.json"));
            Files.writeString(target.resolve("jangan-hilang.txt"), "data lama");
            assertThrows(IOException.class, () -> file.simpan(DataLaundry.kosong()));
            assertEquals("data lama", Files.readString(target.resolve("jangan-hilang.txt")));
            try (var isi = Files.list(direktori)) {
                assertFalse(isi.anyMatch(p -> p.getFileName().toString().endsWith(".tmp")));
            }
        }
    }

    @Test
    void instanceKeduaDitolakDanKunciDilepasSaatDitutup() throws IOException {
        var pertama = new PenyimpananFile(direktori);
        try {
            assertThrows(IOException.class, () -> new PenyimpananFile(direktori));
        } finally {
            pertama.close();
        }
        assertThrows(IOException.class, pertama::muat);
        assertThrows(IOException.class, () -> pertama.simpan(DataLaundry.kosong()));
        try (var berikut = new PenyimpananFile(direktori)) {
            assertTrue(berikut.muat().pesanan().isEmpty());
        }
    }
}
