# TKT-007 — Kelola dan cari pelanggan

- Status: DONE
- Penanggung jawab: Implementasi/bahan teknis Codex; review, identitas, dan pekerjaan anggota tetap tanggung jawab tim.
- Prasyarat: [TKT-006](006-layanan-satuan-dan-polymorphism.md).

## Tujuan

Pelanggan yang ditambahkan dapat dicari dan dipilih saat membuat pesanan dalam sesi aplikasi yang sama.

## Target file

`ui/FormPelanggan.java`, `ui/FormPesanan.java`, `Main.java`, dan `service/PengelolaLaundry.java`. Tambahkan `service/PengelolaLaundryTest.java` pada direktori test untuk perilaku daftar/pencarian.

## Pekerjaan

- [x] Buat satu pengelola bersama untuk mengoordinasikan daftar pelanggan dan pesanan dengan collection.
- [x] Buat layar daftar/tambah pelanggan menggunakan validasi domain yang sudah ada.
- [x] Sediakan pencarian nama atau nomor telepon dan tentukan perilaku pencarian kosong.
- [x] Pilih pelanggan yang sama saat membuat pesanan; jangan membuat salinan pelanggan berbeda pada setiap layar.
- [x] Siapkan objek pengelola satu kali dari `Main` dan berikan ke layar yang membutuhkan.
- [x] Tangani daftar kosong, hasil tidak ditemukan, dan ID duplikat.
- [x] Buat test penambahan, pencarian, hasil kosong, dan pencegahan ID duplikat.

## Kriteria selesai

- [x] Pelanggan baru langsung tersedia pada form pesanan tanpa restart.
- [x] Layar menggunakan sumber data bersama; data tidak disimpan dalam variabel static global pada form.
- [x] Aturan pelanggan tidak diduplikasi ke service atau handler.
- [x] Test lulus dan dua layar sudah dapat digunakan bergantian.

## Bukti verifikasi

PengelolaLaundryTest menguji tambah, pencarian case-insensitive/nama/telepon, query kosong, hasil kosong, collection read-only, serta ID duplikat saat muat. GUI menambahkan satu pelanggan walaupun tombol submit dipicu dua kali, kemudian memilih pelanggan yang sama untuk pesanan.

Lihat [catatan verifikasi](../verifikasi.md) untuk hasil dan batas pemeriksaan.

## Batas tiket

Belum membuat persistensi. Hapus pelanggan, login, dan CRUD lengkap bukan kebutuhan otomatis tiket ini.

Berikutnya: [TKT-008](008-status-dan-pembayaran.md). Kembali ke [peta tiket](README.md).
