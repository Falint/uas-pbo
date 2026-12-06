// Package mengelompokkan class; nama ini mengikuti susunan folder di dalam src/main/java.
package id.ac.laundry.ui;

import java.math.BigDecimal;

// Helper parser yang bisa diuji tanpa membuka GUI JavaFX.
public final class InputJumlah {
    // Constructor private mencegah pembuatan objek karena semua pekerjaan dilakukan method static.
    private InputJumlah() {}

    public static BigDecimal baca(String input) {
        // Regex menerima tanda angka opsional, digit, serta satu koma atau titik sebagai pemisah desimal.
        if (input == null || !input.trim().matches("[+-]?[0-9]+([.,][0-9]+)?")) {
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalArgumentException("Isi berat/jumlah dengan angka, misalnya 1,25. Jangan gunakan pemisah ribuan.");
        }
        // Samakan koma menjadi titik sebelum mengubah teks menjadi angka desimal.
        return new BigDecimal(input.trim().replace(',', '.'));
    }
}
