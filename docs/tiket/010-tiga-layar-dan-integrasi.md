# TKT-010 — Lengkapi tiga layar dan satu alur operasional

- Status: TODO
- Penanggung jawab: Belum ditentukan.
- Prasyarat: [TKT-009](009-penyimpanan-lokal.md).

## Tujuan

Hubungkan fitur yang sudah teruji menjadi aplikasi dengan minimal tiga layar yang konsisten.

## Target file

`ui/FormPelanggan.java`, `ui/FormPesanan.java`, `ui/DaftarPesanan.java`, dan `Main.java`. Ubah pengelola atau model hanya jika integrasi menunjukkan perilaku yang memang belum tersedia.

## Pekerjaan

- [ ] Lengkapi navigasi sederhana untuk Pelanggan, Pesanan Baru, dan Daftar/Detail Pesanan.
- [ ] Tampilkan daftar pesanan dengan pencarian dan kondisi hasil kosong.
- [ ] Tampilkan rincian dan sediakan tindakan status serta pembayaran melalui API yang sudah diuji.
- [ ] Muat data saat startup dan hubungkan penyimpanan pada tindakan yang membutuhkan.
- [ ] Gunakan pengelola yang sama pada seluruh layar dan perbarui tampilan setelah perubahan berhasil.
- [ ] Tampilkan error validasi/penyimpanan secara jelas; cegah submit berulang yang menghasilkan transaksi ganda.
- [ ] Periksa label input, navigasi keyboard, resize, dan tata letak konsisten.
- [ ] Jalankan alur penuh: pelanggan, pesanan kiloan/satuan, status, pembayaran, selesai, restart.

## Kriteria selesai

- [ ] Minimal tiga layar benar-benar dapat digunakan dan dihubungkan melalui navigasi.
- [ ] Tidak ada rumus bisnis atau akses file langsung dalam handler GUI.
- [ ] Tampilan hanya mengonfirmasi tindakan setelah operasi berhasil.
- [ ] Data sesudah restart sesuai data sebelum aplikasi ditutup.
- [ ] Automated test tetap lulus setelah integrasi.

## Bukti verifikasi

Belum diisi. Catat langkah demo, hasil tiap langkah, dan masalah yang ditemukan beserta penyelesaiannya.

## Batas tiket

Tidak menambah dashboard, animasi dekoratif, framework navigasi, atau redesain menyeluruh sebelum alur wajib stabil.

Berikutnya: [TKT-011](011-verifikasi-lintas-os.md). Kembali ke [peta tiket](README.md).
