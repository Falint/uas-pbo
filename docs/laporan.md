# Laporan Proyek UAS PBO — Manajemen Laundry

**Mata kuliah:** Pemrograman Berorientasi Objek, INF124308. **Tahun akademik:** 2026/2027. **Branch implementasi:** `uas/codex`.

Dokumen ini menjelaskan implementasi yang tersedia. Identitas, pembagian tugas nyata, persetujuan seluruh anggota, format akhir dosen, dan rekaman presentasi masih harus dilengkapi tim. Tidak ada klaim bahwa seluruh anggota telah memahami atau meninjau proyek.

| Anggota | Nama / NIM | Kontribusi nyata dan bagian yang sudah dipahami |
| --- | --- | --- |
| 1 | Belum diisi | Belum dikonfirmasi |
| 2 | Belum diisi | Belum dikonfirmasi |
| 3 | Belum diisi | Belum dikonfirmasi |
| 4, bila ada | Belum diisi | Belum dikonfirmasi |

## 1. Masalah, tujuan, dan batas sistem

Petugas laundry perlu menghubungkan pelanggan, rincian cucian, biaya, status proses, dan pembayaran. Pencatatan yang terpisah menyulitkan penelusuran pesanan dan pengambilan. Aplikasi desktop ini mengelola satu toko secara lokal, tanpa layanan server.

Petugas menambahkan pelanggan, membuat pesanan dengan satu atau beberapa item, memperbarui status cucian, mencatat pelunasan, dan menyerahkan cucian yang siap serta lunas. Pencarian tersedia pada pelanggan dan pesanan. Data dimuat kembali setelah restart.

Login, multi-cabang, pengelolaan stok, katalog dinamis, pengeditan transaksi tersimpan, cicilan/refund, payment gateway, cloud, dan installer tidak termasuk cakupan. Keputusan ini menjaga fokus pada rubrik OOP dan alur operasional yang dapat dipahami seluruh anggota.

## 2. Aturan bisnis

- Pelanggan memiliki ID bertipe String, nama tidak kosong, dan telepon 8–15 digit dengan `+` opsional. Nomor telepon adalah `String` agar awalan nol terjaga. Telepon tidak wajib unik karena pelanggan berbeda dapat memakai nomor yang sama.
- Layanan kiloan memiliki tarif awal Rp7.000/kg. Berat minimal 1 kg dengan paling banyak dua angka pecahan yang bermakna. Nilai `1.000` sama dengan 1 kg. GUI menerima koma maupun titik desimal, tanpa pemisah ribuan.
- Layanan selimut memiliki tarif Rp20.000/pcs dengan jumlah bulat positif.
- Berat memakai `BigDecimal`; nominal memakai `long`. Perkalian dibulatkan `HALF_UP` ke rupiah dan dikonversi secara exact. Total dijumlahkan memakai `Math.addExact` agar overflow ditolak.
- Pesanan wajib memiliki pelanggan dan minimal satu item. Keranjang dapat mencampur kiloan dan satuan. Tarif item bersifat immutable dan disimpan bersama transaksi.
- Status berurutan `DITERIMA`, `DIPROSES`, `SIAP_DIAMBIL`, `SELESAI`. Pembayaran terpisah dari status proses. Pembayaran dilakukan sekali dengan nominal tepat sebesar total; pengambilan membutuhkan status siap dan sudah lunas.
- Pembayaran menyimpan ID bertipe String dan waktu. Waktu pembayaran tidak boleh mendahului waktu pesanan. Waktu disimpan sebagai ISO `Instant` dan ditampilkan mengikuti zona waktu komputer.

Contoh: 1,25 kg × Rp7.000 = Rp8.750; dua selimut × Rp20.000 = Rp40.000; total Rp48.750. Berat 0,5 kg atau jumlah selimut 1,5 ditolak. Tarif contoh Rp7.001 × 1,5 kg menghasilkan Rp10.502 setelah pembulatan.

## 3. Analisis class, state, behavior, dan responsibility

| Class domain | State utama | Behavior / responsibility |
| --- | --- | --- |
| `Pelanggan` | ID bertipe String, nama, telepon | Menjaga validitas identitas dan kontak pelanggan |
| `LayananLaundry` | Nama dan tarif | Abstract class yang menetapkan kontrak hitung biaya dan metadata satuan |
| `LayananKiloan` | State dari induk | Override biaya dengan berat minimal 1 kg dan presisi dua digit |
| `LayananSatuan` | State dari induk | Override biaya dengan jumlah barang bulat positif |
| `ItemPesanan` | Layanan, jumlah, subtotal | Memanggil perhitungan polymorphic dan menyimpan rincian immutable |
| `PesananLaundry` | ID bertipe String, pelanggan, item, waktu, status, pembayaran, total | Menjaga total dan aturan tindakan transaksi |
| `Pembayaran` | ID bertipe String, nominal, waktu | Merepresentasikan satu pembayaran sah |

`StatusPesanan` adalah enum, bukan pengganti class domain. `PengelolaLaundry` mengoordinasikan collection pelanggan/pesanan; `DataLaundry` merupakan snapshot immutable untuk penyimpanan. `PenyimpananLaundry` menetapkan kebutuhan I/O, sedangkan `PenyimpananFile` mengimplementasikan JSON. Empat class UI menyusun tampilan dan event; `Main` merakit dependency dan lifecycle.

### Class diagram

![Class diagram](diagram/class-diagram.svg)

[Buka SVG dalam ukuran penuh](diagram/class-diagram.svg). [Source DOT yang dapat diedit](diagram/class-diagram.dot). Diagram menampilkan atribut serta operasi utama; getter/helper pendukung dan DTO JSON internal tidak seluruhnya ditampilkan agar diagram tetap terbaca. Constructor turunan ditulis pada source masing-masing.

Relasi pesanan–pelanggan merupakan association: pelanggan dapat ada tanpa pesanan dan tetap dirujuk setelah suatu versi pesanan diganti. Pesanan–item dan pesanan–pembayaran merupakan composition pada aggregate transaksi: item/pembayaran tidak dikelola secara independen oleh pengguna. Snapshot menampung collection pelanggan dan pesanan melalui aggregation; daftar snapshot dapat diganti sementara entitas tetap direferensikan. Subclass layanan memiliki relasi inheritance ke class abstrak. Implementasi file merealisasikan interface penyimpanan.

## 4. Narasi source code dan penerapan OOP

### Encapsulation dan validasi

Field domain bersifat `private final`. Constructor menolak state tidak valid. Daftar item disalin memakai `List.copyOf`, sehingga perubahan daftar input atau pemanggilan `clear()` dari luar tidak mengubah pesanan. Tidak ada setter bebas untuk total, status, atau pembayaran.

`PesananLaundry` bersifat immutable. `proses()`, `siapkan()`, `bayar()`, dan `selesaikan()` memvalidasi tindakan lalu menghasilkan versi baru dengan ID bertipe String yang sama. Versi lama tetap utuh. Ini membantu service menyimpan kandidat ke disk sebelum menjadikannya state aktif.

### Abstract class, inheritance, dan polymorphism

`LayananLaundry` menyimpan nama/tarif dan mendeklarasikan `hitungBiaya(BigDecimal)`. `LayananKiloan` serta `LayananSatuan` meng-override method tersebut karena batas jumlah masing-masing berbeda. Tidak semua nilai desimal positif sah untuk semua jenis; satuan jumlah merupakan bagian kontrak layanan.

Pemanggilan nyata berada pada constructor `ItemPesanan`:

```java
this.subtotal = layanan.hitungBiaya(jumlah);
```

Variabel bertipe `LayananLaundry`, tetapi Java menjalankan override milik objek yang dipilih. `FormPesanan` menawarkan kedua layanan dari katalog pengelola, lalu membuat item melalui kontrak tersebut. `PesananLaundry` menjumlahkan subtotal tanpa percabangan jenis layanan.

### Interface dan collection

`PenyimpananLaundry` memiliki `muat()`, `simpan(DataLaundry)`, dan `close()`. `PengelolaLaundry` menerima interface melalui constructor. `Main` memilih implementasi `PenyimpananFile`; unit test dapat memberikan implementasi memori yang sengaja gagal menulis.

Snapshot memakai `List` immutable. Pengelola membuat `ArrayList` kandidat untuk perubahan. Loader memakai `LinkedHashMap` untuk mempertahankan urutan dan menghubungkan ID bertipe String pelanggan dengan pesanan. `HashSet` mendeteksi ID bertipe String duplikat. UI menggunakan `ObservableList` hanya untuk draft dan tabel; JavaFX tidak masuk ke model/service.

### Exception handling

Domain memakai `IllegalArgumentException` untuk input tidak valid dan `IllegalStateException` untuk tindakan yang tidak sesuai state. Konversi jumlah di UI menolak format ambigu. Kesalahan file dikembalikan sebagai `IOException` dengan konteks lokasi, bukan diubah menjadi sukses atau data kosong.

Handler GUI memakai `try/catch` dan memanggil pengelola langsung. Setelah operasi berhasil, `TampilanUtama.berhasil()` memperbarui daftar dan pesan status. State aktif baru diganti sesudah `simpan` berhasil. Jika simpan gagal, draft tidak dibersihkan dan pesan sukses tidak ditampilkan. Operasi file berjalan pada thread GUI agar urutan kode mudah diikuti; konsekuensinya jendela dapat tersendat pada disk lambat atau data besar.

`PesananLaundry.getPembayaran()` mengembalikan objek `Pembayaran` atau `null` jika belum dibayar. `isLunas()` menyediakan pemeriksaan boolean yang dipakai GUI dan penyimpanan. Perubahan ini menggantikan API `Optional` sebelumnya. Model pesanan tetap membuat salinan saat status atau pembayaran berubah; tidak ada setter status bebas.

Kode pembelajaran memakai tipe eksplisit, loop, dan percabangan biasa. Komentar bahasa Indonesia menjelaskan konsep Java dan bagian file/GUI yang lebih lanjut. Penjelasan tidak mengganti syarat validasi atau perlindungan data.

## 5. SOLID pada implementasi

| Prinsip | Class/alur nyata | Alasan desain |
| --- | --- | --- |
| SRP | `PesananLaundry`, `PenyimpananFile`, `FormPesanan` | Aturan transaksi, format file, dan interaksi form memiliki alasan perubahan yang berbeda |
| OCP | `LayananLaundry`, `LayananKiloan`, `LayananSatuan`, `ItemPesanan` | Rumus dapat ditambah melalui subclass; item/pesanan tidak memilih rumus berdasarkan jenis |
| DIP | `PengelolaLaundry(PenyimpananLaundry)` dan perakitan pada `Main` | Koordinasi transaksi bergantung pada kontrak penyimpanan, bukan JSON atau lokasi file tertentu |

OCP tidak berarti semua file pasti bebas perubahan ketika jenis layanan baru ditambah: katalog dan pemetaan format penyimpanan tetap harus mengenali jenis baru. Bukti OCP di sini berada pada pemilihan rumus transaksi. Constructor injection tidak membutuhkan framework tambahan.

## 6. GUI dan event handling

`Main.start()` membuat penyimpanan, memuat data melalui pengelola, lalu membuka `TampilanUtama`. Bila data rusak, startup melepaskan resource, menampilkan error, dan berhenti untuk melindungi file lama. `Main.stop()` melepaskan lock saat aplikasi ditutup.

`TampilanUtama` menyediakan navigasi tiga layar, dialog, format tampilan, dan pemberitahuan hasil operasi. Semua layar memakai pengelola yang sama. Refresh terjadi setelah operasi berhasil atau ketika navigasi berpindah.

| Layar | Perilaku |
| --- | --- |
| Pelanggan | Tambah nama/telepon, tampilkan tabel, cari nama/telepon/ID |
| Pesanan baru | Pilih pelanggan, layanan, jumlah, tambahkan/hapus item draft, lihat total, simpan |
| Daftar pesanan | Cari ID/nama/telepon, pilih rincian, proses, tandai siap, konfirmasi lunas, konfirmasi pengambilan |

![Layar pelanggan](gambar/pelanggan.png)

![Pesanan campuran](gambar/pesanan-baru.png)

![Daftar dan rincian pesanan](gambar/daftar-pesanan.png)

Screenshot berasal dari smoke test GUI menggunakan data sintetis. Label input dihubungkan dengan control, focus keyboard ditandai CSS, empty state tersedia, layout memakai container JavaFX yang dapat menyesuaikan ukuran, dan tindakan pembayaran/pengambilan membutuhkan konfirmasi. Pengujian keyboard manual oleh anggota masih perlu dicatat.

## 7. Penyimpanan, keamanan data, dan portabilitas

JSON menggunakan versi format `1` dan class penampung internal dengan constructor kosong, getter, dan setter untuk Jackson. `DataLaundry` juga merupakan class biasa dengan getter, bukan record. Jackson tidak diaktifkan untuk deserialisasi class arbitrary. Unknown property, duplicate key, trailing JSON, referensi pelanggan hilang, ID duplikat, serta state domain tidak valid ditolak. Timestamp disimpan sebagai teks ISO agar tidak membutuhkan module tambahan.

Tarif layanan tiap item ikut disimpan. Loader membangun layanan dengan tarif transaksi tersebut, bukan mengambil tarif katalog saat startup. Total dihitung kembali dari rincian tervalidasi; total turunan tidak disimpan sebagai sumber kebenaran kedua.

Penulisan membuat temporary file pada direktori data, menulis JSON lengkap, melakukan `force(true)`, lalu `Files.move` dengan `ATOMIC_MOVE` dan `REPLACE_EXISTING`. Tidak ada fallback penulisan langsung yang bisa memotong file lama. Filesystem tanpa dukungan atomic replacement ditolak untuk operasi simpan. Lock file mencegah dua instance memakai satu lokasi bersamaan.

Lokasi default berada pada home pengguna, dapat diganti melalui `laundry.data.dir`. Akses path memakai `Path`/`Files`. JavaFX native dependency mengikuti OS/arsitektur. JAR biasa bukan installer mandiri; pengguna masih memerlukan JDK dan menjalankan wrapper. Windows/macOS belum dianggap lulus hanya karena konfigurasi portable.

## 8. Hasil pengujian

Lihat [catatan verifikasi](verifikasi.md) untuk perintah, lingkungan, hasil akhir, dan batas pengujian. Unit test memakai expected value yang diketahui, bukan menyalin algoritma sebagai oracle. Test file memakai `@TempDir` dan tidak menyentuh data pengguna.

Skenario utama mencakup domain, pencarian, pembayaran/status, state setelah gagal simpan, JSON invalid, lock, data demo, parser, startup `Main`, alur GUI campuran, submit berulang, kegagalan tulis melalui GUI, ukuran jendela, dan restart.

## 9. Pembagian tugas dan persiapan pengumpulan

Implementasi branch disiapkan dengan bantuan Codex atas permintaan pengguna. Isi tabel anggota dengan kontribusi yang benar-benar dikerjakan dan jangan mengklaim bagian yang belum dipahami. Setiap anggota perlu meninjau seluruh source, mengulang demo, dan menjelaskan bagian di luar tugasnya.

Gunakan [slide](presentasi.html) dan [naskah demo](naskah-demo.md) sebagai bahan yang dapat diedit. Nama/NIM, pembagian bicara, tinjauan tim, video seluruh anggota, dan bukti pengumpulan LeADS belum tersedia. Deadline PDF adalah **18 Desember 2026 pukul 23.59 WIB**.

## Referensi

- [Petunjuk JavaFX dengan Maven](https://openjfx.io/openjfx-docs/maven)
- [Apache Maven Wrapper](https://maven.apache.org/tools/wrapper/)
- [JUnit 5.14.2](https://docs.junit.org/5.14.2/user-guide/)
- [Jackson 2.21](https://github.com/FasterXML/jackson/wiki/Jackson-Release-2.21)
