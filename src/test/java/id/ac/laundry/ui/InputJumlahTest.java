// Package test sama dengan class aplikasi yang diperiksa.
package id.ac.laundry.ui;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

// Class ini mengumpulkan pengujian; assertion gagal jika perilaku tidak sesuai harapan.
class InputJumlahTest {
    // JUnit mengulang skenario yang sama dengan beberapa input dari anotasi di bawah.
    @ParameterizedTest
    // Setiap baris memasangkan input dengan hasil yang diharapkan.
    @CsvSource(value = {"1,25;1.25", "1.25;1.25", " 3 ;3", "-1;-1", "+2;2"}, delimiter = ';')
    void membacaPemisahDesimalIndonesiaDanTitik(String input, String hasil) {
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals(new BigDecimal(hasil), InputJumlah.baca(input));
    }

    // JUnit mengulang skenario yang sama dengan beberapa input dari anotasi di bawah.
    @ParameterizedTest
    // Tambahkan null dan teks kosong sebagai kasus pengujian.
    @NullAndEmptySource
    // Daftar ini menyediakan input yang akan dicoba satu per satu.
    @ValueSource(strings = {" ", "abc", "1,000.50", "1.000,50", "1e3", "NaN", "1 000"})
    void menolakFormatAmbiguAtauBukanAngka(String input) {
        // assertThrows memastikan tindakan pada lambda benar-benar ditolak dengan jenis exception tersebut.
        assertThrows(IllegalArgumentException.class, () -> InputJumlah.baca(input));
    }
}
