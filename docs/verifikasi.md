# Catatan Verifikasi

## Refactor untuk pembelajaran

Source pada branch `uas/codex` disederhanakan pada 29 November 2026: class biasa menggantikan record, loop menggantikan stream, API pembayaran nullable, dan handler GUI sinkron. Bagian hasil di bawah adalah riwayat verifikasi versi sebelum refactor, bukan bukti bahwa versi terbaru telah lulus pemeriksaan yang sama. Hasil pemeriksaan refactor dicatat terpisah setelah dijalankan.

### Hasil refactor yang benar-benar dijalankan

Lingkungan: Linux x64, JDK 21, Maven 3.9.11 dari instalasi wrapper yang sudah tersedia. Dependency disalin ke cache sementara `/tmp/laundry-beginner-m2`; tidak ada path lokal tersebut yang ditambahkan ke konfigurasi proyek.

- Kompilasi 18 source aplikasi dan 11 source test berhasil.
- Test default: 62 test non-GUI lulus; dua test GUI dilewati sesuai konfigurasi default.
- Dua test `LaundryGuiSmokeTest` dijalankan terpisah dengan `-Dlaundry.gui.tests=true`: keduanya lulus, tanpa failure/error/skipped.
- Enam `PenyimpananFileTest` dijalankan ulang sesudah penyederhanaan iterasi file pada test: semuanya lulus.
- Laporan Surefire terakhir untuk 11 class mencatat total 64 test, 0 failure, 0 error, dan 0 skipped. Angka ini merangkum beberapa pemanggilan Maven, bukan satu perintah tunggal.
- Diagram DOT berhasil dirender menjadi SVG dan `git diff --check` tidak melaporkan masalah whitespace.

Perintah Maven yang digunakan (masing-masing dengan JDK dan cache sementara di atas):

```sh
mvn -B -ntp -Dmaven.repo.local=/tmp/laundry-beginner-m2 test
mvn -o -B -ntp -Dmaven.repo.local=/tmp/laundry-beginner-m2 -Dtest=LaundryGuiSmokeTest -Dlaundry.gui.tests=true test
mvn -o -B -ntp -Dmaven.repo.local=/tmp/laundry-beginner-m2 -Dtest=PenyimpananFileTest test
```

Smoke test GUI memeriksa startup, pelepasan lock, tambah pelanggan, klik ganda, berat tidak valid, transaksi campuran Rp48.750, perubahan status, pembayaran, restart, dan kegagalan simpan tanpa menghapus draft/data lama. Pemeriksaan klik ganda disesuaikan dengan navigasi sinkron: referensi tombol disimpan sebelum klik pertama memindahkan layar.

JavaFX masih memberi warning classpath/unnamed module; kedua test GUI tetap lulus. Windows/macOS, pemeriksaan keyboard manual, dan uji data besar belum dijalankan. Tidak ada klaim build distribusi atau pengumpulan UAS dari refactor ini.

## Lingkungan dan versi sebelum refactor

Verifikasi dilakukan pada 27 November 2026 di Linux x64 dengan OpenJDK 21.0.13.1. Branch implementasi adalah `uas/codex`; perubahan belum di-commit atau di-push. Windows/macOS dan komputer anggota lain belum diuji langsung.

Pengujian menggunakan Maven Wrapper proyek dengan cache Maven/dependency terisolasi dan `JAVA_HOME` diarahkan ke JDK 21. Pengaturan cache/JDK lokal hanya untuk proses verifikasi, bukan ditanam dalam source/config aplikasi.

## Hasil akhir

| Pemeriksaan | Hasil |
| --- | --- |
| Build bersih dan seluruh test, termasuk GUI | **64 test lulus, 0 failure, 0 error, 0 skipped**; `BUILD SUCCESS` |
| Source salinan tanpa `.git`, `.classpath`, `.project`, atau `.settings` | Build bersih berhasil; **62 test lulus, 2 GUI test dilewati sesuai default** |
| Source salinan tanpa `DISPLAY` dan `WAYLAND_DISPLAY` | Build/test offline berhasil setelah parser dipisahkan dari class tampilan; tidak memerlukan rendering JavaFX |
| Launcher `javafx:run` dengan folder data terpisah | Plugin menjalankan aplikasi dan startup membuat lock pada folder data yang dipilih; proses interaktif dihentikan sebagai cleanup, bukan dinilai dari `BUILD SUCCESS` |
| Diagram | Source DOT berhasil dirender menjadi SVG menggunakan Graphviz |
| Slide HTML | 12 slide; pemeriksaan JavaScript dengan Node memverifikasi tombol, batas awal/akhir, keyboard, state ARIA, serta perilaku Space pada button |
| Screenshot GUI | Pelanggan, pesanan campuran, daftar/rincian, dan tampilan sempit diperiksa; kontrol form diperbaiki agar tarif/tombol tidak terpotong |
| Diff tracked | `git diff --check` pernah dijalankan dan tidak melaporkan whitespace error; dokumen bukti ini ditambahkan setelah pemeriksaan tersebut |

Perintah inti yang diverifikasi:

```sh
./mvnw -Dlaundry.gui.tests=true clean verify
./mvnw -o clean verify
./mvnw -Dlaundry.data.dir=target/manual-smoke-data javafx:run
```

Eksekusi sebenarnya juga memakai `-B`, `-ntp`, cache dependency sementara melalui `-Dmaven.repo.local`, serta cache distribusi melalui `MAVEN_USER_HOME`. Pada pemeriksaan headless, variabel `DISPLAY` dan `WAYLAND_DISPLAY` dihapus hanya dari proses uji.

Hasil Surefire tersedia pada `target/surefire-reports`. `clean` menghapus hasil sebelumnya; screenshot yang dipakai laporan disalin ke `docs/gambar` agar tetap tersedia. JavaFX mengeluarkan warning classpath/unnamed module pada smoke test Surefire; kedua test GUI tetap lulus. Tidak ada security protection yang dimatikan untuk menyembunyikan warning tersebut.

## Skenario yang dijalankan

- Identitas pelanggan valid/tidak valid, nomor berawalan nol, query kosong, pencarian case-insensitive, dan hasil tidak ditemukan.
- Berat bulat/pecahan, presisi, minimum berat, jumlah satuan pecahan, tarif tidak sah, pembulatan HALF_UP, serta overflow subtotal/total.
- Collection internal terlindungi, total campuran, kedua override melalui kontrak induk, dan tarif transaksi lama setelah pemuatan ulang.
- Urutan status sah/tidak sah, pembayaran di awal, nominal salah, pembayaran berulang, waktu pembayaran salah, dan pengambilan sebelum lunas.
- State aktif tidak berubah ketika penyimpanan gagal, termasuk tambah pelanggan, buat pesanan, pembayaran, dan status.
- JSON round-trip, versi salah, duplicate key, trailing data, ID duplikat, referensi hilang, jenis/status tidak dikenal, file rusak, cleanup temporary file, lock instance kedua, pelepasan lock, dan validitas data demo.
- Parser input menerima koma/titik serta menolak format ambigu. Parser dipindahkan ke `InputJumlah` setelah uji salinan menemukan coupling dengan inisialisasi JavaFX native.
- Startup asynchronous `Main` dan pelepasan lock sesudah stop.
- GUI: tambah pelanggan, submit ganda, input berat salah, 1,25 kg + 2 selimut = Rp48.750, simpan, proses, siap, bayar, selesai, pencarian kosong, dan restart.
- GUI: target penulisan dibuat tidak dapat diganti dalam folder test sementara; pesan gagal tampil, draft tetap ada, dan jumlah pesanan aktif tidak bertambah.

## Keterbatasan yang masih perlu dikerjakan tim

- Pengujian Windows/macOS, komputer anggota, dan perangkat presentasi belum dicatat sebagai lulus.
- Navigasi keyboard/Tab manual serta pemeriksaan layout di seluruh perangkat tim belum dilakukan. Window manager Linux dapat menentukan ukuran aktual jendela; screenshot menunjukkan layout sempit yang benar-benar tampil.
- Slide diuji pada logika navigasinya; layout browser dan hasil Print/Save as PDF belum diperiksa secara visual.
- Identitas/NIM, pembagian tugas nyata, peninjauan seluruh anggota, video, ekspor format akhir dosen, dan unggahan LeADS belum selesai.
- Pengujian tambahan dihentikan atas permintaan pengguna setelah hasil di atas diperoleh. Tidak ada klaim pemeriksaan lanjutan setelah permintaan tersebut.

### Revisi ID teks untuk pembelajaran pemula — 29 November 2026

- ID pelanggan, pesanan, dan pembayaran sekarang berupa String dengan awalan PLG, PES, dan BYR.
- Validasi null memakai if; Pelanggan tidak memakai import, final, regex, atau override.
- Test bisnis dan penyimpanan: 62 lulus. Dua test GUI dijalankan terpisah dan keduanya lulus.
- Test restart juga memastikan ID berikutnya PLG2, PES2, dan BYR2 setelah data pertama dimuat kembali.
- Fixture data lama tetap berhasil dimuat; ID lama dipertahankan sebagai teks.
- Diagram berhasil dibuat ulang dan git diff --check bersih.
- Belum diperiksa pada Windows/macOS atau dengan data besar. JavaFX masih menampilkan peringatan unnamed module.
