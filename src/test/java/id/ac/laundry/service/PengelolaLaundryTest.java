package id.ac.laundry.service;

import id.ac.laundry.model.*;
import id.ac.laundry.penyimpanan.DataLaundry;
import id.ac.laundry.penyimpanan.PenyimpananLaundry;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PengelolaLaundryTest {
    private final Memori penyimpanan = new Memori();

    @Test
    void pelangganDanPencarianMenggunakanDataBersama() throws IOException {
        PengelolaLaundry app = new PengelolaLaundry(penyimpanan);
        var ayu = app.tambahPelanggan("Ayu", "081234567890");
        app.tambahPelanggan("Bima", "089876543210");
        assertEquals(2, app.cariPelanggan(" ").size());
        assertSame(ayu, app.cariPelanggan("AYU").getFirst());
        assertSame(ayu, app.cariPelanggan("081234").getFirst());
        assertTrue(app.cariPelanggan("Tidak ada").isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> app.cariPelanggan("").clear());
        assertNotEquals(ayu.getId(), app.cariPelanggan("Bima").getFirst().getId());
    }

    @Test
    void alurPesananDanPencarianSampaiSelesai() throws IOException {
        PengelolaLaundry app = new PengelolaLaundry(penyimpanan);
        var orang = app.tambahPelanggan("Ayu", "081234567890");
        var order = app.buatPesanan(orang.getId(), List.of(new ItemPesanan(app.getLayanan().getFirst(), BigDecimal.TWO)));
        assertSame(orang, order.getPelanggan());
        assertEquals(14_000, order.getTotal());
        assertEquals(1, app.cariPesanan("ayu").size());
        assertEquals(1, app.cariPesanan(order.getId().toString()).size());
        assertTrue(app.cariPesanan("tidak ada").isEmpty());
        app.prosesPesanan(order.getId());
        app.siapkanPesanan(order.getId());
        app.bayarPesanan(order.getId(), 14_000);
        app.selesaikanPesanan(order.getId());
        assertEquals(StatusPesanan.SELESAI, app.cariPesanan("").getFirst().getStatus());
        assertThrows(IllegalArgumentException.class, () -> app.prosesPesanan(UUID.randomUUID()));
        assertThrows(IllegalArgumentException.class,
                () -> app.buatPesanan(UUID.randomUUID(), List.of(new ItemPesanan(app.getLayanan().getFirst(), BigDecimal.ONE))));
    }

    @Test
    void gagalSimpanTidakMengubahDataAktifAtauPembayaran() throws IOException {
        PengelolaLaundry app = new PengelolaLaundry(penyimpanan);
        var orang = app.tambahPelanggan("Ayu", "081234567890");
        var awal = app.buatPesanan(orang.getId(), List.of(new ItemPesanan(app.getLayanan().getFirst(), BigDecimal.ONE)));
        penyimpanan.gagal = true;
        assertThrows(IOException.class, () -> app.tambahPelanggan("Bima", "089876543210"));
        assertThrows(IOException.class, () -> app.bayarPesanan(awal.getId(), 7_000));
        assertThrows(IOException.class, () -> app.prosesPesanan(awal.getId()));
        assertThrows(IOException.class,
                () -> app.buatPesanan(orang.getId(), awal.getItems()));
        assertEquals(1, app.cariPelanggan("").size());
        assertEquals(1, app.cariPesanan("").size());
        assertSame(awal, app.cariPesanan("").getFirst());
        assertTrue(awal.getPembayaran().isEmpty());
        penyimpanan.gagal = false;
        assertEquals(StatusPesanan.DIPROSES, app.prosesPesanan(awal.getId()).getStatus());
    }

    @Test
    void idDuplikatDanReferensiTidakSahDitolakSaatMuat() {
        Pelanggan orang = new Pelanggan(UUID.randomUUID(), "Ayu", "081234567890");
        penyimpanan.data = new DataLaundry(List.of(orang, orang), List.of());
        assertThrows(IOException.class, () -> new PengelolaLaundry(penyimpanan));
        var order = new PesananLaundry(UUID.randomUUID(), orang, List.of(
                new ItemPesanan(new LayananKiloan("Cuci", 7_000), BigDecimal.ONE)), Instant.now());
        penyimpanan.data = new DataLaundry(List.of(), List.of(order));
        assertThrows(IOException.class, () -> new PengelolaLaundry(penyimpanan));
        penyimpanan.data = new DataLaundry(List.of(orang), List.of(order, order));
        assertThrows(IOException.class, () -> new PengelolaLaundry(penyimpanan));
    }

    private static final class Memori implements PenyimpananLaundry {
        private DataLaundry data = DataLaundry.kosong();
        private boolean gagal;
        @Override public DataLaundry muat() { return data; }
        @Override public void simpan(DataLaundry baru) throws IOException {
            if (gagal) { throw new IOException("Simulasi disk gagal."); }
            data = baru;
        }
        @Override public void close() {}
    }
}
