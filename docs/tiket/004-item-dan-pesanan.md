# TKT-004 — Buat rincian dan total pesanan

- Status: DONE
- Penanggung jawab: Implementasi/bahan teknis Codex; review, identitas, dan pekerjaan anggota tetap tanggung jawab tim.
- Prasyarat: [TKT-003](003-pelanggan-dan-layanan-kiloan.md).

## Tujuan

Satu pelanggan dapat memiliki pesanan dengan rincian layanan dan total yang benar.

## Target file

Di package `model`: `ItemPesanan.java` dan `PesananLaundry.java`. Di package test yang sama: `ItemPesananTest.java` dan `PesananLaundryTest.java`. Ubah class sebelumnya hanya jika kontrak yang dipakai memang perlu disesuaikan.

## Pekerjaan

- [x] Hubungkan pesanan dengan pelanggan dan kumpulan item.
- [x] Simpan item dalam collection dinamis, misalnya `ArrayList`.
- [x] Hitung subtotal melalui kontrak layanan; total pesanan menjumlahkan subtotal.
- [x] Jaga aturan pesanan kosong dan waktu penetapan harga sesuai TKT-002.
- [x] Cegah pemanggil mengubah collection internal tanpa melewati aturan pesanan.
- [x] Jaga nominal dari nilai negatif dan overflow; jangan membiarkan total berubah menjadi angka yang salah.
- [x] Tambahkan test satu item, beberapa item, item tidak valid, pesanan kosong sesuai aturan, dan perlindungan collection internal.

## Kriteria selesai

- [x] Total beberapa item sama dengan penjumlahan subtotalnya.
- [x] `Main` dan GUI tidak dibutuhkan untuk memeriksa pesanan.
- [x] Pelanggan tetap dapat ada tanpa pesanan; item memiliki kepemilikan yang konsisten dengan diagram.
- [x] Semua test lulus tanpa perhitungan yang disalin ke test sebagai pengganti hasil yang sudah diketahui.

## Bukti verifikasi

ItemPesananTest dan PesananLaundryTest lulus: 3 kg + 2 selimut menghasilkan Rp61.000; overflow ditolak; perubahan daftar masukan dan clear() pada daftar keluaran tidak dapat mengubah item pesanan. Pelanggan yang sama tetap dirujuk.

Lihat [catatan verifikasi](../verifikasi.md) untuk hasil dan batas pemeriksaan.

## Batas tiket

Belum membuat status operasional, pembayaran, atau persistensi. Jangan menambah service hanya untuk meneruskan setiap method model.

Berikutnya: [TKT-005](005-gui-pesanan-kiloan.md). Kembali ke [peta tiket](README.md).
