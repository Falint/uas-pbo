// Package mengelompokkan class; nama ini mengikuti susunan folder di dalam src/main/java.
package id.ac.laundry.model;

// enum membatasi nilai status ke pilihan yang terdaftar, bukan String bebas.
public enum StatusPesanan {
    // Urutan kerja dimulai dari diterima, diproses, siap diambil, lalu selesai.
    DITERIMA("Diterima"), DIPROSES("Diproses"),
    SIAP_DIAMBIL("Siap diambil"), SELESAI("Selesai");

    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final String label;

    // Constructor enum memasangkan setiap nilai dengan label yang dibaca pengguna.
    StatusPesanan(String label) { this.label = label; }

    // Getter mengembalikan tulisan yang akan ditampilkan di layar.
    public String getLabel() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return label;
    }
}
