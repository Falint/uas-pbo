# Panduan membuat Manajemen Laundry dari awal

Acuan: kode pada branch `uas/codex`, 29 November 2026. Urutan di bawah adalah urutan **membangun dan belajar**, bukan urutan program dijalankan.

**Mulai dari `Pelanggan.java`. Selesaikan constructor dan tiga getter-nya dahulu.** Setelah bisa membuat satu pelanggan dan membaca datanya, lanjut ke layanan laundry.

Dokumen ini menjelaskan semua class produksi, method yang ditulis dalam proyek, alur utama, dan pekerjaan sampai pengumpulan UAS. Method bawaan Java/JavaFX tidak didaftar seluruhnya.

## Cara memakai panduan

1. Kerjakan satu tahap.
2. Buka tautan source pada tahap tersebut sebagai contoh.
3. Pahami data yang disimpan dan fungsi method-nya.
4. Coba contoh hasil pada bagian **Selesai kalau**.
5. Baru pindah tahap berikutnya.

Diagram memakai Mermaid. Pada editor yang mendukung Mermaid, bloknya tampil sebagai gambar. Di LazyVim tanpa preview Mermaid, bloknya tetap bisa dibaca sebagai teks; penjelasan di bawah diagram tetap lengkap.

Urutan ini mengikuti ketergantungan kode akhir: class yang dibutuhkan dibuat lebih dahulu. [Tiket lama](tiket/README.md) membagi pekerjaan menurut fitur, sehingga nomor tahap di sini tidak sama dengan nomor tiket. Untuk tiket 002, cukup pahami aturan, class, relasi, dan alasan tiga prinsip SOLID; implementasi mulai setelah rancangan itu jelas.

## 1. Gambaran hasil akhirnya

Petugas menambahkan pelanggan, membuat pesanan, memproses cucian, mencatat pembayaran, lalu menyerahkan cucian. Data tersimpan ke file dan dibaca lagi saat aplikasi dibuka.

```mermaid
flowchart TD
    A[Tambah pelanggan] --> B[Pilih pelanggan untuk pesanan]
    B --> C[Pilih layanan dan isi berat atau jumlah]
    C --> D[Tambahkan item ke draft]
    D --> E{Masih ada cucian lain?}
    E -->|Ya| C
    E -->|Tidak| F[Simpan pesanan: DITERIMA]
    F --> G[Mulai proses: DIPROSES]
    G --> H[Tandai siap: SIAP_DIAMBIL]
    H --> I{Sudah lunas?}
    I -->|Belum| J[Catat pembayaran tepat sebesar total]
    J --> K[Konfirmasi penyerahan cucian]
    I -->|Sudah| K
    K --> L[SELESAI]
```

Diagram ini menunjukkan contoh urutan pelayanan. Pembayaran juga boleh dilakukan saat status masih DITERIMA atau DIPROSES. Pembayaran tidak otomatis memajukan status cucian.

Aturan yang harus dipahami sebelum menulis kode:

| Bagian | Aturan |
| --- | --- |
| Pelanggan | ID teks, nama wajib, telepon 8–15 digit dengan `+` opsional di depan |
| ID | Dibuat pengelola: `PLG1`, `PES1`, `BYR1`; cari nomor yang belum digunakan |
| Kiloan | Rp7.000/kg, minimal 1 kg, maksimal dua angka pecahan bermakna |
| Satuan | Selimut Rp20.000/pcs, jumlah bulat positif |
| Pesanan | Satu pelanggan, minimal satu item; boleh mencampur layanan |
| Total | Jumlah seluruh subtotal; uang memakai `long` dalam rupiah |
| Pembayaran | Sekali, tepat sebesar total, waktunya tidak sebelum pesanan |
| Pengambilan | Hanya ketika siap diambil dan sudah lunas |
| Simpan gagal | Data aktif sebelumnya dipertahankan; tampilkan pesan error |

## 2. Peta bagian program

```mermaid
flowchart TD
    Main[Main: merakit dan membuka aplikasi] --> UI[TampilanUtama: navigasi dan pesan]
    Main --> File[PenyimpananFile: baca dan tulis JSON]
    Main --> Service[PengelolaLaundry: koordinasi tindakan]
    UI --> F1[FormPelanggan]
    UI --> F2[FormPesanan]
    UI --> F3[DaftarPesanan]
    F1 --> Service
    F2 --> Service
    F3 --> Service
    F2 --> Input[InputJumlah: teks menjadi angka]
    F2 --> Model[Model: aturan pelanggan dan transaksi]
    Service --> Model
    Service --> Data[DataLaundry: daftar pelanggan dan pesanan]
    Service --> Kontrak[PenyimpananLaundry: kontrak penyimpanan]
    File -. mengimplementasikan .-> Kontrak
    File --> Data
    File --> Disk[(laundry.json)]
```

- `model`: menyimpan data dan memeriksa aturan bisnis.
- `service`: mencari data, membuat ID, menghubungkan model dengan penyimpanan.
- `penyimpanan`: membaca dan menulis data.
- `ui`: menerima input, memanggil model/pengelola, menampilkan hasil.
- `Main`: membuat objek yang dibutuhkan dan membuka jendela.

Contoh pembagian: rumus harga ada di layanan, bukan di tombol GUI. Tombol cukup meminta model menghitung.

## 3. Urutan membuat dari awal

```mermaid
flowchart TD
    A[0. Siapkan proyek] --> B[1. Pelanggan]
    B --> C[2. LayananLaundry]
    C --> D[3. LayananKiloan]
    D --> E[4. LayananSatuan]
    E --> F[5. ItemPesanan]
    F --> G[6. StatusPesanan]
    G --> H[7. Pembayaran]
    H --> I[8. PesananLaundry]
    I --> J[9. DataLaundry]
    J --> K[10. PenyimpananLaundry]
    K --> L[11. PenyimpananFile]
    L --> M[12. PengelolaLaundry]
    M --> N[13. InputJumlah]
    N --> O[14. TampilanUtama dan tiga layar]
    O --> P[15. Main dan CSS]
    P --> Q[16. Periksa alur lengkap]
    Q --> R[17. Laporan, slide, video, pengumpulan]
```

### Tahap 0 — Siapkan tempat menulis kode

Pada proyek ini sudah tersedia [pom.xml](../pom.xml), Maven Wrapper, Java 21, dan library JavaFX/Jackson/JUnit. Gunakan struktur yang ada.

Folder class utama: `src/main/java/id/ac/laundry/`. Folder pengujian: `src/test/java/id/ac/laundry/`.

Maven mengatur library dan proses compile. JavaFX menyediakan GUI. Jackson membaca/menulis JSON. JUnit memeriksa hasil kode. Library tersebut tidak perlu dipelajari sekaligus sebelum membuat `Pelanggan`.

**Selesai kalau:** lu tahu lokasi file Java dan editor mengenali proyek Java.

### Tahap 1 — Pelanggan: mulai di sini

Source: [Pelanggan.java](../src/main/java/id/ac/laundry/model/Pelanggan.java).

Tujuannya menyimpan **satu orang**, bukan daftar seluruh pelanggan.

| Field | Tipe | Gunanya |
| --- | --- | --- |
| `id` | `String` | Membedakan pelanggan, contoh `PLG1` |
| `nama` | `String` | Nama yang ditampilkan |
| `telepon` | `String` | Kontak; teks menjaga angka nol di depan |

Tulis bagian berikut satu per satu:

| Urutan | Bagian | Gunanya |
| --- | --- | --- |
| 1 | Tiga field `private` | Menyimpan data di dalam objek |
| 2 | `Pelanggan(String id, String nama, String telepon)` | Constructor: memeriksa input lalu mengisi field |
| 3 | `getId()` | Mengembalikan ID pelanggan |
| 4 | `getNama()` | Mengembalikan nama |
| 5 | `getTelepon()` | Mengembalikan telepon |

Constructor dipanggil saat `new Pelanggan(...)`. Constructor berbeda dari method biasa: namanya sama dengan class dan tidak memiliki tipe hasil seperti `String` atau `void`.

Urutan isi constructor: tolak ID kosong, tolak nama kosong, periksa telepon, lalu simpan data. `throw new IllegalArgumentException(...)` menghentikan pembuatan objek jika input salah. `trim()` membuang spasi di pinggir teks.

Contoh di dalam method Java:

```java
Pelanggan pelanggan = new Pelanggan("PLG1", "Ayu", "081234567890");
System.out.println(pelanggan.getNama()); // Ayu
System.out.println(pelanggan.getTelepon()); // 081234567890
```

`Pelanggan` tidak membuat ID otomatis. Saat latihan lu isi `PLG1` sendiri; nanti pengelola yang membuatnya. Tidak ada setter karena fitur mengedit pelanggan belum dibuat. Tidak ada `@Override` karena class ini tidak perlu mengganti perilaku class induk.

**Selesai kalau:** pelanggan valid bisa dibuat, getter benar, dan nama kosong atau telepon salah ditolak. Lihat [PelangganTest.java](../src/test/java/id/ac/laundry/model/PelangganTest.java) untuk contoh input.

### Tahap 2 — LayananLaundry: aturan bersama layanan

Source: [LayananLaundry.java](../src/main/java/id/ac/laundry/model/LayananLaundry.java).

Field: `nama` dan `tarif`. Ini **abstract class**, yaitu dasar untuk class layanan yang lebih khusus. Lu membuat objek `LayananKiloan` atau `LayananSatuan`, bukan `new LayananLaundry(...)`.

| Bagian | Gunanya |
| --- | --- |
| `LayananLaundry(String nama, long tarif)` | Constructor induk; menolak nama kosong dan tarif tidak positif |
| `getNama()` | Membaca nama layanan |
| `getTarif()` | Membaca tarif per kg atau pcs |
| `getJenis()` | Method abstract; turunan wajib menentukan kode jenis |
| `getSatuan()` | Method abstract; turunan wajib menentukan satuan |
| `hitungBiaya(BigDecimal jumlah)` | Method abstract; turunan wajib menghitung biaya berdasarkan aturannya |
| `jumlahPositif(BigDecimal jumlah)` | Helper untuk menolak jumlah kosong/nol/negatif dan merapikan nol pecahan |
| `kalikanTarif(BigDecimal jumlah)` | Mengalikan jumlah dengan tarif, membulatkan rupiah, menolak hasil terlalu besar |

`BigDecimal` menyimpan angka desimal, seperti berat `1.25`, dengan perhitungan desimal yang tepat. `long` menyimpan nominal rupiah bulat. Pada perkalian, `HALF_UP` membulatkan pecahan 0,5 ke atas.

`protected` membuat bagian tersebut bisa dipakai turunan. `final` pada method berarti turunan tidak boleh mengganti implementasinya.

**Selesai kalau:** lu bisa membedakan data bersama (`nama`, `tarif`) dengan aturan yang ditentukan turunan.

### Tahap 3 — LayananKiloan

Source: [LayananKiloan.java](../src/main/java/id/ac/laundry/model/LayananKiloan.java).

`extends LayananLaundry` berarti class ini mewarisi dasar layanan tadi. `super(nama, tarif)` memanggil constructor induk.

| Bagian | Gunanya |
| --- | --- |
| `LayananKiloan(String nama, long tarif)` | Membuat layanan kiloan |
| `getJenis()` | Menghasilkan `KILOAN`, dipakai saat menyimpan/memuat |
| `getSatuan()` | Menghasilkan `kg`, dipakai pada tampilan |
| `hitungBiaya(BigDecimal jumlah)` | Memeriksa minimal 1 kg dan maksimal dua angka pecahan bermakna, lalu menghitung biaya |

**Di sini baru muncul `@Override`.** Artinya method ini mengisi atau mengganti method dari induknya. Anotasi membantu compiler memeriksa bahwa nama dan parameter method cocok.

Contoh: berat `1.25` dengan tarif `7000` menghasilkan `8750`. Berat `0.5` ditolak. Berat `1.000` diterima karena nol di belakang tidak mengubah nilai.

**Selesai kalau:** perhitungan itu benar dan lu bisa menjelaskan fungsi `extends`, `super`, serta `@Override`.

### Tahap 4 — LayananSatuan

Source: [LayananSatuan.java](../src/main/java/id/ac/laundry/model/LayananSatuan.java).

| Bagian | Gunanya |
| --- | --- |
| `LayananSatuan(String nama, long tarif)` | Membuat layanan satuan, misalnya selimut |
| `getJenis()` | Menghasilkan `SATUAN` |
| `getSatuan()` | Menghasilkan `pcs` |
| `hitungBiaya(BigDecimal jumlah)` | Menolak jumlah pecahan/tidak positif, lalu mengalikan tarif |

**Selesai kalau:** dua selimut dengan tarif `20000` menghasilkan `40000`; jumlah `1.5` ditolak.

### Tahap 5 — ItemPesanan: satu baris cucian

Source: [ItemPesanan.java](../src/main/java/id/ac/laundry/model/ItemPesanan.java).

Satu item berisi layanan, jumlah, dan subtotal. Satu pesanan nantinya dapat memiliki beberapa item.

| Bagian | Gunanya |
| --- | --- |
| `ItemPesanan(LayananLaundry layanan, BigDecimal jumlah)` | Memeriksa layanan, meminta layanan menghitung biaya, lalu menyimpan hasil |
| `getLayanan()` | Membaca layanan item |
| `getJumlah()` | Membaca berat/jumlah |
| `getSubtotal()` | Membaca biaya untuk item ini |

Baris penting: `layanan.hitungBiaya(jumlah)`. Variabelnya bertipe `LayananLaundry`, tetapi objek yang diberikan bisa kiloan atau satuan. Java menjalankan method milik objek tersebut. Itulah **polymorphism** yang benar-benar digunakan.

**Selesai kalau:** item kiloan 1,25 kg menghasilkan Rp8.750 dan item dua selimut menghasilkan Rp40.000.

### Tahap 6 — StatusPesanan

Source: [StatusPesanan.java](../src/main/java/id/ac/laundry/model/StatusPesanan.java).

`enum` adalah daftar pilihan tetap: `DITERIMA`, `DIPROSES`, `SIAP_DIAMBIL`, `SELESAI`. Ini mencegah status bebas yang salah ketik.

| Bagian | Gunanya |
| --- | --- |
| `StatusPesanan(String label)` | Memasangkan pilihan status dengan tulisan untuk pengguna |
| `getLabel()` | Mengembalikan tulisan, misalnya `Siap diambil` |

**Selesai kalau:** lu memahami pilihan status. Aturan perpindahannya dibuat pada `PesananLaundry`.

### Tahap 7 — Pembayaran

Source: [Pembayaran.java](../src/main/java/id/ac/laundry/model/Pembayaran.java).

Field: `id`, `nominal`, `waktu`. `Instant` menyimpan waktu kejadian; `Instant.now()` mengambil waktu sekarang.

| Bagian | Gunanya |
| --- | --- |
| `Pembayaran(String id, long nominal, Instant waktu)` | Menolak ID kosong, nominal tidak positif, dan waktu null |
| `getId()` | Membaca ID pembayaran |
| `getNominal()` | Membaca nominal |
| `getWaktu()` | Membaca waktu pembayaran |

Class ini belum tahu total pesanan. Pemeriksaan nominal harus tepat sebesar total dilakukan oleh `PesananLaundry`.

**Selesai kalau:** pembayaran positif dapat dibuat; nominal nol/negatif ditolak.

### Tahap 8 — PesananLaundry: gabungkan transaksi

Source: [PesananLaundry.java](../src/main/java/id/ac/laundry/model/PesananLaundry.java).

Data yang disimpan: `id`, `pelanggan`, `items`, `waktu`, `status`, `pembayaran`, `total`. `List<ItemPesanan>` berarti daftar berisi item pesanan. `pembayaran == null` berarti belum dibayar.

Buat dalam urutan tabel ini:

| Urutan | Bagian | Gunanya |
| --- | --- | --- |
| 1 | Constructor public `(String id, Pelanggan pelanggan, List<ItemPesanan> items, Instant waktu)` | Membuat pesanan baru dengan status DITERIMA, belum lunas |
| 2 | Constructor private dengan tambahan status dan pembayaran | Memeriksa semua data; dipakai constructor public, pemulihan, dan salinan |
| 3 | `hitungTotal(List<ItemPesanan> items)` | Menjumlahkan subtotal; menolak daftar kosong dan total yang melampaui kapasitas `long` |
| 4 | `getId()`, `getPelanggan()`, `getItems()`, `getWaktu()` | Membaca identitas, pemilik, rincian, dan waktu |
| 5 | `getStatus()`, `getPembayaran()`, `getTotal()` | Membaca status, catatan pembayaran, dan total |
| 6 | `isLunas()` | Menghasilkan `true` jika pembayaran sudah ada |
| 7 | `pastikanStatus(StatusPesanan diharapkan)` | Helper private; menolak tindakan dari status yang salah |
| 8 | `salin(StatusPesanan statusBaru, Pembayaran pembayaranBaru)` | Membuat versi baru pesanan dengan identitas dan item yang sama |
| 9 | `proses()` | DITERIMA menjadi DIPROSES |
| 10 | `siapkan()` | DIPROSES menjadi SIAP_DIAMBIL |
| 11 | `bayar(String idPembayaran, long nominal, Instant waktuBayar)` | Mencatat satu pembayaran tepat sebesar total |
| 12 | `selesaikan()` | Menjadi SELESAI jika sudah siap dan lunas |
| 13 | `pulihkan(String id, Pelanggan pelanggan, List<ItemPesanan> items, Instant waktu, StatusPesanan status, Pembayaran pembayaran)` | Membentuk pesanan dari data yang tersimpan, termasuk status/pembayarannya |

Method `hitungTotal` dan `pulihkan` bersifat `static`: dipanggil melalui nama class tanpa membuat objek dahulu.

Tindakan menghasilkan **objek baru**. Contoh: `pesanan = pesanan.proses();`. Jika hanya memanggil `pesanan.proses();` dan mengabaikan hasilnya, variabel lama tetap menunjuk versi sebelumnya. Pengelola nanti menyimpan versi baru sebelum mengganti versi aktif; jika simpan gagal, versi lama tetap tersedia.

**Selesai kalau:** total pesanan campuran Rp48.750, loncat status ditolak, bayar dua kali ditolak, dan selesai hanya saat siap serta lunas.

### Tahap 9 — DataLaundry: wadah seluruh data

Source: [DataLaundry.java](../src/main/java/id/ac/laundry/penyimpanan/DataLaundry.java).

| Bagian | Gunanya |
| --- | --- |
| `DataLaundry(List<Pelanggan> pelanggan, List<PesananLaundry> pesanan)` | Menyalin dua daftar sebagai satu kumpulan data |
| `getPelanggan()` | Membaca daftar pelanggan |
| `getPesanan()` | Membaca daftar pesanan |
| `kosong()` | Method static untuk membuat data awal dengan dua daftar kosong |

**Selesai kalau:** kumpulan pelanggan dan pesanan dapat dibawa bersama ke penyimpanan. Daftar hasilnya tidak bisa diedit langsung dari luar.

### Tahap 10 — PenyimpananLaundry: tentukan kontrak

Source: [PenyimpananLaundry.java](../src/main/java/id/ac/laundry/penyimpanan/PenyimpananLaundry.java).

`interface` menentukan pekerjaan yang harus disediakan class pelaksana.

| Method | Gunanya |
| --- | --- |
| `muat()` | Membaca dan mengembalikan `DataLaundry` |
| `simpan(DataLaundry data)` | Menyimpan kumpulan data |
| `close()` | Menutup penyimpanan dan melepaskan resource |

`throws IOException` memberi tahu pemanggil bahwa operasi file bisa gagal. `extends AutoCloseable` memungkinkan penyimpanan ditutup otomatis melalui `try-with-resources`.

**Selesai kalau:** lu paham bahwa interface menetapkan pekerjaan, sementara cara membaca JSON dibuat pada tahap berikutnya.

### Tahap 11 — PenyimpananFile: simpan ke JSON

Source: [PenyimpananFile.java](../src/main/java/id/ac/laundry/penyimpanan/PenyimpananFile.java).

Ini bagian yang lebih lanjut. Kerjakan setelah model dipahami. `implements PenyimpananLaundry` berarti class ini menyediakan method sesuai kontrak sebelumnya.

| Bagian | Gunanya |
| --- | --- |
| `PenyimpananFile(Path direktori)` | Menyiapkan folder, lokasi JSON, dan kunci agar dua aplikasi tidak menulis folder data yang sama |
| `pastikanTerbuka()` | Menolak operasi setelah penyimpanan ditutup |
| `muat()` | Membaca JSON, memeriksa data, menghubungkan pesanan ke pelanggan, dan membentuk model |
| `simpan(DataLaundry data)` | Mengubah model menjadi data JSON, menulis file sementara, lalu mengganti file tujuan |
| `close()` | Melepaskan kunci dan menutup kanal file |

`Path` mewakili lokasi file. JSON adalah format teks untuk menyimpan data. Jackson adalah library yang mengubah objek penampung menjadi JSON dan sebaliknya.

Di dalam file ini ada lima class penampung. Ini **class di dalam class**, bukan lima file terpisah:

| Class | Field | Getter dan setter |
| --- | --- | --- |
| `BerkasData` | versi, pelanggan, pesanan | `getVersi()` / `setVersi(...)`, `getPelanggan()` / `setPelanggan(...)`, `getPesanan()` / `setPesanan(...)` |
| `PelangganData` | id, nama, telepon | `getId()` / `setId(...)`, `getNama()` / `setNama(...)`, `getTelepon()` / `setTelepon(...)` |
| `ItemData` | jenis, nama, tarif, jumlah | `getJenis()` / `setJenis(...)`, `getNama()` / `setNama(...)`, `getTarif()` / `setTarif(...)`, `getJumlah()` / `setJumlah(...)` |
| `PembayaranData` | id, nominal, waktu | `getId()` / `setId(...)`, `getNominal()` / `setNominal(...)`, `getWaktu()` / `setWaktu(...)` |
| `PesananData` | id, pelangganId, waktu, status, items, pembayaran | `getId()` / `setId(...)`, `getPelangganId()` / `setPelangganId(...)`, `getWaktu()` / `setWaktu(...)`, `getStatus()` / `setStatus(...)`, `getItems()` / `setItems(...)`, `getPembayaran()` / `setPembayaran(...)` |

Setiap class penampung memiliki dua constructor: constructor kosong untuk Jackson saat membaca JSON, dan constructor berparameter seluruh field untuk mengisi data saat menyimpan. Getter membaca satu field; setter mengisi field itu. Data penampung belum dianggap sah sampai constructor model memvalidasinya.

Urutan pengerjaan: buat penampung data, constructor penyimpanan dan penutupan, `simpan`, lalu `muat`. Saat memuat, pelanggan harus dibentuk sebelum pesanan karena pesanan membutuhkan objek pelanggan.

**Selesai kalau:** data bisa disimpan lalu dibaca ulang; ID lama tetap diterima sebagai teks; file rusak dilaporkan sebagai error tanpa ditimpa data kosong.

### Tahap 12 — PengelolaLaundry: pusat koordinasi

Source: [PengelolaLaundry.java](../src/main/java/id/ac/laundry/service/PengelolaLaundry.java).

Field utamanya: penyimpanan, kumpulan data aktif, dan katalog dua layanan. Semua layar memakai satu objek pengelola yang sama.

| Kelompok | Method | Gunanya |
| --- | --- | --- |
| Awal | `PengelolaLaundry(PenyimpananLaundry penyimpanan)` | Memuat dan memeriksa data awal |
| Awal | `validasiData(DataLaundry dataAwal)` | Memeriksa ID duplikat serta hubungan pesanan/pelanggan |
| Katalog | `getLayanan()` | Mengembalikan daftar layanan yang dapat dipilih |
| Pencarian | `rapikanKataKunci(String pencarian)` | Merapikan spasi dan menyamakan huruf kecil |
| Pencarian | `cocok(String teks, String kataKunci)` | Memeriksa apakah teks mengandung kata kunci |
| Pencarian | `cariPelanggan(String pencarian)` | Mencari berdasarkan ID, nama, atau telepon; teks kosong menampilkan semua |
| Pencarian | `cariPesanan(String pencarian)` | Mencari ID pesanan, nama pelanggan, atau telepon |
| Pencarian | `cariPesananDenganId(String id)` | Mengambil satu pesanan atau melempar error jika tidak ditemukan |
| ID | `idPelangganBaru()` | Mencari ID PLG yang belum digunakan |
| ID | `idPesananBaru()` | Mencari ID PES yang belum digunakan |
| ID | `idPembayaranBaru()` | Mencari ID BYR yang belum digunakan |
| Simpan | `terapkan(DataLaundry dataBaru)` | Menyimpan dahulu, baru mengganti data aktif |
| Simpan | `simpanPerubahanPesanan(PesananLaundry perubahan)` | Mengganti satu pesanan pada salinan daftar, lalu memanggil `terapkan` |
| Tindakan | `tambahPelanggan(String nama, String telepon)` | Membuat ID, membentuk pelanggan, menambahkan ke daftar, menyimpan |
| Tindakan | `buatPesanan(String pelangganId, List<ItemPesanan> items)` | Mencari pelanggan, membuat pesanan dan ID, menyimpan |
| Tindakan | `prosesPesanan(String id)` | Meminta model memproses lalu menyimpan hasil |
| Tindakan | `siapkanPesanan(String id)` | Meminta model menandai siap lalu menyimpan hasil |
| Tindakan | `bayarPesanan(String id, long nominal)` | Membuat ID pembayaran, meminta model membayar, menyimpan hasil |
| Tindakan | `selesaikanPesanan(String id)` | Meminta model menyelesaikan lalu menyimpan hasil |

Kerjakan kelompok awal dan katalog, pencarian, ID, simpan, lalu tindakan. Helper berakses `private` hanya dipakai di dalam class; method `public` dipanggil GUI.

`ArrayList` adalah daftar yang dapat ditambah/diganti. `HashMap` memasangkan ID dengan objek. `HashSet` mencatat nilai unik untuk mendeteksi duplikat. Nomor ID dicari dari data yang sudah dimuat sehingga restart tidak mengulang ID yang masih dipakai.

**Selesai kalau:** lewat pengelola lu bisa menambah pelanggan, membuat pesanan, mencari, membayar, dan mengubah status. Jika penyimpanan gagal, data aktif tetap versi lama.

### Tahap 13 — InputJumlah

Source: [InputJumlah.java](../src/main/java/id/ac/laundry/ui/InputJumlah.java).

| Bagian | Gunanya |
| --- | --- |
| `InputJumlah()` private | Mencegah pembuatan objek helper |
| `baca(String input)` static | Membaca teks angka dengan koma/titik desimal menjadi `BigDecimal` |

Contoh: `InputJumlah.baca("1,25")` menghasilkan angka `1.25`. Format salah ditolak. Method ini memeriksa format; batas minimal kiloan dan jumlah bulat satuan tetap diperiksa layanan.

**Selesai kalau:** `1,25` dan `1.25` terbaca, sedangkan teks `abc` ditolak. Jangan memakai pemisah ribuan pada input ini.

### Tahap 14 — Buat kerangka GUI, lalu isi tiga layar

Empat class GUI saling memakai tipe satu sama lain. Buat dahulu kerangka class/constructor `TampilanUtama`, `FormPelanggan`, `FormPesanan`, dan `DaftarPesanan`. Lalu isi helper tampilan dan tiap layar menurut urutan di bawah. Compile GUI lengkap setelah keempatnya terhubung.

JavaFX memakai `Stage` sebagai jendela, `Scene` sebagai isi jendela, dan container seperti `VBox` untuk menyusun komponen. `setOnAction(...)` memasang kode yang dijalankan saat tombol ditekan. Kode itu disebut event handler.

#### 14A. TampilanUtama

Source: [TampilanUtama.java](../src/main/java/id/ac/laundry/ui/TampilanUtama.java).

| Bagian | Gunanya |
| --- | --- |
| `TampilanUtama(PengelolaLaundry pengelola)` | Membuat tiga layar dengan pengelola yang sama, memasang navigasi |
| `buatHeader()` | Menyusun judul dan tombol navigasi |
| `buatPesanStatus()` | Menyusun area pesan hasil operasi |
| `pasangNavigasi(ToggleButton tombol, Node layar)` | Menghubungkan tombol dengan layar dan refresh |
| `refresh()` | Memperbarui ketiga layar |
| `pilihPelanggan(Pelanggan pelanggan)` | Mengatur pilihan pelanggan pada form pesanan |
| `bukaPesanan(PesananLaundry pesanan)` | Membuka daftar dan memilih pesanan tertentu |
| `berhasil()` | Refresh dan menampilkan pesan perubahan tersimpan |
| `tampilkanError(Throwable masalah)` | Menampilkan pesan kegagalan dan dialog error |
| `konfirmasi(String judul, String isi)` | Menanyakan persetujuan; hasilnya boolean |
| `heading(String teks)` static | Membuat label judul |
| `field(String teks, Control input)` static | Menggabungkan label dengan input |
| `rupiah(long nominal)` static | Memformat nominal sebagai mata uang |
| `waktu(Instant waktu)` static | Memformat waktu mengikuti zona waktu komputer |

#### 14B. FormPelanggan

Source: [FormPelanggan.java](../src/main/java/id/ac/laundry/ui/FormPelanggan.java).

| Bagian | Gunanya |
| --- | --- |
| `FormPelanggan(PengelolaLaundry pengelola, TampilanUtama ui)` | Menyusun layar input, pencarian, dan tabel |
| `buatInputPelanggan(TampilanUtama ui)` | Membuat input nama/telepon dan handler tombol tambah |
| `aturTabel()` | Menentukan kolom dan cara mengambil teks dari pelanggan |
| `refresh()` | Mengisi tabel dari hasil pencarian |

Handler tombol tambah membaca input, memanggil `tambahPelanggan`, lalu mengosongkan input setelah berhasil. Jika gagal, tampilkan error. Nama/telepon kosong menonaktifkan tombol.

**Selesai kalau:** pelanggan dapat ditambahkan dan dicari, serta tersedia pada pilihan form pesanan.

#### 14C. FormPesanan

Source: [FormPesanan.java](../src/main/java/id/ac/laundry/ui/FormPesanan.java).

| Bagian | Gunanya |
| --- | --- |
| `FormPesanan(PengelolaLaundry pengelola, TampilanUtama ui)` | Menyusun pilihan pelanggan, input layanan, tabel draft, dan tombol |
| `buatInputLayanan(TampilanUtama ui)` | Membuat dropdown layanan, input jumlah, dan tombol tambah item |
| `buatTabelItem()` | Membuat kolom layanan, jumlah, tarif, subtotal |
| `buatFooter(TableView<ItemPesanan> tabel, TampilanUtama ui)` | Membuat tombol hapus item, total, dan simpan pesanan |
| `perbaruiInfoLayanan(Label satuan, Label tarif, TextField jumlah)` | Mengganti petunjuk jumlah, satuan, dan tarif ketika layanan dipilih |
| `perbaruiTotal()` | Meminta model menjumlahkan item, lalu menampilkan hasil |
| `layananTerpilih()` | Mengambil objek layanan berdasarkan indeks pilihan dropdown |
| `refresh()` | Memuat ulang pilihan pelanggan sambil mempertahankan pilihan berdasarkan ID |
| `pilihPelanggan(Pelanggan pelangganTerpilih)` | Memilih pelanggan berdasarkan ID |

Dropdown berisi teks. Objek pelanggan disimpan pada daftar dengan urutan sama. Indeks `0` berarti objek pertama. ID disertakan pada teks agar pelanggan bernama sama tetap dapat dibedakan.

`ObservableList` adalah daftar yang memberi tahu tabel saat isinya berubah. Draft hanya ada di memori sampai tombol simpan berhasil. Tombol hapus menghapus item draft, bukan transaksi tersimpan.

**Selesai kalau:** bisa tambah/hapus item, melihat total, dan menyimpan pesanan; draft tetap ada jika simpan gagal.

#### 14D. DaftarPesanan

Source: [DaftarPesanan.java](../src/main/java/id/ac/laundry/ui/DaftarPesanan.java).

| Bagian | Gunanya |
| --- | --- |
| `DaftarPesanan(PengelolaLaundry pengelola, TampilanUtama ui)` | Menyusun pencarian, tabel, rincian, dan tindakan |
| `aturTabel()` | Menentukan kolom tabel dan perubahan pilihan baris |
| `buatTombolTindakan(TampilanUtama ui)` | Membuat handler proses, siap, bayar, dan selesai |
| `terpilih()` | Mengambil pesanan dari baris terpilih |
| `refresh()` | Memuat hasil pencarian, menaruh pesanan terbaru di atas, memperbarui rincian |
| `pilih(String id)` | Membersihkan pencarian dan memilih pesanan berdasarkan ID |
| `pilihBaris(String id)` | Helper mencari baris yang ID-nya cocok |
| `detail()` | Mengisi rincian dan mengaktifkan/menonaktifkan tombol sesuai keadaan pesanan |

Pembayaran dan penyelesaian memakai dialog konfirmasi. Tombol bayar mengirim **total pesanan**, bukan membaca nominal bebas dari input.

**Selesai kalau:** keempat tindakan memanggil pengelola, aturan tetap diperiksa model, dan rincian berubah setelah simpan berhasil.

### Tahap 15 — Main dan CSS: jalankan semua bagian

Source: [Main.java](../src/main/java/id/ac/laundry/Main.java) dan [laundry.css](../src/main/resources/id/ac/laundry/laundry.css).

| Bagian | Gunanya |
| --- | --- |
| `main(String[] args)` | Titik masuk Java; memanggil `launch` JavaFX |
| `start(Stage stage)` | Membuat penyimpanan, pengelola, tampilan, scene, lalu membuka jendela |
| `stop()` | Menutup penyimpanan ketika aplikasi ditutup |

`start` dan `stop` meng-override method `Application` milik JavaFX. Framework memanggil keduanya pada waktunya. CSS mengatur warna, jarak, dan tampilan komponen; tidak berisi aturan transaksi.

Lokasi data default: folder `.manajemen-laundry` pada folder pengguna. Pengaturan `laundry.data.dir` dapat menggantinya.

**Selesai kalau:** `./mvnw javafx:run` membuka tiga layar dan data tetap ada setelah aplikasi ditutup lalu dibuka lagi.

## 4. Alur program saat dijalankan

### Membuka dan menutup aplikasi

```mermaid
flowchart TD
    A[Main.main] --> B[JavaFX launch]
    B --> C[Main.start]
    C --> D[Buat PenyimpananFile dan ambil kunci folder]
    D --> E[Buat PengelolaLaundry]
    E --> F[PenyimpananFile.muat]
    F --> G{File ada?}
    G -->|Tidak| H[DataLaundry.kosong]
    G -->|Ya| I[Baca JSON dan bentuk model]
    H --> J[validasiData]
    I --> J
    J --> K[Buat TampilanUtama dan tiga layar]
    K --> L[Tampilkan jendela]
    D -. gagal .-> X[Dialog error dan hentikan startup]
    I -. rusak atau tidak valid .-> X
    J -. tidak valid .-> X
    L --> M[Pengguna menutup aplikasi]
    M --> N[Main.stop]
    N --> O[PenyimpananFile.close: lepas kunci]
```

Data rusak tidak diperlakukan sebagai daftar kosong. Startup gagal supaya file lama tidak tertimpa.

### Menambah pelanggan

```mermaid
sequenceDiagram
    actor Petugas
    participant Form as FormPelanggan
    participant Kelola as PengelolaLaundry
    participant Model as Pelanggan
    participant File as PenyimpananFile
    Petugas->>Form: Isi nama dan telepon, tekan tambah
    Form->>Kelola: tambahPelanggan(nama, telepon)
    Kelola->>Kelola: idPelangganBaru()
    Kelola->>Model: new Pelanggan(id, nama, telepon)
    Model-->>Kelola: Pelanggan valid
    Kelola->>Kelola: Buat salinan daftar dan DataLaundry
    Kelola->>File: simpan(dataBaru) melalui terapkan
    alt Simpan berhasil
        File-->>Kelola: Selesai
        Kelola->>Kelola: Ganti data aktif
        Kelola-->>Form: pelangganBaru
        Form->>Form: Kosongkan input, refresh, atur pilihan pelanggan
    else Simpan gagal
        File-->>Form: Exception diteruskan lewat pengelola
        Form->>Form: Tampilkan error; input tetap ada
    end
```

Jika constructor menolak input, proses berhenti sebelum penyimpanan dipanggil.

### Menyusun dan menyimpan pesanan

```mermaid
flowchart TD
    A[Pilih pelanggan dan layanan] --> B[Isi berat atau jumlah]
    B --> C[InputJumlah.baca]
    C --> D[new ItemPesanan]
    D --> E[layanan.hitungBiaya]
    E --> F[Periksa total calon draft]
    F --> G[Tambahkan ke draft dan tampilkan total]
    G --> H{Tindakan berikutnya}
    H -->|Tambah lagi| B
    H -->|Hapus item| I[Hapus pilihan dan hitung ulang total]
    I --> H
    H -->|Simpan| J[PengelolaLaundry.buatPesanan]
    J --> K[Cari pelanggan dan buat ID PES]
    K --> L[new PesananLaundry: DITERIMA]
    L --> M[terapkan: simpan ke file dahulu]
    M --> N{Berhasil?}
    N -->|Ya| O[Ganti data aktif, bersihkan draft, buka daftar pesanan]
    N -->|Tidak| P[Error; draft dan data aktif lama tetap ada]
    C -. format salah .-> Q[Tampilkan error; draft sebelumnya tetap]
    E -. jumlah salah .-> Q
    F -. total terlalu besar .-> Q
```

### Status cucian dan pembayaran

```mermaid
stateDiagram-v2
    [*] --> DITERIMA: buatPesanan
    DITERIMA --> DIPROSES: proses
    DIPROSES --> SIAP_DIAMBIL: siapkan
    SIAP_DIAMBIL --> SELESAI: selesaikan, harus lunas
    SELESAI --> [*]
```

```mermaid
flowchart LR
    A[Belum lunas] --> B[bayar: ID, nominal, waktu]
    B --> C{Nominal tepat dan waktu sah?}
    C -->|Ya| D[Catat Pembayaran: lunas]
    C -->|Tidak| E[Tolak dengan error]
    D --> F[Bayar lagi ditolak]
```

Setiap tombol status menjalankan urutan: cari pesanan, panggil method model, simpan versi baru, ganti data aktif, refresh GUI. Dialog dibatalkan berarti pembayaran/penyelesaian tidak dipanggil.

### Penyimpanan dan pemulihan data

```mermaid
flowchart TD
    A[DataLaundry calon perubahan] --> B[Ubah model menjadi class penampung JSON]
    B --> C[Tulis file sementara]
    C --> D[Pastikan penulisan selesai]
    D --> E[Ganti laundry.json secara atomic]
    E --> F[Pengelola mengganti data aktif]
    C -. gagal .-> X[Laporkan error dan bersihkan file sementara]
    D -. gagal .-> X
    E -. gagal .-> X
    X --> Y[Pengelola mempertahankan data aktif lama]
    F --> G[Aplikasi ditutup dan dibuka lagi]
    G --> H[Baca laundry.json]
    H --> I[Bentuk pelanggan berdasarkan ID]
    I --> J[Bentuk layanan dan item dari tarif tersimpan]
    J --> K[Bentuk pembayaran jika ada]
    K --> L[PesananLaundry.pulihkan]
    L --> M[DataLaundry untuk pengelola]
```

Atomic berarti penggantian file dilakukan sebagai satu operasi. Jika filesystem tidak mendukung operasi itu, simpan gagal; aplikasi tidak beralih ke penulisan yang menimpa file lama secara bertahap. Tarif pada transaksi lama dipulihkan dari data tersimpan, bukan diganti tarif katalog sekarang.

## 5. Hubungan class domain

```mermaid
classDiagram
    LayananLaundry <|-- LayananKiloan
    LayananLaundry <|-- LayananSatuan
    PesananLaundry "0..*" --> "1" Pelanggan : pemilik
    PesananLaundry "1" *-- "1..*" ItemPesanan : rincian
    PesananLaundry "1" *-- "0..1" Pembayaran : pelunasan
    ItemPesanan "0..*" --> "1" LayananLaundry : menghitung biaya
    PesananLaundry --> StatusPesanan : status
```

Pelanggan dapat ada tanpa pesanan. Dalam rancangan transaksi, item dan pembayaran adalah bagian pesanan. Dua layanan merupakan turunan satu abstract class. Untuk diagram atribut dan method yang lebih rinci, lihat [class-diagram.svg](diagram/class-diagram.svg).

## 6. Tahap 16 — Periksa satu alur sampai selesai

Lakukan memakai data latihan:

1. Tambah Ayu dengan telepon `081234567890`.
2. Tambah Bima; pastikan ID berbeda.
3. Buat pesanan Ayu: kiloan 1,25 kg dan dua selimut.
4. Pastikan subtotal Rp8.750 dan Rp40.000; total Rp48.750.
5. Simpan; pastikan status DITERIMA dan rincian menunjuk Ayu.
6. Mulai proses; status menjadi DIPROSES.
7. Tandai siap; status menjadi SIAP_DIAMBIL.
8. Catat pelunasan Rp48.750.
9. Konfirmasi penyerahan; status menjadi SELESAI.
10. Tutup dan buka aplikasi; pastikan data, pembayaran, dan status tetap ada.
11. Tambah pelanggan/pesanan lagi; ID baru tidak bentrok.
12. Coba input salah: nama kosong, telepon huruf, berat 0,5 kg, satuan 1,5 pcs. Semuanya harus ditolak sesuai aturan.

Pemeriksaan otomatis yang sudah tersedia:

| Bagian | Test |
| --- | --- |
| Struktur proyek | `WorkspaceTest` |
| Model pelanggan/layanan/item/pembayaran/pesanan | `PelangganTest`, `LayananKiloanTest`, `LayananSatuanTest`, `ItemPesananTest`, `PembayaranTest`, `PesananLaundryTest` |
| Koordinasi dan gagal simpan | `PengelolaLaundryTest` |
| JSON, restart, data rusak, kunci file | `PenyimpananFileTest` |
| Input angka | `InputJumlahTest` |
| Alur GUI | `LaundryGuiSmokeTest` |

Jalankan `./mvnw test` untuk pemeriksaan biasa. GUI memiliki pemeriksaan terpisah melalui `./mvnw -Dlaundry.gui.tests=true test` dan memerlukan sesi desktop. Jangan mensimulasikan file rusak menggunakan data penting; test penyimpanan memakai folder sementara.

Ini langkah verifikasi saat membangun, bukan syarat untuk menghafal kode JUnit dahulu. Hasil eksekusi yang dicatat proyek ada pada [verifikasi.md](verifikasi.md).

## 7. Tahap 17 — Selesaikan kebutuhan UAS

| Syarat | Bukti pada proyek |
| --- | --- |
| Minimal enam class domain | Tujuh class: pelanggan, induk layanan, dua turunan, item, pesanan, pembayaran |
| Encapsulation | Field private, constructor memvalidasi, akses melalui method |
| Inheritance dan abstract class | `LayananLaundry` dengan dua turunan |
| Polymorphism | `ItemPesanan` memanggil `layanan.hitungBiaya(jumlah)` |
| Interface | `PenyimpananLaundry` |
| Exception handling | Model melempar error; GUI menangkap dan menjelaskannya |
| Collection | Daftar pelanggan, daftar pesanan, daftar item, peta ID |
| SRP | Model mengurus aturan, penyimpanan mengurus file, GUI mengurus interaksi |
| OCP | Perhitungan item menerima turunan layanan tanpa memilih rumus lewat percabangan jenis |
| DIP | Pengelola bergantung pada interface penyimpanan; `Main` memilih implementasinya |
| Tiga layar | Pelanggan, pesanan baru, daftar pesanan |

OCP pada contoh ini berlaku pada pemilihan rumus. Menambah jenis layanan tetap membutuhkan perubahan katalog dan pemetaan JSON.

Urutan penutup:

1. Cocokkan [laporan](laporan.md) dan diagram dengan kode akhir; isi identitas dan tugas nyata 3–4 anggota.
2. Perbarui [slide](presentasi.html); pahami narasi tiap bagian.
3. Latih semua anggota menjelaskan alur, termasuk bagian yang tidak ditulis sendiri.
4. Rekam video bersama dan demonstrasikan program; gunakan [naskah demo](naskah-demo.md) sebagai bahan awal.
5. Periksa source, laporan, slide, dan video dapat dibuka.
6. Kumpulkan melalui LeADS sebelum **18 Desember 2026 pukul 23.59 WIB** sesuai PDF UAS.

Bahan dokumentasi lama masih perlu diselaraskan: laporan menyebut seluruh field domain `private final`, padahal `Pelanggan` kini memakai `private`; naskah demo masih menyebut background task, padahal akses file sekarang langsung pada thread GUI.

## 8. Checklist belajar: mulai dari satu kotak

- [ ] Bisa membuat `Pelanggan` dan menjelaskan constructor serta tiga getter.
- [ ] Bisa menjelaskan layanan induk, turunan, dan override.
- [ ] Bisa menghitung subtotal satu item.
- [ ] Bisa menjumlahkan beberapa item menjadi pesanan.
- [ ] Bisa menjelaskan status dan pembayaran sebagai dua hal terpisah.
- [ ] Bisa menyimpan dan memuat kumpulan data.
- [ ] Bisa menjelaskan kenapa pengelola menyimpan dahulu sebelum mengganti data aktif.
- [ ] Bisa mengikuti alur satu tombol GUI sampai ke model dan file.
- [ ] Bisa menjalankan seluruh alur pelanggan sampai pengambilan.
- [ ] Semua anggota bisa menjelaskan proyek dan melengkapi pengumpulan.

**Pekerjaan pertama lu sekarang: tahap 1, `Pelanggan`. Targetnya hanya constructor, `getId()`, `getNama()`, dan `getTelepon()`.**
