# TKT-009 — Simpan data lokal melalui interface

- Status: REVIEW
- Penanggung jawab: Implementasi/bahan teknis Codex; review, identitas, dan pekerjaan anggota tetap tanggung jawab tim.
- Prasyarat: [TKT-008](008-status-dan-pembayaran.md).

## Tujuan

Data pelanggan dan pesanan dapat dipakai kembali setelah restart tanpa mengikat logic bisnis pada detail akses file.

## Target file

`penyimpanan/PenyimpananLaundry.java`, `penyimpanan/PenyimpananFile.java`, `service/PengelolaLaundry.java`, `Main.java`, dan `penyimpanan/PenyimpananFileTest.java` pada direktori test. Nama implementasi boleh disesuaikan bila format lain dipilih setelah review.

## Pekerjaan

- [x] Pilih satu format penyimpanan dan catat alasan singkatnya. Jika membutuhkan dependency, jelaskan kebutuhan sebelum menambahkannya.
- [x] Buat interface untuk kebutuhan penyimpanan yang benar-benar dipanggil pengelola; buat satu implementasi nyata.
- [x] Berikan implementasi dari `Main` melalui constructor sehingga pengelola bergantung pada interface.
- [x] Simpan dan muat pelanggan, pesanan, item, harga yang disepakati, status, serta pembayaran.
- [x] Pertahankan hubungan ID dan cegah perubahan tarif masa depan mengubah harga pesanan lama.
- [x] Gunakan `Path`/`Files`, encoding yang konsisten untuk teks, dan lokasi yang dapat ditulis pengguna tanpa path OS tertentu.
- [x] Tangani penggunaan pertama ketika file belum ada, data rusak, dan kegagalan menulis.
- [x] Lindungi data lama ketika penulisan/pembacaan gagal; jangan menganggap data rusak sebagai daftar kosong lalu menimpanya.
- [x] Buat test menggunakan JUnit `@TempDir` untuk simpan-muat dan kasus kegagalan yang relevan.
- [x] Jelaskan kepada pemanggil kapan perubahan dianggap berhasil; jangan menampilkan sukses jika penyimpanan gagal.

## Kriteria selesai

- [x] Pesanan beserta identitas pelanggan, rincian, status, dan pembayaran tetap benar setelah disimpan lalu dimuat ulang.
- [x] Test tidak menyentuh folder data pengguna.
- [x] Kegagalan file tidak menyebabkan kehilangan data lama atau pesan sukses palsu.
- [ ] Tim dapat menunjukkan interface yang dipakai, constructor injection, dan bukti DIP.

## Keputusan dan bukti verifikasi

Format JSON UTF-8 versi 1 melalui Jackson Databind 2.21.9; default home pengguna/.manajemen-laundry, override laundry.data.dir. Snapshot disimpan sebelum state aktif diganti. Temporary file + atomic replacement melindungi file lama; lock menolak instance kedua. Test @TempDir mencakup round-trip, tarif lama, referensi/ID/status invalid, file rusak, target tulis gagal, pelepasan lock, dan data demo. GUI gagal tulis mempertahankan draft serta pesanan lama. Bukti DIP ada pada laporan; pemahaman seluruh anggota belum dikonfirmasi.

Lihat [catatan verifikasi](../verifikasi.md) untuk hasil dan batas pemeriksaan.

## Batas tiket

Tidak membuat banyak backend, cloud sync, migrasi umum, atau repository untuk setiap class. Database tidak diwajibkan PDF UAS.

Berikutnya: [TKT-010](010-tiga-layar-dan-integrasi.md). Kembali ke [peta tiket](README.md).
