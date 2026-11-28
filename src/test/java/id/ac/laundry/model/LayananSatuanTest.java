package id.ac.laundry.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class LayananSatuanTest {
    private final LayananLaundry layanan = new LayananSatuan("Selimut", 20_000);

    @Test
    void menghitungJumlahBulatLewatKontrakInduk() {
        assertEquals(40_000, layanan.hitungBiaya(new BigDecimal("2")));
        assertEquals(40_000, layanan.hitungBiaya(new BigDecimal("2.0")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-2", "0.5", "2.1"})
    void menolakJumlahTidakSah(String jumlah) {
        assertThrows(IllegalArgumentException.class, () -> layanan.hitungBiaya(new BigDecimal(jumlah)));
    }

    @Test
    void menolakTarifNullDanOverflow() {
        assertThrows(IllegalArgumentException.class, () -> new LayananSatuan("Selimut", 0));
        assertThrows(IllegalArgumentException.class, () -> layanan.hitungBiaya(null));
        assertThrows(IllegalArgumentException.class,
                () -> new LayananSatuan("Selimut", Long.MAX_VALUE).hitungBiaya(BigDecimal.TWO));
    }
}
