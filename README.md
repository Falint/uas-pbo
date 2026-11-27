# Manajemen Laundry

Workspace awal UAS Pemrograman Berorientasi Objek. Saat ini aplikasi hanya membuka jendela JavaFX; fitur laundry dikerjakan bertahap mengikuti [ALUR-PENGERJAAN.md](ALUR-PENGERJAAN.md).

## Teknologi

- Java 21 sebagai versi target dan versi yang disarankan untuk seluruh anggota.
- JavaFX 21.0.13.1 untuk GUI desktop.
- Maven 3.9.11 melalui Maven Wrapper untuk build dan pengelolaan dependency.
- JUnit Jupiter 5.14.2 untuk automated test.

Belum menggunakan FXML, Scene Builder, database, framework dependency injection, atau konfigurasi IDE khusus. Tampilan awal ditulis langsung dengan JavaFX. Pilihan ini cukup untuk memulai; bukan aturan wajib industri.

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

Pada Windows Command Prompt, gunakan `mvnw.cmd` tanpa awalan `.\`. Jika macOS/Linux menampilkan `Permission denied` setelah menyalin proyek, jalankan `chmod +x mvnw`, lalu ulangi perintah.

GUI awal menampilkan judul **Manajemen Laundry** dan pesan kesiapan workspace. Tutup jendela untuk mengakhiri aplikasi.

Gunakan perintah `javafx:run` sebagai cara menjalankan yang konsisten antaranggota. Tombol Run pada IDE mungkin memerlukan pengaturan JavaFX tambahan; jangan menambahkan path SDK lokal ke `pom.xml`.

## Struktur awal

```text
.
├── .mvn/wrapper/maven-wrapper.properties
├── mvnw
├── mvnw.cmd
├── pom.xml
├── README.md
├── ALUR-PENGERJAAN.md
└── src
    ├── main/java/id/ac/laundry/Main.java
    └── test/java/id/ac/laundry/WorkspaceTest.java
```

`Main` adalah entry point dan pembuka GUI. `WorkspaceTest` adalah smoke test untuk memastikan dependency JavaFX tersedia melalui JUnit tanpa membuka jendela. Test tersebut **belum menguji fitur laundry, rendering, atau native library GUI**.

Tambahkan test bisnis di `src/test/java` dengan package yang mengikuti class yang diuji dan nama berakhiran `Test`, misalnya `LayananKiloanTest`. Test bisnis memanggil class domain langsung; tidak memerlukan `main` atau GUI. Hasil test tersedia di `target/surefire-reports/`.

## Batas portabilitas

- Bagikan source code, `pom.xml`, dan seluruh file wrapper, termasuk folder tersembunyi `.mvn`. Jangan membagikan `target` sebagai aplikasi lintas OS.
- `clean verify` menghasilkan JAR biasa, bukan installer atau aplikasi mandiri yang sudah menyertakan JavaFX dan JDK. Untuk saat ini, jalankan dengan wrapper.
- Tidak ada path Linux, Windows, atau macOS yang ditanam di source/config proyek. Saat membuat penyimpanan nanti, gunakan `Path`/`Files` dan lokasi yang bisa ditulis pengguna.
- Dukungan konfigurasi lintas OS tidak sama dengan pengujian di seluruh OS. Setiap anggota perlu menjalankan test dan GUI di komputernya sebelum pengumpulan.

## Referensi resmi

- [JavaFX dengan Maven](https://openjfx.io/openjfx-docs/maven)
- [Apache Maven Wrapper](https://maven.apache.org/tools/wrapper/)
- [JUnit 5 User Guide](https://docs.junit.org/5.14.2/user-guide/)
