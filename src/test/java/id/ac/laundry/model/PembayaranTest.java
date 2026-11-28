package id.ac.laundry.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PembayaranTest {
    @Test
    void nominalWaktuDanIdentitasTerjaga() {
        UUID id = UUID.randomUUID();
        Instant waktu = Instant.parse("2026-11-27T12:00:00Z");
        Pembayaran bayar = new Pembayaran(id, 21_000, waktu);
        assertEquals(id, bayar.getId());
        assertEquals(21_000, bayar.getNominal());
        assertEquals(waktu, bayar.getWaktu());
        assertThrows(IllegalArgumentException.class, () -> new Pembayaran(id, 0, waktu));
        assertThrows(IllegalArgumentException.class, () -> new Pembayaran(id, -1, waktu));
        assertThrows(NullPointerException.class, () -> new Pembayaran(null, 1, waktu));
        assertThrows(NullPointerException.class, () -> new Pembayaran(id, 1, null));
    }
}
