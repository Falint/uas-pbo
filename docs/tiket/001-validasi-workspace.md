# TKT-001 — Validasi workspace setiap anggota

- Status: REVIEW
- Penanggung jawab: Implementasi/bahan teknis Codex; review, identitas, dan pekerjaan anggota tetap tanggung jawab tim.
- Prasyarat: Tidak ada.

## Tujuan

Pastikan setiap anggota dapat menjalankan scaffold JavaFX dan test menggunakan konfigurasi proyek yang sama.

## File yang diperiksa

`README.md`, `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`, `src/main/java/id/ac/laundry/Main.java`, dan `src/test/java/id/ac/laundry/WorkspaceTest.java`.

## Pekerjaan

- [x] Ikuti README dan pilih JDK 21 sesuai OS serta arsitektur komputer.
- [x] Periksa versi Java, javac, dan JDK yang dipakai Maven Wrapper.
- [x] Jalankan `test` menggunakan wrapper sesuai OS.
- [ ] Jalankan `javafx:run`, periksa jendela, lalu tutup aplikasi.
- [ ] Jelaskan peran `Main`, Maven, JavaFX, JUnit, dan wrapper dengan kalimat sendiri.
- [ ] Catat hasil tiap anggota. Jika gagal, sertakan error asli dan penyebab yang ditemukan.

## Kriteria selesai

- [ ] Semua anggota dapat menjalankan test dan membuka/menutup jendela awal.
- [x] Tidak ada path JDK/SDK milik satu anggota yang ditanam di source atau `pom.xml`.
- [ ] Tim memahami bahwa `WorkspaceTest` hanya memeriksa ketersediaan dependency, bukan fungsi laundry atau rendering GUI.

## Bukti verifikasi

Verifikasi teknis pada Linux x64, OpenJDK 21.0.13.1: build, unit test, startup Main, dan alur GUI otomatis lulus. Belum mewakili verifikasi setiap anggota. Peran komponen dijelaskan pada README/laporan; pemahaman anggota belum dikonfirmasi.

Lihat [catatan verifikasi](../verifikasi.md) untuk hasil dan batas pemeriksaan.

## Batas tiket

Tidak membuat fitur domain, TUI, atau mengubah versi dependency tanpa masalah kompatibilitas yang terbukti.

Berikutnya: [TKT-002](002-aturan-dan-rancangan.md). Kembali ke [peta tiket](README.md).
