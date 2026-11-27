# TKT-008 — Terapkan status pesanan dan pembayaran

- Status: TODO
- Penanggung jawab: Belum ditentukan.
- Prasyarat: [TKT-007](007-pelanggan-dan-pencarian.md).

## Tujuan

Pesanan hanya berpindah status dan menerima pembayaran sesuai aturan bisnis yang disepakati.

## Target file

`model/StatusPesanan.java`, `model/Pembayaran.java`, `model/PesananLaundry.java`, dan koordinasi terkait pada `service/PengelolaLaundry.java`. Perbarui `PesananLaundryTest.java` dan tambahkan `PembayaranTest.java` pada direktori test.

## Pekerjaan

- [ ] Representasikan status proses dengan enum; enum ini tidak menggantikan kebutuhan minimal enam class domain.
- [ ] Sediakan method tindakan yang menjaga perpindahan sah, bukan setter status bebas.
- [ ] Buat pembayaran sederhana sesuai aturan TKT-002 dan kaitkan dengan pesanan.
- [ ] Pisahkan informasi pembayaran dari proses pencucian.
- [ ] Cegah pembayaran berulang, nominal tidak valid, dan pengambilan yang melanggar aturan.
- [ ] Bila tindakan gagal, pertahankan status, total, dan catatan pembayaran sebelumnya.
- [ ] Tambahkan test transisi sah/tidak sah, nominal salah, pembayaran berulang, dan penyelesaian pesanan.

## Kriteria selesai

- [ ] Alur diterima sampai selesai dapat dijalankan melalui API domain sesuai keputusan tim.
- [ ] Input atau tindakan tidak sah ditolak dengan error yang dapat ditampilkan GUI.
- [ ] Setiap kegagalan yang diuji tidak meninggalkan objek dalam keadaan setengah berubah.
- [ ] Semua test model dan service yang relevan lulus.

## Bukti verifikasi

Belum diisi. Catat aturan transisi dan pembayaran yang diuji, termasuk contoh penolakan dan state setelah gagal.

## Batas tiket

Integrasi tombol status/pembayaran ke layar daftar dikerjakan pada TKT-010. Tidak membuat cicilan, refund, payment gateway, atau framework state machine.

Berikutnya: [TKT-009](009-penyimpanan-lokal.md). Kembali ke [peta tiket](README.md).
