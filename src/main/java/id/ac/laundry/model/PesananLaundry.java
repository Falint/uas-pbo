// Package mengelompokkan class; nama ini mengikuti susunan folder di dalam src/main/java.
package id.ac.laundry.model;

import java.time.Instant;
import java.util.List;

// Pesanan menyimpan versi data yang tetap. Tindakan menghasilkan salinan, bukan mengubah versi lama.
public final class PesananLaundry {
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final String id;
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final Pelanggan pelanggan;
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    // List<ItemPesanan> berarti daftar yang hanya menerima objek ItemPesanan.
    private final List<ItemPesanan> items;
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final Instant waktu;
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final StatusPesanan status;
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final Pembayaran pembayaran;
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final long total;

    public PesananLaundry(String id, Pelanggan pelanggan, List<ItemPesanan> items, Instant waktu) {
        // this(...) memanggil constructor lain; pesanan baru selalu berstatus DITERIMA dan belum dibayar.
        this(id, pelanggan, items, waktu, StatusPesanan.DITERIMA, null);
    }

    private PesananLaundry(String id, Pelanggan pelanggan, List<ItemPesanan> items, Instant waktu,
                           StatusPesanan status, Pembayaran pembayaran) {
        // Tolak null sebelum data tersebut dipakai oleh objek.
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID pesanan wajib diisi.");
        }
        this.id = id;
        // Tolak null sebelum data tersebut dipakai oleh objek.
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan wajib dipilih.");
        }
        this.pelanggan = pelanggan;
        if (items == null || items.isEmpty()) {
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalArgumentException("Pesanan harus memiliki minimal satu item.");
        }
        // Salin daftar sekaligus larang perubahan dari luar agar total dan rincian tetap sesuai.
        this.items = List.copyOf(items);
        // Tolak null sebelum data tersebut dipakai oleh objek.
        if (waktu == null) {
            throw new IllegalArgumentException("Waktu pesanan wajib diisi.");
        }
        this.waktu = waktu;
        // Tolak null sebelum data tersebut dipakai oleh objek.
        if (status == null) {
            throw new IllegalArgumentException("Status wajib diisi.");
        }
        this.status = status;
        // Simpan nilai ke field total milik objek ini.
        this.total = hitungTotal(this.items);
        if (pembayaran != null && (pembayaran.getNominal() != total
                || pembayaran.getWaktu().isBefore(waktu))) {
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalArgumentException("Pembayaran tidak sesuai total atau waktu pesanan.");
        }
        if (status == StatusPesanan.SELESAI && pembayaran == null) {
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalArgumentException("Pesanan selesai harus sudah lunas.");
        }
        // Simpan nilai ke field pembayaran milik objek ini.
        this.pembayaran = pembayaran;
    }

    public static long hitungTotal(List<ItemPesanan> items) {
        if (items == null || items.isEmpty()) {
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalArgumentException("Pesanan harus memiliki minimal satu item.");
        }
        long jumlah = 0;
        // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
        try {
            // Periksa setiap elemen daftar satu per satu.
            for (ItemPesanan item : items) {
                // addExact melempar error bila penjumlahan melebihi batas long.
                jumlah = Math.addExact(jumlah, item.getSubtotal());
            }
        } catch (ArithmeticException error) {
            // Tangani hanya jenis kegagalan yang disebutkan; jangan menganggap operasi berhasil.
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalArgumentException("Total pesanan melebihi batas nominal.", error);
        }
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return jumlah;
    }

    // Dipakai saat memuat data lama, dengan status dan pembayaran yang sudah tersimpan.
    public static PesananLaundry pulihkan(String id, Pelanggan pelanggan, List<ItemPesanan> items,
                                          Instant waktu, StatusPesanan status, Pembayaran pembayaran) {
        return new PesananLaundry(id, pelanggan, items, waktu, status, pembayaran);
    }

    // Transisi hanya boleh dimulai dari DITERIMA, bukan dari status sembarang.
    public PesananLaundry proses() {
        pastikanStatus(StatusPesanan.DITERIMA);
        return salin(StatusPesanan.DIPROSES, pembayaran);
    }

    // Cucian harus diproses dahulu sebelum ditandai siap diambil.
    public PesananLaundry siapkan() {
        pastikanStatus(StatusPesanan.DIPROSES);
        return salin(StatusPesanan.SIAP_DIAMBIL, pembayaran);
    }

    // Pengambilan membutuhkan status SIAP_DIAMBIL dan pembayaran lunas.
    public PesananLaundry selesaikan() {
        pastikanStatus(StatusPesanan.SIAP_DIAMBIL);
        if (pembayaran == null) {
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalStateException("Pesanan harus lunas sebelum diambil.");
        }
        return salin(StatusPesanan.SELESAI, pembayaran);
    }

    // Pembayaran harus sekali, tepat sebesar total, dan tidak mendahului waktu pesanan.
    public PesananLaundry bayar(String idPembayaran, long nominal, Instant waktuBayar) {
        if (pembayaran != null) {
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalStateException("Pesanan ini sudah lunas.");
        }
        if (nominal != total) {
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalArgumentException("Pembayaran harus tepat sebesar total pesanan.");
        }
        Pembayaran pembayaranBaru = new Pembayaran(idPembayaran, nominal, waktuBayar);
        return salin(status, pembayaranBaru);
    }

    private void pastikanStatus(StatusPesanan diharapkan) {
        if (status != diharapkan) {
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalStateException("Tindakan tidak sesuai status pesanan saat ini: " + status.getLabel() + ".");
        }
    }

    // Versi lama tetap utuh jika pengelola gagal menyimpan versi baru ke file.
    private PesananLaundry salin(StatusPesanan statusBaru, Pembayaran pembayaranBaru) {
        return new PesananLaundry(id, pelanggan, items, waktu, statusBaru, pembayaranBaru);
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public String getId() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return id;
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public Pelanggan getPelanggan() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return pelanggan;
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public List<ItemPesanan> getItems() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return items;
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public Instant getWaktu() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return waktu;
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public StatusPesanan getStatus() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return status;
    }
    // null berarti pesanan belum dibayar; periksa isLunas() sebelum memakai hasilnya.
    public Pembayaran getPembayaran() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return pembayaran;
    }

    public boolean isLunas() {
        return pembayaran != null;
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public long getTotal() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return total;
    }
}
