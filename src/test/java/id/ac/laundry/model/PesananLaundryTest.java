package id.ac.laundry.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PesananLaundryTest {
    private final Instant waktu = Instant.parse("2026-11-27T12:00:00Z");
    private final Pelanggan pelanggan = new Pelanggan(UUID.randomUUID(), "Ayu", "081234567890");

    private PesananLaundry pesanan() {
        return new PesananLaundry(UUID.randomUUID(), pelanggan, List.of(
                new ItemPesanan(new LayananKiloan("Cuci", 7_000), new BigDecimal("3")),
                new ItemPesanan(new LayananSatuan("Selimut", 20_000), BigDecimal.TWO)), waktu);
    }

    @Test
    void totalCampuranDanRelasiPelangganBenar() {
        PesananLaundry order = pesanan();
        assertEquals(61_000, order.getTotal());
        assertSame(pelanggan, order.getPelanggan());
        assertEquals(StatusPesanan.DITERIMA, order.getStatus());
        assertTrue(order.getPembayaran().isEmpty());
    }

    @Test
    void collectionInternalTerlindungiDanPesananKosongDitolak() {
        var items = new ArrayList<>(pesanan().getItems());
        PesananLaundry order = new PesananLaundry(UUID.randomUUID(), pelanggan, items, waktu);
        items.clear();
        assertEquals(2, order.getItems().size());
        assertThrows(UnsupportedOperationException.class, () -> order.getItems().clear());
        assertThrows(IllegalArgumentException.class,
                () -> new PesananLaundry(UUID.randomUUID(), pelanggan, List.of(), waktu));
    }

    @Test
    void alurLengkapTidakMengubahVersiLama() {
        PesananLaundry awal = pesanan();
        PesananLaundry proses = awal.proses();
        PesananLaundry siap = proses.siapkan();
        PesananLaundry lunas = siap.bayar(61_000, waktu.plusSeconds(60));
        PesananLaundry selesai = lunas.selesaikan();
        assertEquals(StatusPesanan.DITERIMA, awal.getStatus());
        assertEquals(StatusPesanan.DIPROSES, proses.getStatus());
        assertEquals(StatusPesanan.SELESAI, selesai.getStatus());
        assertEquals(61_000, selesai.getPembayaran().orElseThrow().getNominal());
        assertEquals(awal.getId(), selesai.getId());
        assertThrows(IllegalStateException.class, selesai::selesaikan);
        assertThrows(IllegalStateException.class, selesai::proses);
    }

    @Test
    void pembayaranBolehDiAwalTetapiTidakBerulangAtauSalah() {
        PesananLaundry awal = pesanan();
        assertThrows(IllegalArgumentException.class, () -> awal.bayar(60_999, waktu));
        assertThrows(IllegalArgumentException.class, () -> awal.bayar(61_001, waktu));
        assertThrows(IllegalArgumentException.class, () -> awal.bayar(0, waktu));
        assertThrows(IllegalArgumentException.class, () -> awal.bayar(61_000, waktu.minusSeconds(1)));
        PesananLaundry lunas = awal.bayar(61_000, waktu);
        assertThrows(IllegalStateException.class, () -> lunas.bayar(61_000, waktu));
        assertEquals(StatusPesanan.SELESAI, lunas.proses().siapkan().selesaikan().getStatus());
        assertTrue(awal.getPembayaran().isEmpty());
    }

    @Test
    void statusTidakBolehMelompatDanPengambilanHarusLunas() {
        PesananLaundry awal = pesanan();
        assertThrows(IllegalStateException.class, awal::siapkan);
        assertThrows(IllegalStateException.class, awal::selesaikan);
        PesananLaundry siap = awal.proses().siapkan();
        assertThrows(IllegalStateException.class, siap::selesaikan);
        assertEquals(StatusPesanan.SIAP_DIAMBIL, siap.getStatus());
    }

    @Test
    void totalOverflowDanStatePulihanTidakValidDitolak() {
        ItemPesanan besar = new ItemPesanan(new LayananSatuan("Besar", Long.MAX_VALUE), BigDecimal.ONE);
        assertThrows(IllegalArgumentException.class, () -> new PesananLaundry(
                UUID.randomUUID(), pelanggan, List.of(besar, besar), waktu));
        assertThrows(IllegalArgumentException.class, () -> PesananLaundry.pulihkan(
                UUID.randomUUID(), pelanggan, pesanan().getItems(), waktu, StatusPesanan.SELESAI, null));
    }
}
