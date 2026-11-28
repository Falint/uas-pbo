# TKT-003 — Buat pelanggan dan layanan kiloan

- Status: DONE
- Penanggung jawab: Implementasi/bahan teknis Codex; review, identitas, dan pekerjaan anggota tetap tanggung jawab tim.
- Prasyarat: [TKT-002](002-aturan-dan-rancangan.md).

## Tujuan

Representasikan pelanggan dan hitung biaya layanan kiloan tanpa GUI.

## Target file

Di `src/main/java/id/ac/laundry/model/`: `Pelanggan.java`, `LayananLaundry.java`, dan `LayananKiloan.java`. Di package test yang sama: `PelangganTest.java` dan `LayananKiloanTest.java`.

## Pekerjaan

- [x] Buat `Pelanggan` dengan field private dan validasi yang disepakati. Nomor telepon tetap berupa teks agar awalan nol tidak hilang.
- [x] Buat `LayananLaundry` sebagai abstract class dengan state bersama dan kontrak perhitungan yang jelas.
- [x] Buat `LayananKiloan` sebagai turunan dan implementasikan perhitungan sesuai keputusan tim.
- [x] Gunakan `BigDecimal` untuk berat pecahan; tentukan pembulatan secara eksplisit.
- [x] Tolak input tidak valid pada domain, termasuk bila dipanggil tanpa GUI.
- [x] Gunakan exception standar yang sesuai; custom exception tidak wajib.
- [x] Tambahkan test pelanggan valid/tidak valid, tarif tidak valid, berat nol/negatif, serta berat bulat dan pecahan.

## Kriteria selesai

- [x] Dengan tarif contoh Rp7.000/kg, 3 kg menghasilkan Rp21.000.
- [x] Hasil berat pecahan sesuai aturan pembulatan pada TKT-002.
- [x] Data wajib tidak dapat diubah menjadi keadaan tidak valid melalui API class.
- [x] Semua test lulus dan model tidak mengimpor JavaFX.

## Bukti verifikasi

PelangganTest dan LayananKiloanTest lulus. Contoh: 3 kg × Rp7.000 = Rp21.000; 1,25 kg = Rp8.750; Rp7.001 × 1,5 kg dibulatkan menjadi Rp10.502. Field private final dan constructor tervalidasi menunjukkan encapsulation. Override dipanggil melalui LayananLaundry.

Lihat [catatan verifikasi](../verifikasi.md) untuk hasil dan batas pemeriksaan.

## Batas tiket

Belum membuat penyimpanan, daftar pesanan, GUI form, atau layanan satuan. Jangan menambahkan setter untuk setiap field secara otomatis.

Berikutnya: [TKT-004](004-item-dan-pesanan.md). Kembali ke [peta tiket](README.md).
