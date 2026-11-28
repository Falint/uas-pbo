# Catatan Verifikasi

## Lingkungan dan versi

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
