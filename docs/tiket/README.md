# Peta Tiket Manajemen Laundry

Mulai dari [TKT-001](001-validasi-workspace.md), kemudian ikuti urutan di bawah. Folder ini adalah daftar pekerjaan, bukan bukti bahwa fiturnya sudah dibuat atau diuji.

Petunjuk menjalankan aplikasi ada di [README proyek](../../README.md). Gambaran tahap dan rubrik UAS ada di [alur pengerjaan](../../ALUR-PENGERJAAN.md).

## Cara menggunakan tiket

1. Buka tiket yang dependensinya sudah selesai.
2. Isi penanggung jawab dan ubah status dari `TODO` menjadi `DOING`.
3. Kerjakan langkah serta test pada tiket. Jangan membuat semua file rencana sekaligus.
4. Catat hasil verifikasi di bagian bukti; tulis kegagalan apa adanya.
5. Ubah menjadi `REVIEW` dan minta review dengan menyebut ID tiket, perubahan, dan bagian yang belum dipahami.
6. Setelah kriteria selesai terpenuhi dan hasil review ditangani, ubah menjadi `DONE`.

Gunakan `BLOCKED` bila ada hambatan nyata dan tulis penyebabnya. Status dalam masing-masing file tiket menjadi sumber kebenaran; tabel indeks tidak menyimpan salinan status. Status awal tiket adalah `TODO`. Implementasi teknis kini tersedia pada branch `uas/codex`; status dan bukti aktual berada pada masing-masing tiket. `REVIEW` menandakan peninjauan atau verifikasi anggota yang belum dikonfirmasi; video dan pengumpulan tetap dicatat belum selesai. Prasyarat teknis dikerjakan berurutan, sementara pemeriksaan manusia tetap terbuka.

## Urutan pengerjaan

| Tiket | Hasil yang dituju | Prasyarat |
| --- | --- | --- |
| [TKT-001](001-validasi-workspace.md) | Workspace berjalan di komputer anggota | Tidak ada |
| [TKT-002](002-aturan-dan-rancangan.md) | Aturan bisnis dan rancangan class disepakati | 001 |
| [TKT-003](003-pelanggan-dan-layanan-kiloan.md) | Pelanggan dan perhitungan layanan kiloan teruji | 002 |
| [TKT-004](004-item-dan-pesanan.md) | Pesanan memiliki item dan total yang benar | 003 |
| [TKT-005](005-gui-pesanan-kiloan.md) | Satu pesanan kiloan bisa dibuat melalui GUI | 004 |
| [TKT-006](006-layanan-satuan-dan-polymorphism.md) | Dua jenis layanan berjalan melalui polymorphism | 005 |
| [TKT-007](007-pelanggan-dan-pencarian.md) | Pelanggan bisa dikelola, dicari, dan dipilih | 006 |
| [TKT-008](008-status-dan-pembayaran.md) | Status dan pembayaran mengikuti aturan | 007 |
| [TKT-009](009-penyimpanan-lokal.md) | Data bertahan setelah aplikasi ditutup | 008 |
| [TKT-010](010-tiga-layar-dan-integrasi.md) | Tiga layar terhubung dalam alur lengkap | 009 |
| [TKT-011](011-verifikasi-lintas-os.md) | Build, test, dan demo diperiksa di komputer tim | 010 |
| [TKT-012](012-laporan-dan-diagram.md) | Laporan dan class diagram sesuai kode akhir | 011 |
| [TKT-013](013-presentasi-dan-pengumpulan.md) | Slide, video, dan paket pengumpulan siap | 012 |

Urutan ini membantu belajar secara bertahap, bukan standar industri yang wajib. Rangka laporan dan catatan desain boleh mulai ditulis sejak TKT-002; TKT-012 memfinalisasinya setelah implementasi diverifikasi.

## Garis besar fitur

Satu toko menerima pelanggan, membuat pesanan kiloan/satuan, menghitung total, memperbarui status, mencatat pembayaran, dan menyimpan data lokal. Minimal tiga layar: Pelanggan, Pesanan Baru, dan Daftar/Detail Pesanan.

Login, multi-cabang, stok bahan, WhatsApp, payment gateway, dashboard analitik, TUI lengkap, dan installer berada di luar scope awal.

## Rencana struktur file

Struktur berikut adalah arah penempatan. File model, service, penyimpanan, UI, dan test telah dibuat sesuai kebutuhan tiket. Struktur akhir juga memiliki DataLaundry, TampilanUtama, InputJumlah, dan CSS. Jangan menambah class/interface tanpa tanggung jawab nyata.

```text
src/main/java/id/ac/laundry/
    Main.java
    model/
        Pelanggan.java
        LayananLaundry.java       # abstract class
        LayananKiloan.java
        LayananSatuan.java
        ItemPesanan.java
        PesananLaundry.java
        StatusPesanan.java        # enum, bukan pengganti class domain
        Pembayaran.java
    service/
        PengelolaLaundry.java     # koordinasi pelanggan dan pesanan bersama
    penyimpanan/
        PenyimpananLaundry.java   # interface, diperkenalkan saat penyimpanan dibuat
        PenyimpananFile.java      # satu implementasi lokal
    ui/
        FormPesanan.java
        FormPelanggan.java
        DaftarPesanan.java

src/test/java/id/ac/laundry/
    WorkspaceTest.java
    model/
        PelangganTest.java
        LayananKiloanTest.java
        LayananSatuanTest.java
        ItemPesananTest.java
        PesananLaundryTest.java
        PembayaranTest.java
    service/
        PengelolaLaundryTest.java
    penyimpanan/
        PenyimpananFileTest.java
```

Nama dapat disesuaikan saat review. `PengelolaLaundry` menampung koordinasi yang benar-benar dipakai, bukan seluruh rumus bisnis. Tidak perlu membuat service, repository, atau controller untuk setiap class.

## Alur antarfile saat aplikasi digunakan

1. `Main` menyiapkan objek bersama, memilih penyimpanan saat fitur tersebut tersedia, lalu membuka tampilan JavaFX.
2. File dalam `ui` membaca input dan menampilkan hasil. Handler memanggil method domain atau `PengelolaLaundry`; handler tidak menghitung harga atau membaca file sendiri.
3. `PengelolaLaundry` mengoordinasikan daftar pelanggan/pesanan dan tindakan yang melibatkan beberapa objek. Semua layar memakai pengelola yang sama.
4. File dalam `model` menjaga aturan: data pelanggan, biaya layanan, rincian, total, perpindahan status, dan pembayaran. Model tidak mengimpor JavaFX atau mengakses disk.
5. Saat TKT-009 dikerjakan, pengelola menerima `PenyimpananLaundry` melalui constructor. `Main` memilih `PenyimpananFile` sebagai implementasinya. Detail format file tetap berada di implementasi tersebut.
6. File dalam `src/test/java` memanggil model, pengelola, atau penyimpanan langsung. Test bisnis tidak membuka GUI; test file memakai folder sementara.

Pada TKT-003/TKT-004, model dapat diuji sendiri. Pada TKT-005, form pertama boleh langsung memanggil model. Koordinasi daftar bersama baru diperkenalkan ketika diperlukan pada TKT-007.

## Pemetaan syarat UAS

| Syarat | Tiket pembuktian utama |
| --- | --- |
| Minimal 6 class domain dan relasi | 002, 003, 004, 006, 008, 012 |
| Encapsulation | 003, 004, 008 |
| Abstract class dan inheritance | 003, 006 |
| Polymorphism melalui override yang dijalankan | 006, 010 |
| Interface dan DIP | 009, 012 |
| Exception handling | 003, 005, 008, 009 |
| Collection framework | 004, 007 |
| SRP, OCP, DIP dengan alasan nyata | 006, 009, 012 |
| Minimal 3 layar dan event handling | 005, 007, 010 |
| Program, laporan, slide, dan video | 011, 012, 013 |

## Target waktu

| Tanggal 2026 | Target tiket |
| --- | --- |
| 27–30 November | 001–002 |
| 1–4 Desember | 003–005 |
| 5–9 Desember | 006–008 |
| 10–13 Desember | 009–011 |
| 14–16 Desember | 012 dan persiapan 013 |
| 17–18 Desember | Pemeriksaan akhir dan pengumpulan 013 |

Deadline PDF: **18 Desember 2026, pukul 23.59 WIB melalui LeADS**. Jadwal ini adalah target tim, bukan tambahan ketentuan dosen.
