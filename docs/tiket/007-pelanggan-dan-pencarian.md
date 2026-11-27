# TKT-007 — Kelola dan cari pelanggan

- Status: TODO
- Penanggung jawab: Belum ditentukan.
- Prasyarat: [TKT-006](006-layanan-satuan-dan-polymorphism.md).

## Tujuan

Pelanggan yang ditambahkan dapat dicari dan dipilih saat membuat pesanan dalam sesi aplikasi yang sama.

## Target file

`ui/FormPelanggan.java`, `ui/FormPesanan.java`, `Main.java`, dan `service/PengelolaLaundry.java`. Tambahkan `service/PengelolaLaundryTest.java` pada direktori test untuk perilaku daftar/pencarian.

## Pekerjaan

- [ ] Buat satu pengelola bersama untuk mengoordinasikan daftar pelanggan dan pesanan dengan collection.
- [ ] Buat layar daftar/tambah pelanggan menggunakan validasi domain yang sudah ada.
- [ ] Sediakan pencarian nama atau nomor telepon dan tentukan perilaku pencarian kosong.
- [ ] Pilih pelanggan yang sama saat membuat pesanan; jangan membuat salinan pelanggan berbeda pada setiap layar.
- [ ] Siapkan objek pengelola satu kali dari `Main` dan berikan ke layar yang membutuhkan.
- [ ] Tangani daftar kosong, hasil tidak ditemukan, dan ID duplikat.
- [ ] Buat test penambahan, pencarian, hasil kosong, dan pencegahan ID duplikat.

## Kriteria selesai

- [ ] Pelanggan baru langsung tersedia pada form pesanan tanpa restart.
- [ ] Layar menggunakan sumber data bersama; data tidak disimpan dalam variabel static global pada form.
- [ ] Aturan pelanggan tidak diduplikasi ke service atau handler.
- [ ] Test lulus dan dua layar sudah dapat digunakan bergantian.

## Bukti verifikasi

Belum diisi. Catat skenario tambah pelanggan, cari pelanggan, pilih pelanggan, lalu buat pesanan.

## Batas tiket

Belum membuat persistensi. Hapus pelanggan, login, dan CRUD lengkap bukan kebutuhan otomatis tiket ini.

Berikutnya: [TKT-008](008-status-dan-pembayaran.md). Kembali ke [peta tiket](README.md).
