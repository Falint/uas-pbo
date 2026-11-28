package id.ac.laundry.ui;

import java.math.BigDecimal;

public final class InputJumlah {
    private InputJumlah() {}

    public static BigDecimal baca(String input) {
        if (input == null || !input.trim().matches("[+-]?[0-9]+([.,][0-9]+)?")) {
            throw new IllegalArgumentException("Isi berat/jumlah dengan angka, misalnya 1,25. Jangan gunakan pemisah ribuan.");
        }
        return new BigDecimal(input.trim().replace(',', '.'));
    }
}
