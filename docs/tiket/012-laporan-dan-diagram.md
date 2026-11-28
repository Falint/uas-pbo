# TKT-012 — Finalisasi laporan dan class diagram

- Status: REVIEW
- Penanggung jawab: Implementasi/bahan teknis Codex; review, identitas, dan pekerjaan anggota tetap tanggung jawab tim.
- Prasyarat finalisasi: [TKT-011](011-verifikasi-lintas-os.md). Kerangka dan catatan boleh dimulai sejak TKT-002.

## Tujuan

Laporan menjelaskan implementasi yang benar-benar ada dan bukti pemenuhan rubrik, bukan sekadar definisi teori.

## Hasil kerja

Laporan dalam format pengumpulan yang diminta dosen, source diagram yang dapat diedit, dan diagram yang dimasukkan ke laporan. Nama file dapat ditentukan tim; gunakan satu versi final yang jelas.

## Pekerjaan

- [x] Jelaskan kebutuhan, scope, alur pengguna, dan aturan bisnis final.
- [x] Cantumkan minimal enam class domain beserta state, behavior, dan responsibility.
- [x] Cocokkan class diagram dengan kode: visibility, inheritance, interface, multiplicity, dan relasi objek.
- [x] Jelaskan encapsulation, inheritance, abstract class, serta polymorphism dengan class/method nyata dan alur eksekusinya.
- [x] Jelaskan interface, collection, serta exception handling pada input dan proses utama.
- [x] Tunjukkan SRP, OCP, dan DIP menggunakan potongan kode serta alasan pembagian tanggung jawab.
- [x] Jelaskan event handling GUI dan alasan rumus/akses file berada di luar handler.
- [x] Cantumkan hasil test dan pengujian manual yang benar-benar dijalankan, termasuk keterbatasan OS.
- [ ] Jelaskan pembagian tugas anggota dan pastikan semua memahami bagian lainnya.
- [x] Periksa konsistensi nama class, screenshot, tabel, dan diagram setelah perbaikan akhir.

## Kriteria selesai

- [x] Laporan memiliki narasi penjelasan source code dan tidak hanya berisi screenshot.
- [x] Semua bukti mengacu ke kode akhir; tidak ada class atau fitur rekaan.
- [x] Setiap prinsip SOLID memiliki contoh dan alasan yang dapat dipertahankan saat ditanya.
- [ ] Semua anggota sudah membaca dan dapat menjelaskan keseluruhan laporan.

## Bukti peninjauan

Draft lengkap: ../laporan.md; diagram editable ../diagram/class-diagram.dot dan hasil ../diagram/class-diagram.svg. Narasi mengacu ke method/class akhir, screenshot GUI sintetis, SRP/OCP/DIP, dan hasil uji. Identitas/pembagian tugas nyata, format akhir dosen, serta peninjauan semua anggota masih menunggu.

Lihat [catatan verifikasi](../verifikasi.md) untuk hasil dan batas pemeriksaan.

## Batas tiket

Tidak mengubah desain hanya agar diagram terlihat rumit. Jika format laporan belum ditentukan dosen, catat asumsi format tim.

Berikutnya: [TKT-013](013-presentasi-dan-pengumpulan.md). Kembali ke [peta tiket](README.md).
