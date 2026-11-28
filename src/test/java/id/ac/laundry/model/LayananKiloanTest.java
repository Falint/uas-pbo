package id.ac.laundry.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class LayananKiloanTest {
    private final LayananLaundry layanan = new LayananKiloan("Cuci", 7_000);

    @ParameterizedTest
    @CsvSource({"1,7000", "3,21000", "1.25,8750", "1.000,7000"})
    void menghitungMelaluiKontrakInduk(String berat, long hasil) {
        assertEquals(hasil, layanan.hitungBiaya(new BigDecimal(berat)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "0.99", "1.001"})
    void menolakBeratTidakSah(String berat) {
        assertThrows(IllegalArgumentException.class, () -> layanan.hitungBiaya(new BigDecimal(berat)));
    }

    @Test
    void pembulatanHalfUpDanOverflow() {
        assertEquals(10_502, new LayananKiloan("Cuci", 7_001).hitungBiaya(new BigDecimal("1.5")));
        assertThrows(IllegalArgumentException.class,
                () -> new LayananKiloan("Cuci", Long.MAX_VALUE).hitungBiaya(new BigDecimal("2")));
        assertThrows(IllegalArgumentException.class, () -> layanan.hitungBiaya(null));
    }

    @Test
    void menolakTarifDanNamaTidakSah() {
        assertThrows(IllegalArgumentException.class, () -> new LayananKiloan("Cuci", 0));
        assertThrows(IllegalArgumentException.class, () -> new LayananKiloan("Cuci", -1));
        assertThrows(IllegalArgumentException.class, () -> new LayananKiloan(" ", 7_000));
    }
}
