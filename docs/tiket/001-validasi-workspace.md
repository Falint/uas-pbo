# TKT-001 — Validasi workspace setiap anggota

- Status: TODO
- Penanggung jawab: Belum ditentukan; setiap anggota melakukan verifikasi sendiri.
- Prasyarat: Tidak ada.

## Tujuan

Pastikan setiap anggota dapat menjalankan scaffold JavaFX dan test menggunakan konfigurasi proyek yang sama.

## File yang diperiksa

`README.md`, `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`, `src/main/java/id/ac/laundry/Main.java`, dan `src/test/java/id/ac/laundry/WorkspaceTest.java`.

## Pekerjaan

- [ ] Ikuti README dan pilih JDK 21 sesuai OS serta arsitektur komputer.
- [ ] Periksa versi Java, javac, dan JDK yang dipakai Maven Wrapper.
- [ ] Jalankan `test` menggunakan wrapper sesuai OS.
- [ ] Jalankan `javafx:run`, periksa jendela, lalu tutup aplikasi.
- [ ] Jelaskan peran `Main`, Maven, JavaFX, JUnit, dan wrapper dengan kalimat sendiri.
- [ ] Catat hasil tiap anggota. Jika gagal, sertakan error asli dan penyebab yang ditemukan.

## Kriteria selesai

- [ ] Semua anggota dapat menjalankan test dan membuka/menutup jendela awal.
- [ ] Tidak ada path JDK/SDK milik satu anggota yang ditanam di source atau `pom.xml`.
- [ ] Tim memahami bahwa `WorkspaceTest` hanya memeriksa ketersediaan dependency, bukan fungsi laundry atau rendering GUI.

## Bukti verifikasi

Belum diisi. Catat nama anggota, OS/arsitektur, versi JDK, perintah yang dijalankan, dan hasilnya. Jangan mencatat OS yang belum benar-benar dicoba sebagai lulus.

## Batas tiket

Tidak membuat fitur domain, TUI, atau mengubah versi dependency tanpa masalah kompatibilitas yang terbukti.

Berikutnya: [TKT-002](002-aturan-dan-rancangan.md). Kembali ke [peta tiket](README.md).
