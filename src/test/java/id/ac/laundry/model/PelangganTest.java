package id.ac.laundry.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PelangganTest {
    @Test
    void menyimpanIdentitasDanAwalanNol() {
        UUID id = UUID.randomUUID();
        Pelanggan orang = new Pelanggan(id, "  Tenyom  ", "081234567890");
        assertEquals(id, orang.getId());
        assertEquals("Tenyom", orang.getNama());
        assertEquals("081234567890", orang.getTelepon());
        assertEquals("+6281234567890", new Pelanggan(id, "Tenyom", "+6281234567890").getTelepon());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void menolakNamaKosong(String nama) {
        assertThrows(IllegalArgumentException.class, () -> new Pelanggan(UUID.randomUUID(), nama, "081234567890"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"123", "08123456abc", "0812-3456", "1234567890123456"})
    void menolakTeleponTidakValid(String telepon) {
        assertThrows(IllegalArgumentException.class, () -> new Pelanggan(UUID.randomUUID(), "Ayu", telepon));
    }

    @Test
    void menolakIdNull() {
        assertThrows(NullPointerException.class, () -> new Pelanggan(null, "Ayu", "081234567890"));
    }
}
