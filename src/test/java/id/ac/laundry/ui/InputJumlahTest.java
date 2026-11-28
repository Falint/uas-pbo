package id.ac.laundry.ui;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class InputJumlahTest {
    @ParameterizedTest
    @CsvSource(value = {"1,25;1.25", "1.25;1.25", " 3 ;3", "-1;-1", "+2;2"}, delimiter = ';')
    void membacaPemisahDesimalIndonesiaDanTitik(String input, String hasil) {
        assertEquals(new BigDecimal(hasil), InputJumlah.baca(input));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "abc", "1,000.50", "1.000,50", "1e3", "NaN", "1 000"})
    void menolakFormatAmbiguAtauBukanAngka(String input) {
        assertThrows(IllegalArgumentException.class, () -> InputJumlah.baca(input));
    }
}
