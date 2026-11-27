# TKT-004 — Buat rincian dan total pesanan

- Status: TODO
- Penanggung jawab: Belum ditentukan.
- Prasyarat: [TKT-003](003-pelanggan-dan-layanan-kiloan.md).

## Tujuan

Satu pelanggan dapat memiliki pesanan dengan rincian layanan dan total yang benar.

## Target file

Di package `model`: `ItemPesanan.java` dan `PesananLaundry.java`. Di package test yang sama: `ItemPesananTest.java` dan `PesananLaundryTest.java`. Ubah class sebelumnya hanya jika kontrak yang dipakai memang perlu disesuaikan.

## Pekerjaan

- [ ] Hubungkan pesanan dengan pelanggan dan kumpulan item.
- [ ] Simpan item dalam collection dinamis, misalnya `ArrayList`.
- [ ] Hitung subtotal melalui kontrak layanan; total pesanan menjumlahkan subtotal.
- [ ] Jaga aturan pesanan kosong dan waktu penetapan harga sesuai TKT-002.
- [ ] Cegah pemanggil mengubah collection internal tanpa melewati aturan pesanan.
- [ ] Jaga nominal dari nilai negatif dan overflow; jangan membiarkan total berubah menjadi angka yang salah.
- [ ] Tambahkan test satu item, beberapa item, item tidak valid, pesanan kosong sesuai aturan, dan perlindungan collection internal.

## Kriteria selesai

- [ ] Total beberapa item sama dengan penjumlahan subtotalnya.
- [ ] `Main` dan GUI tidak dibutuhkan untuk memeriksa pesanan.
- [ ] Pelanggan tetap dapat ada tanpa pesanan; item memiliki kepemilikan yang konsisten dengan diagram.
- [ ] Semua test lulus tanpa perhitungan yang disalin ke test sebagai pengganti hasil yang sudah diketahui.

## Bukti verifikasi

Belum diisi. Sertakan contoh input dan hasil yang diharapkan untuk satu pesanan berisi beberapa item.

## Batas tiket

Belum membuat status operasional, pembayaran, atau persistensi. Jangan menambah service hanya untuk meneruskan setiap method model.

Berikutnya: [TKT-005](005-gui-pesanan-kiloan.md). Kembali ke [peta tiket](README.md).
