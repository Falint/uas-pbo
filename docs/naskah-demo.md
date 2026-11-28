# Naskah Demo dan Paket Pengumpulan

## Sebelum merekam

- Isi nama/NIM dan pembagian tugas nyata pada laporan dan slide. Tentukan 3–4 pembicara sesuai anggota.
- Jalankan `clean verify` dan, pada desktop, `-Dlaundry.gui.tests=true test` melalui wrapper.
- Ikuti README untuk lokasi demo terpisah. Siapkan folder `target/demo-data` setelah perintah `clean`; salin `docs/data-demo.json` sebagai `laundry.json` saat aplikasi tertutup.
- Jalankan `./mvnw -Dlaundry.data.dir=target/demo-data javafx:run`; Windows menggunakan `.\mvnw.cmd`.
- Buka `docs/presentasi.html` pada browser. Panah kanan/kiri, Page Down/Up, dan tombol navigasi memindahkan slide; Home/End menuju awal/akhir. Print/Save as PDF menampilkan seluruh slide.
- Tutup aplikasi yang menggunakan data demo sebelum menjalankan instance lain. Jangan memakai data pelanggan nyata.

## Pembagian bicara yang diusulkan

| Bagian | Penanggung jawab | Isi |
| --- | --- | --- |
| Masalah dan alur pengguna | Isi anggota 1 | Alasan domain laundry, scope, aturan transaksi |
| Model dan OOP | Isi anggota 2 | Tujuh class, encapsulation, hierarki layanan, override berjalan |
| GUI dan penyimpanan | Isi anggota 3 | Event handler, task background, interface, snapshot dan atomic replacement |
| Pengujian dan evaluasi | Isi anggota 4, atau dibagi bila tiga orang | Demo error, restart, hasil test, batas OS dan fitur |

Ini usulan pembagian presentasi, bukan klaim kontribusi implementasi. Semua anggota tetap wajib menguasai seluruh bagian. PDF tidak menetapkan durasi video; ikuti ketentuan tambahan dosen bila ada.

## Urutan demo

1. Pada layar Pelanggan, tambahkan `Citra Demo` dengan telepon `082345678901`. Cari `citra`, lalu cari angka awal telepon. Jelaskan bahwa telepon disimpan sebagai teks.
2. Buka Pesanan baru dan pilih Citra. Masukkan berat `0,5`; tunjukkan penolakan tanpa menambah item. Perbaiki menjadi `1,25` dan tambahkan kiloan.
3. Pilih Selimut, masukkan `1,5` untuk menunjukkan penolakan. Perbaiki menjadi `2`, lalu tambahkan. Total harus Rp48.750.
4. Tunjukkan method `ItemPesanan` yang memanggil `LayananLaundry.hitungBiaya`: kedua override berjalan tanpa rumus dalam handler. Bila perlu, hapus satu item draft dan tambahkan kembali.
5. Simpan pesanan. Tunjukkan ID lengkap pada rincian, pelanggan yang sama, status Diterima, serta Belum lunas. Cari pesanan menggunakan nama atau awalan ID.
6. Klik Mulai proses, lalu Tandai siap diambil. Tunjukkan tombol penyelesaian belum tersedia sebelum lunas.
7. Catat pembayaran dan konfirmasikan Rp48.750. Jelaskan bahwa ini pencatatan pembayaran yang diterima petugas, bukan integrasi bank. Tombol bayar kemudian nonaktif.
8. Klik Selesaikan / diambil dan konfirmasikan penyerahan. Tunjukkan status Selesai; tindakan lama tidak dapat diulang.
9. Tutup dan buka aplikasi memakai direktori demo yang sama. Cari Citra dan periksa jumlah item, tarif, status, serta pembayaran tetap benar.
10. Tunjukkan hasil test dan class diagram. Jelaskan bahwa Windows/macOS hanya dinyatakan lulus setelah anggota benar-benar mencobanya.

Demo gagal tulis otomatis tersedia dalam smoke test GUI; tidak perlu merusak folder data saat merekam. Gunakan test dan jelaskan bahwa draft serta state lama dipertahankan ketika penyimpanan gagal.

## Pertanyaan silang untuk latihan

- Mengapa class domain tidak mengimpor JavaFX?
- Method mana yang menjalankan polymorphism, dan bagaimana membuktikan kedua override dipakai?
- Mengapa pembayaran berbeda dari status proses?
- Apa yang terjadi jika total overflow, file rusak, atau penulisan gagal?
- Di mana SRP, OCP, dan DIP diterapkan? Mengapa OCP tidak berarti setiap file bebas perubahan?
- Mengapa service menyimpan kandidat sebelum mengganti state aktif?
- Mengapa JAR pada `target` belum menjadi aplikasi mandiri lintas OS?

## Checklist akhir tim

- [ ] Nama/NIM, kontribusi nyata, dan pembagian bicara sudah diisi.
- [ ] Semua anggota mencoba aplikasi, membaca laporan, dan dapat menjelaskan seluruh source.
- [ ] Pengujian manual Tab, resize, dan keterbacaan pada komputer demo dicatat pada TKT-011.
- [ ] Windows/macOS yang dipakai anggota diuji atau tetap ditulis belum diuji.
- [ ] Laporan ditinjau dan diekspor sesuai format akhir yang diminta dosen.
- [ ] Slide ditinjau; PDF diekspor bila diperlukan.
- [ ] Video melibatkan semua anggota; suara jelas, tampilan terbaca, dan file dapat diputar.
- [ ] Paket source menyertakan `.mvn`, `mvnw`, `mvnw.cmd`, `pom.xml`, `src`, `docs`, README, dan alur pengerjaan.
- [ ] Jangan menyertakan `target`, data pengguna, secret, atau folder `.git` dalam paket pengumpulan.
- [ ] Jalankan source dari salinan baru dan ikuti README tanpa file IDE lokal.
- [ ] Unggah source, laporan, slide, dan video ke LeADS sebelum 18 Desember 2026 pukul 23.59 WIB.
- [ ] Simpan bukti penerimaan unggahan pada TKT-013. Belum ada unggahan atau bukti penerimaan dalam repositori ini.
