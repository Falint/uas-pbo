# TKT-008 — Terapkan status pesanan dan pembayaran

- Status: DONE
- Penanggung jawab: Implementasi/bahan teknis Codex; review, identitas, dan pekerjaan anggota tetap tanggung jawab tim.
- Prasyarat: [TKT-007](007-pelanggan-dan-pencarian.md).

## Tujuan

Pesanan hanya berpindah status dan menerima pembayaran sesuai aturan bisnis yang disepakati.

## Target file

`model/StatusPesanan.java`, `model/Pembayaran.java`, `model/PesananLaundry.java`, dan koordinasi terkait pada `service/PengelolaLaundry.java`. Perbarui `PesananLaundryTest.java` dan tambahkan `PembayaranTest.java` pada direktori test.

## Pekerjaan

- [x] Representasikan status proses dengan enum; enum ini tidak menggantikan kebutuhan minimal enam class domain.
- [x] Sediakan method tindakan yang menjaga perpindahan sah, bukan setter status bebas.
- [x] Buat pembayaran sederhana sesuai aturan TKT-002 dan kaitkan dengan pesanan.
- [x] Pisahkan informasi pembayaran dari proses pencucian.
- [x] Cegah pembayaran berulang, nominal tidak valid, dan pengambilan yang melanggar aturan.
- [x] Bila tindakan gagal, pertahankan status, total, dan catatan pembayaran sebelumnya.
- [x] Tambahkan test transisi sah/tidak sah, nominal salah, pembayaran berulang, dan penyelesaian pesanan.

## Kriteria selesai

- [x] Alur diterima sampai selesai dapat dijalankan melalui API domain sesuai keputusan tim.
- [x] Input atau tindakan tidak sah ditolak dengan error yang dapat ditampilkan GUI.
- [x] Setiap kegagalan yang diuji tidak meninggalkan objek dalam keadaan setengah berubah.
- [x] Semua test model dan service yang relevan lulus.

## Bukti verifikasi

PesananLaundryTest dan PengelolaLaundryTest menguji urutan sah, lompatan status, pelunasan di awal, nominal kurang/lebih/nol, pembayaran berulang, pengambilan belum lunas, dan state lama setelah gagal. GUI menyelesaikan pesanan hanya setelah siap dan lunas.

Lihat [catatan verifikasi](../verifikasi.md) untuk hasil dan batas pemeriksaan.

## Batas tiket

Integrasi tombol status/pembayaran ke layar daftar dikerjakan pada TKT-010. Tidak membuat cicilan, refund, payment gateway, atau framework state machine.

Berikutnya: [TKT-009](009-penyimpanan-lokal.md). Kembali ke [peta tiket](README.md).
