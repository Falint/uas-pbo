# TKT-010 — Lengkapi tiga layar dan satu alur operasional

- Status: REVIEW
- Penanggung jawab: Implementasi/bahan teknis Codex; review, identitas, dan pekerjaan anggota tetap tanggung jawab tim.
- Prasyarat: [TKT-009](009-penyimpanan-lokal.md).

## Tujuan

Hubungkan fitur yang sudah teruji menjadi aplikasi dengan minimal tiga layar yang konsisten.

## Target file

`ui/FormPelanggan.java`, `ui/FormPesanan.java`, `ui/DaftarPesanan.java`, dan `Main.java`. Ubah pengelola atau model hanya jika integrasi menunjukkan perilaku yang memang belum tersedia.

## Pekerjaan

- [x] Lengkapi navigasi sederhana untuk Pelanggan, Pesanan Baru, dan Daftar/Detail Pesanan.
- [x] Tampilkan daftar pesanan dengan pencarian dan kondisi hasil kosong.
- [x] Tampilkan rincian dan sediakan tindakan status serta pembayaran melalui API yang sudah diuji.
- [x] Muat data saat startup dan hubungkan penyimpanan pada tindakan yang membutuhkan.
- [x] Gunakan pengelola yang sama pada seluruh layar dan perbarui tampilan setelah perubahan berhasil.
- [x] Tampilkan error validasi/penyimpanan secara jelas; cegah submit berulang yang menghasilkan transaksi ganda.
- [ ] Periksa label input, navigasi keyboard, resize, dan tata letak konsisten.
- [x] Jalankan alur penuh: pelanggan, pesanan kiloan/satuan, status, pembayaran, selesai, restart.

## Kriteria selesai

- [x] Minimal tiga layar benar-benar dapat digunakan dan dihubungkan melalui navigasi.
- [x] Tidak ada rumus bisnis atau akses file langsung dalam handler GUI.
- [x] Tampilan hanya mengonfirmasi tindakan setelah operasi berhasil.
- [x] Data sesudah restart sesuai data sebelum aplikasi ditutup.
- [x] Automated test tetap lulus setelah integrasi.

## Bukti verifikasi

Tiga layar dan alur campuran pelanggan → pesanan → proses → siap → bayar → selesai → restart lulus LaundryGuiSmokeTest. Simpan dinonaktifkan selama Task dan keranjang kosong; draft dipertahankan saat tulis gagal. Screenshot diperiksa dan layout input diperbaiki agar tombol/tarif tidak terpotong pada jendela sempit. Tab manual belum dicatat.

Lihat [catatan verifikasi](../verifikasi.md) untuk hasil dan batas pemeriksaan.

## Batas tiket

Tidak menambah dashboard, animasi dekoratif, framework navigasi, atau redesain menyeluruh sebelum alur wajib stabil.

Berikutnya: [TKT-011](011-verifikasi-lintas-os.md). Kembali ke [peta tiket](README.md).

Catatan refactor pembelajaran: handler kini sinkron tanpa Task. Tombol simpan mengikuti kondisi keranjang/pelanggan; draft baru dibersihkan setelah penyimpanan berhasil. Bukti lama di atas bersifat historis; hasil versi terbaru dicatat di `docs/verifikasi.md`.
