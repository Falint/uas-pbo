// Package mengelompokkan class; nama ini mengikuti susunan folder di dalam src/main/java.
package id.ac.laundry.penyimpanan;

import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import id.ac.laundry.model.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public final class PenyimpananFile implements PenyimpananLaundry {
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final Path berkas;
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final FileChannel kanal;
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final FileLock kunci;
    // Jackson membaca dan menulis JSON; mapper ini diatur agar format salah ditolak.
    private final JsonMapper mapper = JsonMapper.builder()
            // Tolak key JSON berulang agar nilai tidak tertimpa diam-diam.
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
            // Tolak nama properti yang tidak dikenal.
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            // Tolak isi tambahan sesudah dokumen JSON selesai.
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .build();

    public PenyimpananFile(Path direktori) throws IOException {
        // Ubah lokasi menjadi path lengkap dan rapikan bagian path seperti titik (.) dan dua titik (..).
        Path lokasi = direktori.toAbsolutePath().normalize();
        // Buat folder bila belum ada; folder yang sudah ada tetap dipakai.
        Files.createDirectories(lokasi);
        berkas = lokasi.resolve("laundry.json");
        // Buka file lock untuk mencegah dua aplikasi menulis data yang sama bersamaan.
        kanal = FileChannel.open(lokasi.resolve("laundry.lock"),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        FileLock hasil;
        // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
        try {
            // Coba memperoleh kunci tanpa menunggu; null berarti sedang dipakai proses lain.
            hasil = kanal.tryLock();
        } catch (IOException | OverlappingFileLockException error) {
            // Tangani hanya jenis kegagalan yang disebutkan; jangan menganggap operasi berhasil.
            kanal.close();
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IOException("Direktori data sedang dipakai aplikasi lain: " + lokasi, error);
        }
        // Jangan lanjut membuka data bila kunci tidak berhasil didapat.
        if (hasil == null) {
            kanal.close();
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IOException("Direktori data sedang dipakai aplikasi lain: " + lokasi);
        }
        kunci = hasil;
    }

    // Anotasi ini memastikan method berikut mengganti method dari class induk atau interface.
    @Override
    public DataLaundry muat() throws IOException {
        pastikanTerbuka();
        // File belum ada berarti penggunaan pertama, bukan data rusak.
        if (Files.notExists(berkas)) {
            return DataLaundry.kosong();
        }
        // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
        try {
            // Baca JSON sebagai wadah data; constructor model akan memvalidasi isinya.
            BerkasData data = mapper.readValue(berkas.toFile(), BerkasData.class);
            if (data == null || data.getVersi() != 1 || data.getPelanggan() == null || data.getPesanan() == null) {
                // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
                throw new IllegalArgumentException("Struktur atau versi data tidak didukung.");
            }
            // LinkedHashMap menyimpan pasangan ID dan pelanggan sambil mempertahankan urutan.
            LinkedHashMap<String, Pelanggan> pelangganMenurutId = new LinkedHashMap<>();
            // Periksa setiap elemen daftar satu per satu.
            for (PelangganData pelanggan : data.getPelanggan()) {
                Pelanggan hasil = new Pelanggan(pelanggan.getId(), pelanggan.getNama(), pelanggan.getTelepon());
                // putIfAbsent mengembalikan nilai lama bila ID sudah ada; duplikat harus ditolak.
                if (pelangganMenurutId.putIfAbsent(hasil.getId(), hasil) != null) {
                    // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
                    throw new IllegalArgumentException("ID pelanggan duplikat.");
                }
            }
            LinkedHashMap<String, PesananLaundry> pesananMenurutId = new LinkedHashMap<>();
            java.util.HashSet<String> idPembayaran = new java.util.HashSet<>();
            // Periksa setiap elemen daftar satu per satu.
            for (PesananData pesanan : data.getPesanan()) {
                Pelanggan pelanggan = pelangganMenurutId.get(pesanan.getPelangganId());
                if (pelanggan == null) {
                    // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
                    throw new IllegalArgumentException("Referensi pelanggan tidak ditemukan.");
                }
                ArrayList<ItemPesanan> items = new ArrayList<>();
                // Periksa setiap elemen daftar satu per satu.
                for (ItemData item : pesanan.getItems()) {
                    LayananLaundry layanan;
                    if ("KILOAN".equals(item.getJenis())) {
                        layanan = new LayananKiloan(item.getNama(), item.getTarif());
                    } else if ("SATUAN".equals(item.getJenis())) {
                        layanan = new LayananSatuan(item.getNama(), item.getTarif());
                    } else {
                        // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
                        throw new IllegalArgumentException("Jenis layanan tidak dikenal.");
                    }
                    items.add(new ItemPesanan(layanan, item.getJumlah()));
                }
                Pembayaran bayar = null;
                if (pesanan.getPembayaran() != null) {
                    PembayaranData catatan = pesanan.getPembayaran();
                    bayar = new Pembayaran(catatan.getId(), catatan.getNominal(), Instant.parse(catatan.getWaktu()));
                }
                // ID pembayaran hanya boleh muncul sekali dan diperiksa bila pembayaran tersedia.
                if (bayar != null && !idPembayaran.add(bayar.getId())) {
                    // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
                    throw new IllegalArgumentException("ID pembayaran duplikat.");
                }
                // Bentuk kembali pesanan dengan status, tarif lama, dan pembayaran yang tersimpan.
                PesananLaundry hasil = PesananLaundry.pulihkan(pesanan.getId(), pelanggan, items,
                        Instant.parse(pesanan.getWaktu()), StatusPesanan.valueOf(pesanan.getStatus()), bayar);
                // Tolak ID pesanan yang sudah ditemukan sebelumnya dalam file.
                if (pesananMenurutId.putIfAbsent(hasil.getId(), hasil) != null) {
                    // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
                    throw new IllegalArgumentException("ID pesanan duplikat.");
                }
            }
            return new DataLaundry(new ArrayList<>(pelangganMenurutId.values()), new ArrayList<>(pesananMenurutId.values()));
        } catch (IOException | RuntimeException error) {
            // Tangani hanya jenis kegagalan yang disebutkan; jangan menganggap operasi berhasil.
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IOException("Data tidak bisa dibaca atau tidak valid: " + berkas
                    + ". File lama tidak diubah. " + error.getMessage(), error);
        }
    }

    // Anotasi ini memastikan method berikut mengganti method dari class induk atau interface.
    @Override
    public void simpan(DataLaundry data) throws IOException {
        pastikanTerbuka();
        // Ubah objek domain menjadi wadah sederhana yang dapat ditulis sebagai JSON.
        ArrayList<PelangganData> daftarPelangganJson = new ArrayList<>();
        // Periksa setiap elemen daftar satu per satu.
        for (Pelanggan pelanggan : data.getPelanggan()) {
            daftarPelangganJson.add(new PelangganData(pelanggan.getId(), pelanggan.getNama(), pelanggan.getTelepon()));
        }
        ArrayList<PesananData> daftarPesananJson = new ArrayList<>();
        // Periksa setiap elemen daftar satu per satu.
        for (PesananLaundry pesanan : data.getPesanan()) {
            ArrayList<ItemData> items = new ArrayList<>();
            // Periksa setiap elemen daftar satu per satu.
            for (ItemPesanan item : pesanan.getItems()) {
                LayananLaundry layanan = item.getLayanan();
                items.add(new ItemData(layanan.getJenis(), layanan.getNama(), layanan.getTarif(), item.getJumlah()));
            }
            PembayaranData pembayaran = null;
            if (pesanan.isLunas()) {
                Pembayaran catatan = pesanan.getPembayaran();
                pembayaran = new PembayaranData(catatan.getId(), catatan.getNominal(), catatan.getWaktu().toString());
            }
            daftarPesananJson.add(new PesananData(pesanan.getId(), pesanan.getPelanggan().getId(),
                    pesanan.getWaktu().toString(), pesanan.getStatus().name(), items, pembayaran));
        }

        // Tulis ke file sementara pada folder yang sama agar file lama tetap aman jika penulisan gagal.
        Path sementara = Files.createTempFile(berkas.getParent(), "laundry-", ".tmp");
        // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
        try {
            // Pretty printer memberi indentasi agar file JSON dapat dibaca manusia.
            mapper.writerWithDefaultPrettyPrinter().writeValue(sementara.toFile(),
                    new BerkasData(1, daftarPelangganJson, daftarPesananJson));
            // try dengan resource menutup kanal otomatis ketika blok selesai, termasuk saat error.
            try (FileChannel output = FileChannel.open(sementara, StandardOpenOption.WRITE)) {
                // Minta sistem operasi menyelesaikan penulisan ke disk sebelum file lama diganti.
                output.force(true);
            }
            // Atomic move mengganti file sekaligus; jika tidak didukung, operasi gagal dan file lama tetap ada.
            Files.move(sementara, berkas, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        // finally tetap dijalankan meskipun terjadi exception, untuk membersihkan resource.
        } finally {
            // Hapus sisa file sementara bila masih ada setelah proses simpan.
            Files.deleteIfExists(sementara);
        }
    }

    private void pastikanTerbuka() throws IOException {
        if (!kanal.isOpen()) {
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IOException("Penyimpanan sudah ditutup.");
        }
    }

    // Anotasi ini memastikan method berikut mengganti method dari class induk atau interface.
    @Override
    public void close() throws IOException {
        // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
        try {
            if (kunci.isValid()) {
                // Lepas kunci agar aplikasi lain bisa memakai folder data setelah aplikasi ini ditutup.
                kunci.release();
            }
        // finally tetap dijalankan meskipun terjadi exception, untuk membersihkan resource.
        } finally {
            kanal.close();
        }
    }

    // Wadah JSON saja. Validasi bisnis tetap dilakukan oleh constructor model.
    public static class BerkasData {
        private int versi;
        private List<PelangganData> pelanggan;
        private List<PesananData> pesanan;

        // Jackson memakai constructor kosong saat membaca file JSON.
        public BerkasData() {
        }

        public BerkasData(int versi, List<PelangganData> pelanggan, List<PesananData> pesanan) {
            // Simpan nilai ke field versi milik objek ini.
            this.versi = versi;
            // Simpan nilai ke field pelanggan milik objek ini.
            this.pelanggan = pelanggan;
            // Simpan nilai ke field pesanan milik objek ini.
            this.pesanan = pesanan;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public int getVersi() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return versi;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setVersi(int versi) {
            // Simpan nilai ke field versi milik objek ini.
            this.versi = versi;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public List<PelangganData> getPelanggan() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return pelanggan;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setPelanggan(List<PelangganData> pelanggan) {
            // Simpan nilai ke field pelanggan milik objek ini.
            this.pelanggan = pelanggan;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public List<PesananData> getPesanan() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return pesanan;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setPesanan(List<PesananData> pesanan) {
            // Simpan nilai ke field pesanan milik objek ini.
            this.pesanan = pesanan;
        }
    }

    // Wadah JSON saja. Validasi bisnis tetap dilakukan oleh constructor model.
    public static class PelangganData {
        private String id;
        private String nama;
        private String telepon;

        // Jackson memakai constructor kosong saat membaca file JSON.
        public PelangganData() {
        }

        public PelangganData(String id, String nama, String telepon) {
            // Simpan nilai ke field id milik objek ini.
            this.id = id;
            // Simpan nilai ke field nama milik objek ini.
            this.nama = nama;
            // Simpan nilai ke field telepon milik objek ini.
            this.telepon = telepon;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public String getId() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return id;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setId(String id) {
            // Simpan nilai ke field id milik objek ini.
            this.id = id;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public String getNama() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return nama;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setNama(String nama) {
            // Simpan nilai ke field nama milik objek ini.
            this.nama = nama;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public String getTelepon() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return telepon;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setTelepon(String telepon) {
            // Simpan nilai ke field telepon milik objek ini.
            this.telepon = telepon;
        }
    }

    // Wadah JSON saja. Validasi bisnis tetap dilakukan oleh constructor model.
    public static class ItemData {
        private String jenis;
        private String nama;
        private long tarif;
        private BigDecimal jumlah;

        // Jackson memakai constructor kosong saat membaca file JSON.
        public ItemData() {
        }

        public ItemData(String jenis, String nama, long tarif, BigDecimal jumlah) {
            // Simpan nilai ke field jenis milik objek ini.
            this.jenis = jenis;
            // Simpan nilai ke field nama milik objek ini.
            this.nama = nama;
            // Simpan nilai ke field tarif milik objek ini.
            this.tarif = tarif;
            // Simpan nilai ke field jumlah milik objek ini.
            this.jumlah = jumlah;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public String getJenis() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return jenis;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setJenis(String jenis) {
            // Simpan nilai ke field jenis milik objek ini.
            this.jenis = jenis;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public String getNama() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return nama;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setNama(String nama) {
            // Simpan nilai ke field nama milik objek ini.
            this.nama = nama;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public long getTarif() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return tarif;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setTarif(long tarif) {
            // Simpan nilai ke field tarif milik objek ini.
            this.tarif = tarif;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public BigDecimal getJumlah() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return jumlah;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setJumlah(BigDecimal jumlah) {
            // Simpan nilai ke field jumlah milik objek ini.
            this.jumlah = jumlah;
        }
    }

    // Wadah JSON saja. Validasi bisnis tetap dilakukan oleh constructor model.
    public static class PembayaranData {
        private String id;
        private long nominal;
        private String waktu;

        // Jackson memakai constructor kosong saat membaca file JSON.
        public PembayaranData() {
        }

        public PembayaranData(String id, long nominal, String waktu) {
            // Simpan nilai ke field id milik objek ini.
            this.id = id;
            // Simpan nilai ke field nominal milik objek ini.
            this.nominal = nominal;
            // Simpan nilai ke field waktu milik objek ini.
            this.waktu = waktu;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public String getId() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return id;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setId(String id) {
            // Simpan nilai ke field id milik objek ini.
            this.id = id;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public long getNominal() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return nominal;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setNominal(long nominal) {
            // Simpan nilai ke field nominal milik objek ini.
            this.nominal = nominal;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public String getWaktu() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return waktu;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setWaktu(String waktu) {
            // Simpan nilai ke field waktu milik objek ini.
            this.waktu = waktu;
        }
    }

    // Wadah JSON saja. Validasi bisnis tetap dilakukan oleh constructor model.
    public static class PesananData {
        private String id;
        private String pelangganId;
        private String waktu;
        private String status;
        private List<ItemData> items;
        private PembayaranData pembayaran;

        // Jackson memakai constructor kosong saat membaca file JSON.
        public PesananData() {
        }

        public PesananData(String id, String pelangganId, String waktu, String status, List<ItemData> items, PembayaranData pembayaran) {
            // Simpan nilai ke field id milik objek ini.
            this.id = id;
            // Simpan nilai ke field pelangganId milik objek ini.
            this.pelangganId = pelangganId;
            // Simpan nilai ke field waktu milik objek ini.
            this.waktu = waktu;
            // Simpan nilai ke field status milik objek ini.
            this.status = status;
            // Simpan nilai ke field items milik objek ini.
            this.items = items;
            // Simpan nilai ke field pembayaran milik objek ini.
            this.pembayaran = pembayaran;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public String getId() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return id;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setId(String id) {
            // Simpan nilai ke field id milik objek ini.
            this.id = id;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public String getPelangganId() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return pelangganId;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setPelangganId(String pelangganId) {
            // Simpan nilai ke field pelangganId milik objek ini.
            this.pelangganId = pelangganId;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public String getWaktu() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return waktu;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setWaktu(String waktu) {
            // Simpan nilai ke field waktu milik objek ini.
            this.waktu = waktu;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public String getStatus() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return status;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setStatus(String status) {
            // Simpan nilai ke field status milik objek ini.
            this.status = status;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public List<ItemData> getItems() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return items;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setItems(List<ItemData> items) {
            // Simpan nilai ke field items milik objek ini.
            this.items = items;
        }

        // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
        public PembayaranData getPembayaran() {
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return pembayaran;
        }

        // Setter ini dipakai Jackson; objek domain tetap memvalidasi data sesudah dimuat.
        public void setPembayaran(PembayaranData pembayaran) {
            // Simpan nilai ke field pembayaran milik objek ini.
            this.pembayaran = pembayaran;
        }
    }

}
