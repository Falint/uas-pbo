# Alur Pengerjaan Manajemen Laundry

## Tujuan dan cara kerja

Bangun aplikasi desktop laundry untuk satu toko. Kerjakan satu alur kecil sampai bisa diuji dan dipakai melalui GUI, kemudian tambah alur berikutnya. Jangan menunggu semua class selesai sebelum menghubungkan GUI.

Implementasi penuh disiapkan pada branch `uas/codex` atas permintaan pengguna. Gunakan alur ini untuk mempelajari dan meninjau kode secara bertahap. Bukti pelaksanaan berada pada [tiket](docs/tiket/README.md), [laporan](docs/laporan.md), dan [hasil verifikasi](docs/verifikasi.md). Seluruh anggota tetap harus bisa menjelaskan seluruh proyek.

Dokumen ini membedakan tiga hal:

- **Syarat tugas:** ketentuan dari PDF UAS.
- **Praktik umum:** pemisahan logic/UI, test mandiri, dan integrasi bertahap. Tidak ada urutan kerja tunggal yang wajib di industri.
- **Usulan proyek:** fitur, nama class, dan aturan laundry yang boleh disesuaikan tim.

## Syarat tugas yang harus terbukti

| Komponen | Bukti yang harus disiapkan |
| --- | --- |
| Analisis dan desain: 18% | Minimal 6 class domain dengan state, behavior, responsibility, relasi yang tepat, class diagram, dan minimal 3 prinsip SOLID |
| Implementasi OOP: 38% | Encapsulation, inheritance, polymorphism melalui override yang dijalankan, minimal satu abstract class, satu interface, exception handling, dan collection |
| GUI: 14% | Minimal 3 form/layar, layout konsisten, validasi input, serta event handler yang memanggil logic di luar GUI |
| Program dan penyampaian: 30% | Program berjalan, fungsi dasar lengkap, laporan, pembagian tugas, slide, dan video presentasi seluruh anggota |

Kelompok berisi **3–4 mahasiswa**. Kumpulkan source code, laporan, slide, dan video melalui LeADS paling lambat **18 Desember 2026 pukul 23.59 WIB**. Nilai individu bergantung pada penguasaan seluruh proyek. Keterlambatan mengurangi 5 poin per hari, maksimal 20 poin.

## Batas fitur awal

Kerjakan pelanggan, pesanan, layanan kiloan/satuan, total biaya, status proses, pembayaran sederhana, pencarian, dan penyimpanan lokal.

Tunda login, multi-cabang, stok bahan, WhatsApp, payment gateway, dashboard analitik, TUI lengkap, dan installer. Penyimpanan lokal adalah usulan agar aplikasi berguna; PDF tidak mewajibkan database.

## Tahap 0 — Jalankan workspace

- [ ] Ikuti README dan pastikan semua anggota memakai JDK 21.
- [ ] Jalankan `test` dan `javafx:run` melalui wrapper sesuai OS.
- [ ] Pastikan jendela dapat dibuka dan ditutup.
- [ ] Pahami fungsi `pom.xml`, `Main`, dan `WorkspaceTest`.

**Selesai jika:** semua anggota bisa menjalankan workspace tanpa mengubah path lokal dalam proyek.

## Tahap 1 — Tetapkan aturan dan rancangan

Tulis keputusan berikut sebelum membuat class domain:

- [ ] Data pelanggan wajib: usulan awal ID, nama, dan nomor telepon. Simpan nomor telepon sebagai teks.
- [ ] Jenis layanan dan tarif: gunakan beberapa contoh tetap sebelum membuat pengelolaan tarif.
- [ ] Aturan kiloan: berat boleh desimal atau tidak, minimum berat, serta cara pembulatan biaya.
- [ ] Aturan satuan: jumlah berupa bilangan bulat positif.
- [ ] Satu pesanan dapat memiliki satu atau beberapa item layanan.
- [ ] Kapan pembayaran dilakukan: usulan awal satu pembayaran lunas, tanpa cicilan/refund.
- [ ] Status proses: usulan awal diterima, diproses, siap diambil, selesai. Tentukan perpindahan yang sah dan aturan pengambilan.
- [ ] Pisahkan status proses dari status pembayaran.
- [ ] Tentukan perilaku data kosong, input salah, pesanan tidak ditemukan, dan pembayaran berulang.

Gunakan rupiah bulat dalam `long` atau `BigDecimal` sesuai aturan pembulatan. Gunakan `BigDecimal` untuk berat desimal. Hindari `double` untuk nominal uang; cegah nilai negatif dan overflow saat menghitung total.

Rancangan class awal yang bisa dipakai:

| Class | State utama | Behavior dan tanggung jawab |
| --- | --- | --- |
| `Pelanggan` | ID, nama, telepon | Menjaga identitas dan validitas data pelanggan |
| `LayananLaundry` (abstract) | Identitas layanan, tarif | Menetapkan kontrak perhitungan biaya |
| `LayananKiloan` | Data layanan kiloan | Menghitung biaya berdasarkan berat dan aturan kiloan |
| `LayananSatuan` | Data layanan satuan | Menghitung biaya berdasarkan jumlah barang |
| `ItemPesanan` | Layanan, berat/jumlah, harga yang disepakati | Menjaga rincian dan menghitung subtotal |
| `PesananLaundry` | ID, pelanggan, item, status | Menjaga aturan pesanan, total, dan perpindahan status |
| `Pembayaran` | Identitas pembayaran, nominal, waktu | Merepresentasikan pembayaran yang sah |

Nama dan pembagian ini adalah usulan, bukan kerangka kode yang sudah dibuat. Rancang kontrak jumlah/satuan dengan jelas sebelum menentukan signature method. Hindari class kosong yang hanya dibuat untuk memenuhi hitungan.

Relasi awal: pesanan berasosiasi dengan pelanggan; pesanan memiliki item melalui composition; item merujuk layanan; layanan kiloan dan satuan mewarisi layanan abstrak. Pelanggan dan katalog layanan dapat tetap ada tanpa sebuah pesanan. Tentukan relasi pembayaran berdasarkan aturan yang disepakati, bukan sekadar agar seluruh jenis relasi muncul di diagram.

**Selesai jika:** ada aturan tertulis, contoh satu transaksi, tabel state/behavior/responsibility, serta rancangan class diagram awal.

## Tahap 2 — Selesaikan alur hitung pesanan kiloan

- [ ] Buat hanya class yang dibutuhkan untuk pelanggan, layanan kiloan, item, dan pesanan.
- [ ] Gunakan field `private` dan constructor/method yang menjaga validitas objek.
- [ ] Hindari setter bebas untuk total, status, dan nilai lain yang harus mengikuti aturan.
- [ ] Gunakan collection, misalnya `ArrayList`, untuk rincian dinamis. Jangan membiarkan pemanggil mengubah collection internal tanpa validasi.
- [ ] Letakkan perhitungan di domain, bukan pada `Main` atau tombol GUI.
- [ ] Buat JUnit test untuk tarif/berat valid, berat nol/negatif, pembulatan, dan total beberapa item sesuai aturan tahap 1.

Contoh penerimaan: dengan tarif contoh Rp7.000/kg, pesanan 3 kg menghasilkan Rp21.000. Tambahkan contoh berat pecahan berdasarkan keputusan pembulatan tim.

`Main` tetap menjadi entry point GUI. Jika perlu percobaan console sementara, jangan menjadikannya pengganti automated test atau menaruh logic bisnis di sana.

**Selesai jika:** perhitungan dan input tidak valid dapat diperiksa lewat test tanpa membuka GUI.

## Tahap 3 — Hubungkan satu alur ke GUI

- [ ] Buat layar awal pesanan: pilih/isi pelanggan, pilih layanan, isi berat, dan tampilkan total.
- [ ] Saat tampilan berkembang, pindahkan penyusunan layar ke package `ui`; `Main` cukup menyiapkan objek dan membuka layar.
- [ ] Handler membaca input, memanggil domain, dan menampilkan hasil/error. Jangan menyalin rumus ke handler.
- [ ] Tangani kegagalan parsing dan exception validasi yang relevan. Jangan menangkap semua exception lalu menampilkan pesan sukses.
- [ ] Periksa field kosong, berat salah, berat valid, dan koreksi input setelah error.

**Selesai jika:** satu pesanan kiloan dapat dibuat melalui GUI dan hasilnya sama dengan automated test.

## Tahap 4 — Tambahkan layanan satuan dan alur operasional

- [ ] Implementasikan layanan satuan melalui hierarki yang sama.
- [ ] Pastikan perhitungan dipanggil melalui kontrak `LayananLaundry` dan override kedua jenis benar-benar berjalan.
- [ ] Tambahkan test biaya satuan, penolakan jumlah pecahan/nol/negatif, serta pesanan dengan jenis layanan berbeda.
- [ ] Implementasikan perpindahan status dan pembayaran sesuai aturan tahap 1.
- [ ] Uji perpindahan tidak sah, nominal salah, dan pembayaran berulang.
- [ ] Tambahkan pencarian pelanggan/pesanan dan penanganan hasil kosong.

Lengkapi minimal tiga layar:

1. **Pelanggan:** daftar, tambah, dan pencarian pelanggan.
2. **Pesanan Baru:** pelanggan, layanan, item, dan total.
3. **Daftar/Detail Pesanan:** pencarian, rincian, status, dan pembayaran.

Jika alur beberapa objek mulai rumit, tambahkan class service untuk koordinasi yang dibutuhkan. Jangan membuat service untuk setiap class secara otomatis.

**Selesai jika:** pelanggan bisa bertransaksi, pesanan bisa diproses, dibayar, dan diselesaikan sesuai aturan; kedua jenis layanan didemonstrasikan.

## Tahap 5 — Tambahkan penyimpanan lokal dan buktikan SOLID

- [ ] Pilih satu format penyimpanan lokal untuk pelanggan dan pesanan. Bandingkan kebutuhan dahulu sebelum memilih file atau database.
- [ ] Buat satu interface penyimpanan yang benar-benar dipakai, misalnya `PenyimpananPesanan`, beserta satu implementasi nyata. Tidak perlu membuat beberapa backend.
- [ ] Berikan implementasi penyimpanan dari `Main` ke pemakai melalui constructor. Pemakai bergantung pada interface untuk membuktikan DIP.
- [ ] Pisahkan akses file dari domain dan handler GUI.
- [ ] Gunakan `Path`/`Files`, UTF-8 jika berbasis teks, dan lokasi yang tidak bergantung pada nama pengguna/OS tertentu.
- [ ] Tangani file belum ada, data rusak, dan kegagalan menulis. Jangan menimpa data lama yang gagal dibaca dengan data kosong.
- [ ] Jaga hubungan ID pelanggan/pesanan dan harga pesanan yang sudah disepakati saat menyimpan/memuat data.
- [ ] Buat test penyimpanan dengan folder sementara JUnit `@TempDir`, bukan folder data pengguna.
- [ ] Tutup lalu buka aplikasi dan periksa data tetap tersedia.

Tiga prinsip SOLID yang direncanakan:

| Prinsip | Bukti pada kode akhir |
| --- | --- |
| SRP | Tampilan, aturan bisnis, dan akses penyimpanan memiliki tanggung jawab terpisah |
| OCP | Perhitungan memanggil kontrak layanan; penambahan jenis layanan tidak mengharuskan perubahan rumus pada pesanan |
| DIP | Pemakai penyimpanan menerima interface; `Main` memilih implementasi konkretnya |

Menambahkan abstract class/interface saja belum membuktikan prinsip tersebut. Tunjukkan pemakai dan alur nyata dalam kode serta laporan.

**Selesai jika:** data bertahan setelah restart, kegagalan penyimpanan tidak menyembunyikan kehilangan data, dan tiga prinsip dapat dijelaskan memakai class nyata.

## Tahap 6 — Verifikasi, laporan, dan presentasi

- [ ] Jalankan `clean verify` melalui wrapper.
- [ ] Jalankan GUI pada komputer Windows/macOS/Linux yang benar-benar akan dipakai tim dan saat demonstrasi. Catat OS/JDK yang sudah diuji.
- [ ] Periksa layout saat jendela diubah ukurannya, label input, urutan Tab, pesan error, daftar kosong, dan pencegahan submit berulang.
- [ ] Demo: tambah pelanggan, buat pesanan kiloan dan satuan, periksa total, ubah status, bayar, selesaikan, lalu restart.
- [ ] Cocokkan class diagram akhir dengan kode, termasuk visibility, inheritance, interface, multiplicity, dan relasi.
- [ ] Tulis laporan: kebutuhan, state/behavior/responsibility, penjelasan source code, OOP, SOLID, hasil uji, pembagian tugas, serta keterbatasan.
- [ ] Susun slide dan rekam video dengan semua anggota menjelaskan dan mendemonstrasikan bagian proyek.
- [ ] Minta setiap anggota menjelaskan bagian yang tidak ditulisnya.
- [ ] Coba source dari salinan folder baru dengan mengikuti README; sertakan `.mvn`, `mvnw`, `mvnw.cmd`, dan `pom.xml` dalam pengumpulan.
- [ ] Periksa source code, laporan, slide, dan video sebelum unggah LeADS.

**Selesai jika:** semua syarat tugas memiliki bukti, proyek bisa dijalankan dari petunjuk, dan tidak ada error penting yang disembunyikan.

## Target waktu

| Tanggal 2026 | Target |
| --- | --- |
| 27–30 November | Workspace, aturan bisnis, dan rancangan awal |
| 1–4 Desember | Perhitungan kiloan beserta test dan satu alur GUI |
| 5–9 Desember | Layanan satuan, pelanggan, status, pembayaran, dan tiga layar |
| 10–13 Desember | Penyimpanan, pengujian lintas komputer, dan perbaikan |
| 14–16 Desember | Laporan, diagram akhir, slide, dan video |
| 17–18 Desember | Verifikasi salinan baru dan pengumpulan sebelum 23.59 WIB |

Mulai sekarang dari **tahap 0**, lalu tulis keputusan **tahap 1**. Jangan menambah fitur di luar batas awal sebelum alur wajib selesai.
