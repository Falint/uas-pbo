package id.ac.laundry.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PelangganTest {

    @Test
    void membuatPelangganValidDanMerapikanSpasi() {
        Pelanggan pelanggan = new Pelanggan("  PLG1  ", "  Ayu  ", "  081234567890  ");

        assertEquals("PLG1", pelanggan.getId());
        assertEquals("Ayu", pelanggan.getNama());
        assertEquals("081234567890", pelanggan.getTelepon());
    }

    @Test
    void menerimaTeleponDenganAwalanPlusDanBatasDigit() {
        Pelanggan delapanDigit = new Pelanggan("PLG2", "Bima", "08123456");
        Pelanggan limaBelasDigitPlus = new Pelanggan("PLG3", "Citra", "+628123456789012");

        assertEquals("08123456", delapanDigit.getTelepon());
        assertEquals("+628123456789012", limaBelasDigitPlus.getTelepon());
    }

    @Test
    void menolakIdKosongAtauNull() {
        assertThrows(IllegalArgumentException.class, () -> new Pelanggan(null, "Ayu", "081234567890"));
        assertThrows(IllegalArgumentException.class, () -> new Pelanggan("", "Ayu", "081234567890"));
        assertThrows(IllegalArgumentException.class, () -> new Pelanggan("   ", "Ayu", "081234567890"));
    }

    @Test
    void menolakNamaKosongAtauNull() {
        assertThrows(IllegalArgumentException.class, () -> new Pelanggan("PLG1", null, "081234567890"));
        assertThrows(IllegalArgumentException.class, () -> new Pelanggan("PLG1", "", "081234567890"));
        assertThrows(IllegalArgumentException.class, () -> new Pelanggan("PLG1", "   ", "081234567890"));
    }

    @Test
    void menolakTeleponTidakValid() {
        assertThrows(IllegalArgumentException.class, () -> new Pelanggan("PLG1", "Ayu", null));
        assertThrows(IllegalArgumentException.class, () -> new Pelanggan("PLG1", "Ayu", ""));
        assertThrows(IllegalArgumentException.class, () -> new Pelanggan("PLG1", "Ayu", "0812abcd"));
        assertThrows(IllegalArgumentException.class, () -> new Pelanggan("PLG1", "Ayu", "0812345")); // 7 digit
        assertThrows(IllegalArgumentException.class, () -> new Pelanggan("PLG1", "Ayu", "1234567890123456")); // 16 digit
        assertThrows(IllegalArgumentException.class, () -> new Pelanggan("PLG1", "Ayu", "0812+345678"));
    }
}
