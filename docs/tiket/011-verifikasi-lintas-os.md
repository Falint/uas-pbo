# TKT-011 — Verifikasi build, alur, dan komputer tim

- Status: TODO
- Penanggung jawab: Belum ditentukan; semua anggota ikut memeriksa.
- Prasyarat: [TKT-010](010-tiga-layar-dan-integrasi.md).

## Tujuan

Pastikan source dapat dijalankan dari petunjuk dan catat bukti pengujian sebelum memfinalisasi laporan.

## File yang diperiksa

Source dan test terkait hasil pemeriksaan, `README.md`, `pom.xml`, wrapper, dan paket source yang akan dibagikan. Perbaiki hanya masalah yang ditemukan.

## Pekerjaan

- [ ] Jalankan `clean verify` melalui wrapper di komputer tim.
- [ ] Buka GUI dan ulangi alur utama pada OS yang akan dipakai untuk demonstrasi.
- [ ] Untuk klaim Windows/macOS/Linux, lakukan percobaan pada OS tersebut atau tulis bahwa OS itu belum diuji.
- [ ] Periksa input tidak valid, pencarian kosong, tindakan status/pembayaran berulang, serta kegagalan penyimpanan yang relevan.
- [ ] Salin source ke folder baru, sertakan `.mvn`, dan jalankan hanya berdasarkan README.
- [ ] Pastikan tidak ada dependency pada path pengguna tertentu, data pribadi, atau file IDE lokal.
- [ ] Catat masalah, perbaikan, dan hasil pengujian ulang yang relevan.

## Kriteria selesai

- [ ] Build dan seluruh test lulus pada lingkungan yang dicatat.
- [ ] Alur demo berhasil dan tidak ada masalah kritis yang dibiarkan tanpa penjelasan.
- [ ] README sesuai langkah nyata, termasuk JDK, perintah tiap OS, dan batas distribusi JAR.
- [ ] Tidak ada klaim bahwa konfigurasi lintas OS berarti sudah diuji pada seluruh OS.

## Bukti verifikasi

Isi tabel ini; tambah baris untuk komputer lain sesuai kebutuhan.

| Anggota / komputer | OS dan arsitektur | JDK | Build/test | GUI dan restart | Masalah / batas |
| --- | --- | --- | --- | --- | --- |
| Belum diisi | Belum diperiksa | Belum diperiksa | Belum dijalankan | Belum dijalankan | Belum diisi |

## Batas tiket

Tidak membuat installer, CI lintas OS, atau menaikkan dependency tanpa kebutuhan yang ditemukan. Jika OS tertentu belum dapat diuji, catat batasnya dan jangan menandainya lulus.

Berikutnya: [TKT-012](012-laporan-dan-diagram.md). Kembali ke [peta tiket](README.md).
