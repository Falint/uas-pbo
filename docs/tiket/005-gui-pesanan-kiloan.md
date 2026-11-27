# TKT-005 — Sambungkan pesanan kiloan ke JavaFX

- Status: TODO
- Penanggung jawab: Belum ditentukan.
- Prasyarat: [TKT-004](004-item-dan-pesanan.md).

## Tujuan

Selesaikan satu alur dari input GUI sampai pesanan dan total tampil, sebelum menambah fitur lain.

## Target file

`src/main/java/id/ac/laundry/ui/FormPesanan.java` dan `src/main/java/id/ac/laundry/Main.java`. Pertahankan test model sebagai pemeriksaan aturan bisnis.

## Pekerjaan

- [ ] Pindahkan penyusunan layar dari `Main` ke `FormPesanan` saat form dibuat.
- [ ] Sediakan input pelanggan, layanan kiloan, berat, tombol tindakan, dan tampilan rincian/total.
- [ ] Untuk alur awal, pelanggan boleh dibuat dari input form; pemilihan pelanggan tersimpan dikerjakan pada TKT-007.
- [ ] Handler membaca input, memanggil model, lalu menampilkan hasil atau error.
- [ ] Tangani input kosong, kegagalan parsing, dan exception validasi yang relevan.
- [ ] Periksa satu pesanan valid, berat nol/negatif, input bukan angka, dan perbaikan input setelah error.
- [ ] Gunakan label input yang jelas, layout yang tetap dapat dipakai saat resize, dan navigasi Tab yang masuk akal.

## Kriteria selesai

- [ ] Pesanan kiloan dapat dibuat melalui GUI dan total sama dengan hasil pada test model.
- [ ] Tidak ada rumus biaya di event handler atau `Main`.
- [ ] Input gagal tidak membuat pesanan setengah valid atau menampilkan pesan sukses.
- [ ] `Main` tetap menjadi entry point; tidak perlu membuat `main` kedua untuk form.

## Bukti verifikasi

Belum diisi. Catat hasil test model dan langkah demo manual beserta hasil/error yang tampil.

## Batas tiket

Tidak membuat tiga layar sekaligus, FXML, framework navigasi, atau TUI. Penyimpanan setelah restart belum menjadi kriteria tiket ini.

Berikutnya: [TKT-006](006-layanan-satuan-dan-polymorphism.md). Kembali ke [peta tiket](README.md).
