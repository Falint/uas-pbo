// Package mengelompokkan class; nama ini mengikuti susunan folder di dalam src/main/java.
package id.ac.laundry.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

// abstract berarti class ini menjadi dasar bersama dan tidak dapat dibuat dengan new secara langsung.
public abstract class LayananLaundry {
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final String nama;
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final long tarif;

    // protected memungkinkan constructor dipakai class turunan melalui super(...).
    protected LayananLaundry(String nama, long tarif) {
        if (nama == null || nama.isBlank()) {
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalArgumentException("Nama layanan wajib diisi.");
        }
        if (tarif <= 0) {
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalArgumentException("Tarif harus lebih dari nol.");
        }
        // Simpan nilai ke field nama milik objek ini.
        this.nama = nama.trim();
        // Simpan nilai ke field tarif milik objek ini.
        this.tarif = tarif;
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public final String getNama() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return nama;
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public final long getTarif() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return tarif;
    }
    // Tanpa isi method: setiap class turunan wajib menyediakan implementasinya sendiri.
    public abstract String getJenis();
    // Turunan menentukan satuan input, misalnya kg atau pcs.
    public abstract String getSatuan();

    /** Jumlah mengikuti satuan layanan; implementasi menolak jumlah yang tidak sah. */
    public abstract long hitungBiaya(BigDecimal jumlah);

    protected final BigDecimal jumlahPositif(BigDecimal jumlah) {
        // signum bernilai -1, 0, atau 1 untuk angka negatif, nol, atau positif.
        if (jumlah == null || jumlah.signum() <= 0) {
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalArgumentException("Berat/jumlah harus lebih dari nol.");
        }
        // Buang nol pecahan yang tidak bermakna; 1.000 diperlakukan sama dengan 1.
        return jumlah.stripTrailingZeros();
    }

    protected final long kalikanTarif(BigDecimal jumlah) {
        // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
        try {
            // BigDecimal menghindari ketidakakuratan pecahan yang dapat muncul pada double.
            BigDecimal tarifDesimal = BigDecimal.valueOf(tarif);
            BigDecimal biaya = jumlah.multiply(tarifDesimal);
            // HALF_UP membulatkan pecahan 0,5 ke atas; skala 0 berarti rupiah bulat.
            BigDecimal biayaBulat = biaya.setScale(0, RoundingMode.HALF_UP);
            // Exact menolak hasil di luar kapasitas long, bukan menghasilkan angka salah.
            return biayaBulat.longValueExact();
        } catch (ArithmeticException error) {
            // Tangani hanya jenis kegagalan yang disebutkan; jangan menganggap operasi berhasil.
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalArgumentException("Biaya melebihi batas nominal yang didukung.", error);
        }
    }

}
