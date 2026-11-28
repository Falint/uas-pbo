# TKT-006 — Tambahkan layanan satuan dan buktikan polymorphism

- Status: REVIEW
- Penanggung jawab: Implementasi/bahan teknis Codex; review, identitas, dan pekerjaan anggota tetap tanggung jawab tim.
- Prasyarat: [TKT-005](005-gui-pesanan-kiloan.md).

## Tujuan

Pesanan menjalankan perhitungan kiloan dan satuan melalui kontrak layanan yang sama.

## Target file

`model/LayananSatuan.java`, `ui/FormPesanan.java`, `model/LayananSatuanTest.java` pada direktori test, serta test pesanan yang memakai kedua jenis layanan. Sesuaikan kontrak layanan hanya bila hasil review mengharuskannya.

## Pekerjaan

- [x] Buat layanan satuan sebagai turunan `LayananLaundry` dengan override perhitungan.
- [x] Tolak jumlah nol, negatif, atau pecahan berdasarkan kontrak jumlah/satuan pada TKT-002.
- [x] Panggil perhitungan melalui referensi `LayananLaundry`, termasuk dalam item/pesanan.
- [x] Hindari `instanceof` atau percabangan jenis layanan untuk memilih rumus pada pesanan/handler.
- [x] Tambahkan pilihan layanan satuan dan label satuan input yang sesuai ke form.
- [x] Buat test kedua implementasi melalui kontrak induk dan satu pesanan berisi layanan berbeda.
- [x] Jalankan GUI menggunakan kedua layanan; override harus benar-benar dieksekusi.

## Kriteria selesai

- [x] Biaya kiloan dan satuan benar untuk contoh yang disepakati.
- [x] Test memperlihatkan pemanggilan polymorphic dan penolakan input yang tidak valid.
- [x] Penambahan layanan satuan tidak menambah rumus khusus ke `PesananLaundry` atau handler GUI.
- [ ] Tim dapat menunjukkan bukti inheritance, abstract class, polymorphism, dan OCP dalam alur yang berjalan.

## Bukti verifikasi

LayananSatuanTest dan PesananLaundryTest menjalankan kedua override lewat kontrak induk. GUI membuat 1,25 kg dan 2 selimut dengan total Rp48.750. Tidak ada rumus berbasis instanceof dalam pesanan/handler. Penjelasan OOP/OCP ada pada laporan; demonstrasi pemahaman anggota masih menunggu.

Lihat [catatan verifikasi](../verifikasi.md) untuk hasil dan batas pemeriksaan.

## Batas tiket

Tidak membuat katalog layanan yang dapat diedit, plugin layanan, atau konfigurasi jenis layanan dinamis.

Berikutnya: [TKT-007](007-pelanggan-dan-pencarian.md). Kembali ke [peta tiket](README.md).
