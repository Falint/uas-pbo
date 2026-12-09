# TKT-009 — Simpan data lokal melalui interface

- Status: DOING
- Penanggung jawab: Farrel Gerardo Purba
- Prasyarat: [TKT-008](008-status-dan-pembayaran.md).

## Tujuan

Data pelanggan dan pesanan dapat dipakai kembali setelah restart tanpa mengikat logic bisnis pada detail akses file.

## Target file

`penyimpanan/PenyimpananLaundry.java`, `penyimpanan/PenyimpananFile.java`, `service/PengelolaLaundry.java`, `Main.java`, dan `penyimpanan/PenyimpananFileTest.java` pada direktori test. Nama implementasi boleh disesuaikan bila format lain dipilih setelah review.

## Pekerjaan

- [ ] Pilih satu format penyimpanan dan catat alasan singkatnya. Jika membutuhkan dependency, jelaskan kebutuhan sebelum menambahkannya.
- [ ] Buat interface untuk kebutuhan penyimpanan yang benar-benar dipanggil pengelola; buat satu implementasi nyata.
- [ ] Berikan implementasi dari `Main` melalui constructor sehingga pengelola bergantung pada interface.
- [ ] Simpan dan muat pelanggan, pesanan, item, harga yang disepakati, status, serta pembayaran.
- [ ] Pertahankan hubungan ID dan cegah perubahan tarif masa depan mengubah harga pesanan lama.
- [ ] Gunakan `Path`/`Files`, encoding yang konsisten untuk teks, dan lokasi yang dapat ditulis pengguna tanpa path OS tertentu.
- [ ] Tangani penggunaan pertama ketika file belum ada, data rusak, dan kegagalan menulis.
- [ ] Lindungi data lama ketika penulisan/pembacaan gagal; jangan menganggap data rusak sebagai daftar kosong lalu menimpanya.
- [ ] Buat test menggunakan JUnit `@TempDir` untuk simpan-muat dan kasus kegagalan yang relevan.
- [ ] Jelaskan kepada pemanggil kapan perubahan dianggap berhasil; jangan menampilkan sukses jika penyimpanan gagal.

## Kriteria selesai

- [ ] Pesanan beserta identitas pelanggan, rincian, status, dan pembayaran tetap benar setelah disimpan lalu dimuat ulang.
- [ ] Test tidak menyentuh folder data pengguna.
- [ ] Kegagalan file tidak menyebabkan kehilangan data lama atau pesan sukses palsu.
- [ ] Tim dapat menunjukkan interface yang dipakai, constructor injection, dan bukti DIP.

## Keputusan dan bukti verifikasi

Belum diisi. Catat format, lokasi data, kebijakan saat simpan gagal, perintah test, dan hasil percobaan restart.

## Batas tiket

Tidak membuat banyak backend, cloud sync, migrasi umum, atau repository untuk setiap class. Database tidak diwajibkan PDF UAS.

Berikutnya: [TKT-010](010-tiga-layar-dan-integrasi.md). Kembali ke [peta tiket](README.md).
