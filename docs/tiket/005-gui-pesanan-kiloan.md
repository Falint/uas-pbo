# TKT-005 — Sambungkan pesanan kiloan ke JavaFX

- Status: REVIEW
- Penanggung jawab: Implementasi/bahan teknis Codex; review, identitas, dan pekerjaan anggota tetap tanggung jawab tim.
- Prasyarat: [TKT-004](004-item-dan-pesanan.md).

## Tujuan

Selesaikan satu alur dari input GUI sampai pesanan dan total tampil, sebelum menambah fitur lain.

## Target file

`src/main/java/id/ac/laundry/ui/FormPesanan.java` dan `src/main/java/id/ac/laundry/Main.java`. Pertahankan test model sebagai pemeriksaan aturan bisnis.

## Pekerjaan

- [x] Pindahkan penyusunan layar dari `Main` ke `FormPesanan` saat form dibuat.
- [x] Sediakan input pelanggan, layanan kiloan, berat, tombol tindakan, dan tampilan rincian/total.
- [x] Untuk alur awal, pelanggan boleh dibuat dari input form; pemilihan pelanggan tersimpan dikerjakan pada TKT-007.
- [x] Handler membaca input, memanggil model, lalu menampilkan hasil atau error.
- [x] Tangani input kosong, kegagalan parsing, dan exception validasi yang relevan.
- [x] Periksa satu pesanan valid, berat nol/negatif, input bukan angka, dan perbaikan input setelah error.
- [ ] Gunakan label input yang jelas, layout yang tetap dapat dipakai saat resize, dan navigasi Tab yang masuk akal.

## Kriteria selesai

- [x] Pesanan kiloan dapat dibuat melalui GUI dan total sama dengan hasil pada test model.
- [x] Tidak ada rumus biaya di event handler atau `Main`.
- [x] Input gagal tidak membuat pesanan setengah valid atau menampilkan pesan sukses.
- [x] `Main` tetap menjadi entry point; tidak perlu membuat `main` kedua untuk form.

## Bukti verifikasi

LaundryGuiSmokeTest membuat pesanan melalui control JavaFX, menolak berat 0,5 kg, menerima 1,25 kg, dan menampilkan total sesuai model. Parsing format salah diuji melalui InputJumlahTest. Screenshot ada pada ../gambar/pesanan-baru.png. Pemeriksaan Tab manual oleh anggota belum dicatat.

Lihat [catatan verifikasi](../verifikasi.md) untuk hasil dan batas pemeriksaan.

## Batas tiket

Tidak membuat tiga layar sekaligus, FXML, framework navigasi, atau TUI. Penyimpanan setelah restart belum menjadi kriteria tiket ini.

Berikutnya: [TKT-006](006-layanan-satuan-dan-polymorphism.md). Kembali ke [peta tiket](README.md).
