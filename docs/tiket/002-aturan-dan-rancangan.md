# TKT-002 — Sepakati aturan bisnis dan rancangan

- Status: ON GOING
- Penanggung jawab: Farrel Gerardo Purba; keputusan disepakati seluruh anggota.
- Prasyarat: [TKT-001](001-validasi-workspace.md).

## Tujuan

Tentukan perilaku aplikasi sebelum menerjemahkannya menjadi class dan form.

## Hasil kerja

Catatan keputusan pada tiket ini, tabel state/behavior/responsibility untuk minimal enam class domain, dan class diagram awal dalam format yang dapat diedit tim. Tidak perlu membuat dokumen keputusan tambahan untuk setiap aturan.

## Pekerjaan

- [ ] Tentukan data wajib pelanggan dan aturan ID serta nomor telepon.
- [ ] Tentukan tarif contoh, minimum berat, presisi berat, dan pembulatan rupiah.
- [ ] Tentukan aturan jumlah barang satuan dan isi satu pesanan.
- [ ] Sepakati pembayaran: usulan awal satu pembayaran lunas tanpa cicilan/refund.
- [ ] Tentukan status proses, perpindahan yang sah, dan syarat pengambilan.
- [ ] Pisahkan status proses dari status pembayaran.
- [ ] Tentukan perilaku input salah, pesanan kosong/tidak ditemukan, dan pembayaran berulang.
- [ ] Pilih representasi uang yang tepat: `long` untuk rupiah bulat atau `BigDecimal`. Jangan memakai `double` untuk nominal uang.
- [ ] Tetapkan kontrak perhitungan layanan agar satuan berat dan jumlah barang tidak ambigu.
- [ ] Gunakan rancangan tujuh class domain pada peta tiket sebagai bahan diskusi, lalu tulis state, behavior, dan tanggung jawab masing-masing.
- [ ] Gambar relasi dan multiplicity berdasarkan kepemilikan serta masa hidup objek, bukan agar semua jenis relasi muncul.

## Kriteria selesai

- [ ] Tidak ada aturan penting yang hanya dipahami satu anggota atau tersimpan dalam percakapan lisan.
- [ ] Ada contoh transaksi kiloan, satuan, dan input tidak valid beserta hasil yang diharapkan.
- [ ] Tim dapat menjelaskan alasan inheritance, association, dan composition pada rancangannya.
- [ ] Rencana minimal tiga layar dan penerapan SRP, OCP, DIP dapat dijelaskan.

## Keputusan tim

Belum diisi. Tulis keputusan final dan contoh nominal di sini sebelum TKT-003 dimulai.

## Batas tiket

Tidak membuat semua class kosong, memilih database besar, atau menambah fitur di luar scope awal.

Berikutnya: [TKT-003](003-pelanggan-dan-layanan-kiloan.md). Kembali ke [peta tiket](README.md).
