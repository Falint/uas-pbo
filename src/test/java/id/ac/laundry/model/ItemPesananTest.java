package id.ac.laundry.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ItemPesananTest {
    @Test
    void menyimpanTarifDanSubtotalYangDisepakati() {
        LayananLaundry lama = new LayananKiloan("Cuci", 7_000);
        ItemPesanan item = new ItemPesanan(lama, new BigDecimal("1.25"));
        LayananLaundry baru = new LayananKiloan("Cuci", 9_000);
        assertEquals(8_750, item.getSubtotal());
        assertEquals(7_000, item.getLayanan().getTarif());
        assertEquals(11_250, baru.hitungBiaya(item.getJumlah()));
        assertSame(lama, item.getLayanan());
    }

    @Test
    void itemTidakSahTidakBisaDibentuk() {
        assertThrows(NullPointerException.class, () -> new ItemPesanan(null, BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class,
                () -> new ItemPesanan(new LayananSatuan("Selimut", 20_000), new BigDecimal("1.5")));
    }
}
