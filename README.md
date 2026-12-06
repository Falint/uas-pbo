# Manajemen Laundry

Aplikasi desktop UAS Pemrograman Berorientasi Objek untuk satu toko: pelanggan, pesanan kiloan/satuan, status cucian, pembayaran lunas, pencarian, dan data lokal setelah restart.

Implementasi ada di branch `uas/codex`. Baca [alur belajar/review](ALUR-PENGERJAAN.md), [tiket](docs/tiket/README.md), [laporan](docs/laporan.md), [hasil verifikasi](docs/verifikasi.md), dan [slide presentasi](docs/presentasi.html).

## Teknologi

- Java 21 sebagai versi target dan versi yang disarankan untuk seluruh anggota.
- JavaFX 21.0.13.1 untuk GUI desktop.
- Maven 3.9.11 melalui Maven Wrapper untuk build dan pengelolaan dependency.
- JUnit Jupiter 5.14.2 untuk automated test.
- Jackson Databind 2.21.9 untuk JSON. Dependency ini dipakai agar format file mudah dibaca dan tidak membutuhkan parser JSON buatan sendiri; core dan annotations merupakan dependency transitifnya.

GUI ditulis langsung dengan JavaFX dan CSS. Tidak menggunakan FXML, Scene Builder, database, atau framework dependency injection. Pemisahan domain, service, penyimpanan, dan UI disesuaikan dengan kebutuhan tugas.

## Persiapan Windows, macOS, dan Linux

1. Instal **JDK 21**, bukan hanya JRE. Salah satu pilihan adalah [Eclipse Temurin 21](https://adoptium.net/temurin/releases/?version=21).
2. Pilih JDK sesuai OS dan arsitektur komputer: misalnya x64 untuk Windows/Intel Mac, atau aarch64 untuk Apple Silicon.
3. Pastikan `java` dan `javac` tersedia di terminal. Jika menggunakan `JAVA_HOME`, arahkan ke folder JDK, bukan folder `bin`. Buka ulang terminal setelah mengubah environment variable.
4. Buka folder proyek ini di terminal atau impor `pom.xml` sebagai proyek Maven di IDE. Pilih JDK 21 sebagai project SDK dan Maven runner JDK.

Periksa instalasi:

```text
java -version
javac -version
```

Maven dan JavaFX SDK **tidak perlu diinstal manual**. Maven Wrapper mengunduh Maven yang ditentukan proyek; Maven mengambil dependency JavaFX beserta native library sesuai OS dan arsitektur JDK yang menjalankannya. Koneksi internet diperlukan saat unduhan pertama.

## Menjalankan proyek

Jalankan perintah dari folder yang berisi `pom.xml`.

| Kegiatan | Windows PowerShell | macOS / Linux |
| --- | --- | --- |
| Periksa Maven dan JDK aktif | `.\mvnw.cmd -version` | `./mvnw -version` |
| Jalankan test | `.\mvnw.cmd test` | `./mvnw test` |
| Jalankan GUI | `.\mvnw.cmd javafx:run` | `./mvnw javafx:run` |
| Build dan jalankan test | `.\mvnw.cmd clean verify` | `./mvnw clean verify` |
| Test termasuk GUI, perlu desktop | `.\mvnw.cmd -Dlaundry.gui.tests=true test` | `./mvnw -Dlaundry.gui.tests=true test` |

Pada Windows Command Prompt, gunakan `mvnw.cmd` tanpa awalan `.\`. Jika macOS/Linux menampilkan `Permission denied` setelah menyalin proyek, jalankan `chmod +x mvnw`, lalu ulangi perintah.

GUI memiliki tiga layar: **Pelanggan**, **Pesanan baru**, dan **Daftar pesanan**. Mulai dengan menambahkan pelanggan, lalu buat pesanan dan kelola status/pembayarannya melalui daftar. Tutup jendela untuk mengakhiri aplikasi; penulisan yang sedang berjalan diselesaikan sebelum lock data dilepas.

Unduhan pertama dapat terlihat diam karena wrapper menggunakan mode senyap. Di macOS/Linux, gunakan `MVNW_VERBOSE=true ./mvnw javafx:run` untuk melihat progress. Di PowerShell, jalankan `$env:MVNW_VERBOSE = "true"` sebelum perintah wrapper. Setelah dependency lengkap tersimpan, opsi `-o` dapat dipakai untuk menjalankan Maven secara offline; ini bukan hot reload.

Gunakan perintah `javafx:run` sebagai cara menjalankan yang konsisten antaranggota. Tombol Run pada IDE mungkin memerlukan pengaturan JavaFX tambahan; jangan menambahkan path SDK lokal ke `pom.xml`.

## Struktur proyek

```text
.
├── .mvn/wrapper/maven-wrapper.properties
├── mvnw
├── mvnw.cmd
├── pom.xml
├── README.md
├── ALUR-PENGERJAAN.md
├── docs/                       # tiket, laporan, diagram, slide, data demo
└── src
    ├── main/java/id/ac/laundry/
    │   ├── Main.java
    │   ├── model/              # aturan domain, tanpa JavaFX/disk
    │   ├── service/            # PengelolaLaundry bersama
    │   ├── penyimpanan/        # interface, snapshot, implementasi JSON
    │   └── ui/                 # tampilan utama dan tiga layar
    ├── main/resources/id/ac/laundry/laundry.css
    └── test/java/id/ac/laundry/ # domain, service, file, parser, GUI opt-in
```

`Main` adalah entry point dan pembuka GUI. `WorkspaceTest` adalah smoke test untuk memastikan dependency JavaFX tersedia melalui JUnit tanpa membuka jendela. Test tersebut **belum menguji fitur laundry, rendering, atau native library GUI**.

Test lain menguji aturan transaksi, persistensi, kegagalan simpan, serta parser. `LaundryGuiSmokeTest` sengaja tidak berjalan secara default: aktifkan property di tabel perintah untuk membuka jendela sementara, menjalankan alur lengkap, menguji restart, dan menyimpan screenshot ke `target/gui-smoke/`. Test bisnis tidak membutuhkan display server.

Tambahkan test bisnis di `src/test/java` dengan package yang mengikuti class yang diuji dan nama berakhiran `Test`, misalnya `LayananKiloanTest`. Test bisnis memanggil class domain langsung; tidak memerlukan `main` atau GUI. Hasil test tersedia di `target/surefire-reports/`.

## Aturan operasional

- Kiloan: Rp7.000/kg, minimal 1 kg, paling banyak dua digit pecahan yang bermakna; `1.000` tetap bernilai 1 kg. GUI menerima `1,25` atau `1.25`, tanpa pemisah ribuan.
- Selimut: Rp20.000/pcs, jumlah bulat positif. Pembulatan biaya memakai `HALF_UP` ke rupiah; overflow ditolak.
- Satu pesanan dapat memiliki beberapa item. Item pesanan tersimpan tidak dapat diedit/dihapus; penghapusan hanya tersedia pada draft sebelum simpan.
- Status berurutan: Diterima, Diproses, Siap diambil, Selesai. Pembayaran sekali dengan nominal tepat sebesar total dapat dicatat sebelum cucian siap. Pengambilan wajib siap dan lunas.
- Nomor telepon disimpan sebagai teks, 8–15 digit, dengan `+` opsional. Nomor sama boleh dimiliki pelanggan berbeda; ID UUID membedakan identitas.

## Lokasi data dan penanganan gagal

Data otomatis dimuat saat startup dan disimpan setelah setiap perubahan berhasil ke `<home pengguna>/.manajemen-laundry/laundry.json`. Tarif saat transaksi ikut disimpan. `laundry.lock` mencegah dua instance memakai direktori yang sama; file lock boleh tetap ada setelah aplikasi ditutup karena kuncinya berada pada OS.

File belum ada berarti penggunaan pertama. File rusak/versi tidak didukung membuat startup berhenti dengan pesan lokasi file. Jangan menghapus file bermasalah tanpa menyimpan cadangannya. Aplikasi tidak mengubah data rusak menjadi daftar kosong. Penulisan menggunakan temporary file dan atomic replacement pada filesystem yang sama. Jika filesystem tidak mendukung atomic replacement atau penulisan gagal, aplikasi melaporkan gagal; state aktif dan draft tetap dipertahankan. Gunakan direktori lokal yang dapat ditulis, bukan folder sinkronisasi/cloud atau network drive.

Untuk memakai folder terpisah, jalankan dari root proyek:

```text
./mvnw -Dlaundry.data.dir=target/demo-data javafx:run
```

Di PowerShell gunakan `.\mvnw.cmd -Dlaundry.data.dir=target/demo-data javafx:run`. Untuk path yang memiliki spasi, bungkus seluruh argumen `-Dlaundry.data.dir=...` dengan tanda kutip. Folder relatif dihitung dari direktori kerja aplikasi.

Data contoh tersedia pada [docs/data-demo.json](docs/data-demo.json). Untuk demo terisi, tutup aplikasi demo, buat `target/demo-data`, lalu salin file contoh menjadi `target/demo-data/laundry.json`. Jalankan kembali dengan property yang sama. Data contoh diuji melalui `PenyimpananFileTest` dan tidak memakai data pelanggan nyata. **`clean` menghapus seluruh `target`, termasuk data demo dan screenshot; data default di home pengguna tidak terpengaruh.**

## Bahan UAS

- [Laporan](docs/laporan.md) menjelaskan kode nyata dan pemenuhan rubrik.
- [Class diagram SVG](docs/diagram/class-diagram.svg) memiliki [source DOT](docs/diagram/class-diagram.dot). Graphviz hanya diperlukan bila ingin menghasilkan ulang SVG, bukan untuk menjalankan aplikasi.
- Buka [slide HTML](docs/presentasi.html) di browser; gunakan tombol/keyboard untuk navigasi dan Print/Save as PDF untuk ekspor.
- [Naskah demo dan checklist pengumpulan](docs/naskah-demo.md) memuat bagian yang harus diselesaikan tim: identitas, pembagian tugas nyata, peninjauan, rekaman, dan pengumpulan LeADS.

## Batas portabilitas

- Bagikan source code, `pom.xml`, dan seluruh file wrapper, termasuk folder tersembunyi `.mvn`. Jangan membagikan `target` sebagai aplikasi lintas OS.
- `clean verify` menghasilkan JAR biasa, bukan installer atau aplikasi mandiri yang sudah menyertakan JavaFX dan JDK. Untuk saat ini, jalankan dengan wrapper.
- Tidak ada path Linux, Windows, atau macOS yang ditanam di source/config proyek. Saat membuat penyimpanan nanti, gunakan `Path`/`Files` dan lokasi yang bisa ditulis pengguna.
- Dukungan konfigurasi lintas OS tidak sama dengan pengujian di seluruh OS. Setiap anggota perlu menjalankan test dan GUI di komputernya sebelum pengumpulan.

## Referensi resmi

- [JavaFX dengan Maven](https://openjfx.io/openjfx-docs/maven)
- [Apache Maven Wrapper](https://maven.apache.org/tools/wrapper/)
- [JUnit 5 User Guide](https://docs.junit.org/5.14.2/user-guide/)


ID memakai `String`: `PLG1`, `PES1`, dan `BYR1`. Pengelola mencari nomor yang belum
dipakai dari data tersimpan. ID lama tetap dibaca sebagai teks, tanpa mengubah relasi pesanan.

Mulai belajar dari `Pelanggan`: field, constructor, `if`, perulangan, dan getter.
Class ini tidak membutuhkan import atau `@Override`. Setter tidak disediakan karena
perubahan pelanggan belum menjadi fitur aplikasi. Setelah itu baca `LayananLaundry`
dan turunannya: `@Override` menandai method turunan yang mengisi aturan milik induknya.
JavaFX dan penyimpanan file dipelajari terakhir karena membutuhkan konsep tambahan.
