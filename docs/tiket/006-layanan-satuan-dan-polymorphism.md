# TKT-006 — Tambahkan layanan satuan dan buktikan polymorphism

- Status: TODO
- Penanggung jawab: Belum ditentukan.
- Prasyarat: [TKT-005](005-gui-pesanan-kiloan.md).

## Tujuan

Pesanan menjalankan perhitungan kiloan dan satuan melalui kontrak layanan yang sama.

## Target file

`model/LayananSatuan.java`, `ui/FormPesanan.java`, `model/LayananSatuanTest.java` pada direktori test, serta test pesanan yang memakai kedua jenis layanan. Sesuaikan kontrak layanan hanya bila hasil review mengharuskannya.

## Pekerjaan

- [ ] Buat layanan satuan sebagai turunan `LayananLaundry` dengan override perhitungan.
- [ ] Tolak jumlah nol, negatif, atau pecahan berdasarkan kontrak jumlah/satuan pada TKT-002.
- [ ] Panggil perhitungan melalui referensi `LayananLaundry`, termasuk dalam item/pesanan.
- [ ] Hindari `instanceof` atau percabangan jenis layanan untuk memilih rumus pada pesanan/handler.
- [ ] Tambahkan pilihan layanan satuan dan label satuan input yang sesuai ke form.
- [ ] Buat test kedua implementasi melalui kontrak induk dan satu pesanan berisi layanan berbeda.
- [ ] Jalankan GUI menggunakan kedua layanan; override harus benar-benar dieksekusi.

## Kriteria selesai

- [ ] Biaya kiloan dan satuan benar untuk contoh yang disepakati.
- [ ] Test memperlihatkan pemanggilan polymorphic dan penolakan input yang tidak valid.
- [ ] Penambahan layanan satuan tidak menambah rumus khusus ke `PesananLaundry` atau handler GUI.
- [ ] Tim dapat menunjukkan bukti inheritance, abstract class, polymorphism, dan OCP dalam alur yang berjalan.

## Bukti verifikasi

Belum diisi. Catat test dan contoh demo untuk kedua override, bukan hanya screenshot deklarasi class.

## Batas tiket

Tidak membuat katalog layanan yang dapat diedit, plugin layanan, atau konfigurasi jenis layanan dinamis.

Berikutnya: [TKT-007](007-pelanggan-dan-pencarian.md). Kembali ke [peta tiket](README.md).
