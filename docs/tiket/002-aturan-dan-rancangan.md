# TKT-002 — Sepakati aturan bisnis dan rancangan

- Status: REVIEW
- Penanggung jawab: Implementasi/bahan teknis Codex; review, identitas, dan pekerjaan anggota tetap tanggung jawab tim.
- Prasyarat: [TKT-001](001-validasi-workspace.md).

## Tujuan

Tentukan perilaku aplikasi sebelum menerjemahkannya menjadi class dan form.

## Hasil kerja

Catatan keputusan pada tiket ini, tabel state/behavior/responsibility untuk minimal enam class domain, dan class diagram awal dalam format yang dapat diedit tim. Tidak perlu membuat dokumen keputusan tambahan untuk setiap aturan.

## Pekerjaan

- [x] Tentukan data wajib pelanggan dan aturan ID serta nomor telepon.
- [x] Tentukan tarif contoh, minimum berat, presisi berat, dan pembulatan rupiah.
- [x] Tentukan aturan jumlah barang satuan dan isi satu pesanan.
- [x] Sepakati pembayaran: usulan awal satu pembayaran lunas tanpa cicilan/refund.
- [x] Tentukan status proses, perpindahan yang sah, dan syarat pengambilan.
- [x] Pisahkan status proses dari status pembayaran.
- [x] Tentukan perilaku input salah, pesanan kosong/tidak ditemukan, dan pembayaran berulang.
- [x] Pilih representasi uang yang tepat: `long` untuk rupiah bulat atau `BigDecimal`. Jangan memakai `double` untuk nominal uang.
- [x] Tetapkan kontrak perhitungan layanan agar satuan berat dan jumlah barang tidak ambigu.
- [x] Gunakan rancangan tujuh class domain pada peta tiket sebagai bahan diskusi, lalu tulis state, behavior, dan tanggung jawab masing-masing.
- [x] Gambar relasi dan multiplicity berdasarkan kepemilikan serta masa hidup objek, bukan agar semua jenis relasi muncul.

## Kriteria selesai

- [x] Tidak ada aturan penting yang hanya dipahami satu anggota atau tersimpan dalam percakapan lisan.
- [x] Ada contoh transaksi kiloan, satuan, dan input tidak valid beserta hasil yang diharapkan.
- [ ] Tim dapat menjelaskan alasan inheritance, association, dan composition pada rancangannya.
- [ ] Rencana minimal tiga layar dan penerapan SRP, OCP, DIP dapat dijelaskan.

## Keputusan tim

Aturan dikonfirmasi pengguna pada perencanaan implementasi: ID UUID otomatis; nama wajib; telepon String berisi 8–15 digit dengan + opsional; telepon tidak wajib unik. Kiloan Rp7.000/kg, minimum 1 kg, maksimal dua digit pecahan bermakna (nol di belakang tidak mengubah nilai). Selimut Rp20.000/pcs, jumlah bulat positif. Berat BigDecimal, uang long dalam rupiah, pembulatan HALF_UP, overflow ditolak. GUI menerima koma/titik desimal tanpa pemisah ribuan.

Pesanan memiliki satu atau beberapa item dan tidak dapat disimpan kosong. Layanan/tarif item immutable; tarif transaksi ikut disimpan. Status DITERIMA → DIPROSES → SIAP_DIAMBIL → SELESAI tanpa lompatan/mundur. Pembayaran sekali dengan nominal tepat sebesar total, boleh sebelum siap; pengambilan wajib siap dan lunas. Pembayaran tidak boleh mendahului waktu pesanan. Tidak ada cicilan/refund atau pengeditan pesanan tersimpan.

Input salah ditolak sebelum perubahan state; ID tidak ditemukan menghasilkan error; pencarian kosong menampilkan semua; pembayaran berulang ditolak. State/behavior/responsibility tujuh class dan relasi/multiplicity tersedia pada [laporan](../laporan.md) dan [class diagram editable](../diagram/class-diagram.dot). SRP memisahkan domain, UI, dan file; OCP berada pada rumus layanan; DIP memakai constructor injection PenyimpananLaundry.

Contoh: 3 kg = Rp21.000; 1,25 kg + 2 selimut = Rp48.750; berat 0,5 kg dan selimut 1,5 ditolak. Persetujuan aturan pengguna sudah tersedia; latihan penjelasan rancangan oleh seluruh anggota belum diverifikasi.

## Batas tiket

Tidak membuat semua class kosong, memilih database besar, atau menambah fitur di luar scope awal.

Berikutnya: [TKT-003](003-pelanggan-dan-layanan-kiloan.md). Kembali ke [peta tiket](README.md).
