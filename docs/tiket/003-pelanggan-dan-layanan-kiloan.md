# TKT-003 — Buat pelanggan dan layanan kiloan

- Status: TODO
- Penanggung jawab: Belum ditentukan.
- Prasyarat: [TKT-002](002-aturan-dan-rancangan.md).

## Tujuan

Representasikan pelanggan dan hitung biaya layanan kiloan tanpa GUI.

## Target file

Di `src/main/java/id/ac/laundry/model/`: `Pelanggan.java`, `LayananLaundry.java`, dan `LayananKiloan.java`. Di package test yang sama: `PelangganTest.java` dan `LayananKiloanTest.java`.

## Pekerjaan

- [ ] Buat `Pelanggan` dengan field private dan validasi yang disepakati. Nomor telepon tetap berupa teks agar awalan nol tidak hilang.
- [ ] Buat `LayananLaundry` sebagai abstract class dengan state bersama dan kontrak perhitungan yang jelas.
- [ ] Buat `LayananKiloan` sebagai turunan dan implementasikan perhitungan sesuai keputusan tim.
- [ ] Gunakan `BigDecimal` untuk berat pecahan; tentukan pembulatan secara eksplisit.
- [ ] Tolak input tidak valid pada domain, termasuk bila dipanggil tanpa GUI.
- [ ] Gunakan exception standar yang sesuai; custom exception tidak wajib.
- [ ] Tambahkan test pelanggan valid/tidak valid, tarif tidak valid, berat nol/negatif, serta berat bulat dan pecahan.

## Kriteria selesai

- [ ] Dengan tarif contoh Rp7.000/kg, 3 kg menghasilkan Rp21.000.
- [ ] Hasil berat pecahan sesuai aturan pembulatan pada TKT-002.
- [ ] Data wajib tidak dapat diubah menjadi keadaan tidak valid melalui API class.
- [ ] Semua test lulus dan model tidak mengimpor JavaFX.

## Bukti verifikasi

Belum diisi. Catat perintah test dan hasilnya; jelaskan satu contoh encapsulation dan override yang dibuat.

## Batas tiket

Belum membuat penyimpanan, daftar pesanan, GUI form, atau layanan satuan. Jangan menambahkan setter untuk setiap field secara otomatis.

Berikutnya: [TKT-004](004-item-dan-pesanan.md). Kembali ke [peta tiket](README.md).
