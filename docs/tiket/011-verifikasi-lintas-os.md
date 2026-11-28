# TKT-011 — Verifikasi build, alur, dan komputer tim

- Status: REVIEW
- Penanggung jawab: Implementasi/bahan teknis Codex; review, identitas, dan pekerjaan anggota tetap tanggung jawab tim.
- Prasyarat: [TKT-010](010-tiga-layar-dan-integrasi.md).

## Tujuan

Pastikan source dapat dijalankan dari petunjuk dan catat bukti pengujian sebelum memfinalisasi laporan.

## File yang diperiksa

Source dan test terkait hasil pemeriksaan, `README.md`, `pom.xml`, wrapper, dan paket source yang akan dibagikan. Perbaiki hanya masalah yang ditemukan.

## Pekerjaan

- [ ] Jalankan `clean verify` melalui wrapper di komputer tim.
- [ ] Buka GUI dan ulangi alur utama pada OS yang akan dipakai untuk demonstrasi.
- [x] Untuk klaim Windows/macOS/Linux, lakukan percobaan pada OS tersebut atau tulis bahwa OS itu belum diuji.
- [x] Periksa input tidak valid, pencarian kosong, tindakan status/pembayaran berulang, serta kegagalan penyimpanan yang relevan.
- [x] Salin source ke folder baru, sertakan `.mvn`, dan jalankan hanya berdasarkan README.
- [x] Pastikan tidak ada dependency pada path pengguna tertentu, data pribadi, atau file IDE lokal.
- [x] Catat masalah, perbaikan, dan hasil pengujian ulang yang relevan.

## Kriteria selesai

- [x] Build dan seluruh test lulus pada lingkungan yang dicatat.
- [x] Alur demo berhasil dan tidak ada masalah kritis yang dibiarkan tanpa penjelasan.
- [x] README sesuai langkah nyata, termasuk JDK, perintah tiap OS, dan batas distribusi JAR.
- [x] Tidak ada klaim bahwa konfigurasi lintas OS berarti sudah diuji pada seluruh OS.

## Bukti verifikasi

Isi tabel ini; tambah baris untuk komputer lain sesuai kebutuhan.

| Anggota / komputer | OS dan arsitektur | JDK | Build/test | GUI dan restart | Masalah / batas |
| --- | --- | --- | --- | --- | --- |
| Lingkungan verifikasi Codex | Linux x64 | OpenJDK 21.0.13.1 | Build berhasil; 64 test termasuk GUI lulus | Startup, alur penuh, gagal tulis, dan restart lulus otomatis | Tab manual dan komputer anggota masih menunggu |
| Anggota pengguna Windows | Windows, arsitektur belum dicatat | Belum diperiksa | Belum dijalankan | Belum dijalankan | Jangan dianggap lulus |
| Anggota pengguna macOS | macOS, arsitektur belum dicatat | Belum diperiksa | Belum dijalankan | Belum dijalankan | Jangan dianggap lulus |

## Batas tiket

Tidak membuat installer, CI lintas OS, atau menaikkan dependency tanpa kebutuhan yang ditemukan. Jika OS tertentu belum dapat diuji, catat batasnya dan jangan menandainya lulus.

Berikutnya: [TKT-012](012-laporan-dan-diagram.md). Kembali ke [peta tiket](README.md).
