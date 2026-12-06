// Package mengelompokkan class; nama ini mengikuti susunan folder di dalam src/main/java.
package id.ac.laundry.model;


// Satu objek menyimpan data satu pelanggan.
public class Pelanggan {
    // private membuat field hanya dapat diakses langsung dari dalam class ini.
    private String id;
    // Data tetap setelah constructor selesai; karena itu class ini tidak menyediakan setter.
    private String nama;
    // Nomor telepon berupa teks supaya angka nol di depan tidak hilang.
    private String telepon;

    // Constructor dipanggil saat new Pelanggan(...); semua input diperiksa sebelum objek dipakai.
    public Pelanggan(String id, String nama, String telepon) {
        // Tolak ID kosong sebelum menyimpan data pelanggan.
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID pelanggan wajib diisi.");
        }
        this.id = id;
        // || berarti ATAU. Cek null dahulu supaya isBlank() tidak dipanggil pada null.
        if (nama == null || nama.isBlank()) {
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        }
        if (telepon == null) {
            throw new IllegalArgumentException("Telepon wajib diisi.");
        }
        // Rapikan spasi sebelum memeriksa nomor telepon.
        telepon = telepon.trim();
        int awalDigit = 0;
        if (telepon.startsWith("+")) {
            awalDigit = 1;
        }
        // Tanda + tidak dihitung sebagai digit.
        int jumlahDigit = telepon.length() - awalDigit;
        if (jumlahDigit < 8 || jumlahDigit > 15) {
            throw new IllegalArgumentException("Telepon harus berisi 8–15 digit.");
        }
        // char adalah satu karakter. Periksa setiap karakter setelah tanda +.
        for (int i = awalDigit; i < telepon.length(); i++) {
            char karakter = telepon.charAt(i);
            if (karakter < '0' || karakter > '9') {
                throw new IllegalArgumentException("Telepon hanya boleh berisi angka, dengan + opsional di awal.");
            }
        }
        // this.nama adalah field objek; nama adalah parameter constructor.
        this.nama = nama.trim();
        // Simpan telepon yang spasi awal dan akhirnya sudah dibuang.
        this.telepon = telepon.trim();
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public String getId() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return id;
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public String getNama() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return nama;
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public String getTelepon() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return telepon;
    }

}
