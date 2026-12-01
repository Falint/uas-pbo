# Fase dan Tahapan Baru Proyek Manajemen Laundry (Tim 3 Anggota)

Dokumen ini menetapkan **5 Fase dan 15 Tahapan berurutan** untuk membangun sistem **Manajemen Laundry** berbasis **Java 21 + JavaFX + JUnit 5**, disusun berdasarkan **urutan ketergantungan kode** (*dependency-first*) dan **kesesuaian ketentuan UAS (CPMK, Sub-CPMK 1–8, dan bobot penilaian)**.

> [!NOTE]
> **Kebijakan Referensi Tiket:** Seluruh file dan nomor tiket lama (`TKT-001` s.d. `TKT-013` pada [docs/tiket/README.md](tiket/README.md)) **tidak diubah**. Dokumen ini hanya menyusun ulang urutan eksekusi yang sinkron dengan [panduan-alur-dan-urutan-membuat.md](file:///c:/Users/farrel/Downloads/panduan-alur-dan-urutan-membuat.md) sekaligus memetakannya ke rubrik UAS agar tim tidak perlu membongkar-pasang class yang sama berulang kali.

---

## 1. Pemetaan Ketentuan UAS (CPMK, Sub-CPMK, & Bobot)

### A. Pemetaan CPMK
Sesuai lembar soal UAS, terdapat dua kelompok CPMK pada header soal:
- **CPMK-1001 (Desain solusi):** Terpenuhi pada **Fase 1** & **Fase 3** (perancangan domain, relasi class, arsitektur interface & SOLID).
- **CPMK-1002 (Implementasi solusi):** Terpenuhi pada **Fase 2**, **Fase 3**, & **Fase 4** (implementasi OOP, koleksi dinamis, exception, penyimpanan lokal, dan GUI JavaFX desktop).
- **CPMK-1003 (Evaluasi solusi):** Terpenuhi pada **Fase 5** (pengujian unit/integrasi lintas komputer, evaluasi alur & laporan, serta presentasi/demo).
- *(Catatan: `CPMK-901` s.d. `CPMK-903` pada header lembar soal merujuk konteks keamanan jaringan/infrastruktur TI, sedangkan seluruh rubrik soal 1–4 menilai capaian PBO **Sub-CPMK 1 s.d. 8** pada aplikasi desktop GUI).*

### B. Pemetaan Rubrik & Sub-CPMK 1–8

| Komponen Soal | Bobot | Sub-CPMK & Pertemuan | Bukti Utama di Proyek | Fase Target |
| --- | --- | --- | --- | --- |
| **1a.** Identifikasi ≥6 class domain (state, behavior, responsibility) & Class Diagram (association/aggregation/composition) | **10%** | Sub-CPMK 8 (Pert. 13–14: relasi antar objek) | 7 class domain (`Pelanggan`, `LayananLaundry`, `LayananKiloan`, `LayananSatuan`, `ItemPesanan`, `PesananLaundry`, `Pembayaran`) + enum `StatusPesanan` & Class Diagram | Fase 1 (awal) & Fase 5 (final) |
| **1b.** Terapkan ≥3 prinsip SOLID & alasan desain di laporan | **8%** | Sub-CPMK 8 (Pert. 13: prinsip desain SOLID) | **SRP** (Model / Service / Penyimpanan / UI), **OCP** (`LayananLaundry` di `ItemPesanan`), **DIP** (`PengelolaLaundry` bergantung pada interface `PenyimpananLaundry`, disuntik dari `Main`) | Fase 1, 2, 3, 5 |
| **2a.** Encapsulation, Inheritance (≥1 hierarki), Polymorphism (`@Override` nyata dijalankan) | **18%** | Sub-CPMK 2–5 (Pert. 2–7) | Field `private` + validasi constructor, hierarki `LayananLaundry` → `LayananKiloan` & `LayananSatuan`, `ItemPesanan` memanggil `layanan.hitungBiaya(jumlah)` | Fase 2 |
| **2b.** ≥1 Abstract Class, ≥1 Interface, Exception Handling, Collection Framework | **20%** | Sub-CPMK 6–7 (Pert. 9–12) | Abstract `LayananLaundry`, Interface `PenyimpananLaundry`, validasi & error handling input/status/IO, `List`/`ArrayList`/`HashMap`/`HashSet` | Fase 2 & Fase 3 |
| **3a.** GUI ≥3 form/layar, layout konsisten, validasi input | **6%** | Integrasi GUI + Validasi | `FormPelanggan`, `FormPesanan`, `DaftarPesanan` dalam `TampilanUtama` + `InputJumlah` + `laundry.css` | Fase 4 |
| **3b.** Hubungkan GUI dengan OOP lewat event handling tanpa logika bisnis di handler | **8%** | Integrasi GUI + SRP | Event handler memanggil `PengelolaLaundry` / model; rumus harga & akses file di luar handler | Fase 4 |
| **4a.** Program berjalan tanpa error, fungsi dasar lengkap, struktur kode rapi | **10%** | Integrasi Sub-CPMK 1–8 (Pert. 1–16) | Build `clean verify` lulus, GUI berjalan lintas komputer tim, data bertahan setelah restart | Fase 4 & Fase 5 |
| **4b.** Laporan (narasi source code, class diagram, OOP, SOLID, pembagian tugas) | **10%** | Integrasi Sub-CPMK 1–8 | Dokumen laporan lengkap + bukti nyata dari kode final + pembagian tugas 3 anggota | Fase 5 |
| **4c.** Slide & video presentasi seluruh anggota + demo program | **10%** | Integrasi Sub-CPMK 1–8 | Slide, video presentasi/demo melibatkan 3 anggota, semua anggota menguasai seluruh proyek | Fase 5 |

**Batas Pengumpulan (Tata Tertib):** Source code, laporan, slide, dan video diunggah ke **LeADS paling lambat 18 Desember 2026 pukul 23.59 WIB** (terlambat -5 poin/hari, maks -20 poin; program gagal jalan membatasi nilai GUI, fungsionalitas, dan presentasi pada level terendah).

---

## 2. Mengapa Urutan Tiket Lama Perlu Dikelompokkan Ulang?

Pada `docs/tiket/`, pekerjaan dipecah berdasarkan *fitur*, sehingga memunculkan tiga ketidakefisienan dibanding urutan ketergantungan kode:
1. `TKT-005` membuat `FormPesanan` lebih dulu sebelum `LayananSatuan` (`TKT-006`) dan `PengelolaLaundry` (`TKT-007`), lalu harus dirombak lagi di `TKT-010`.
2. `TKT-004` membuat `PesananLaundry` hanya untuk item & total, lalu `TKT-008` harus membongkar ulang `PesananLaundry` untuk `StatusPesanan` dan `Pembayaran`.
3. `TKT-007` membuat `PengelolaLaundry` secara *in-memory* dulu, lalu `TKT-009` harus mengubah constructor `PengelolaLaundry` untuk menerapkan DIP (`PenyimpananLaundry`).

Dengan **Fase dan Tahapan Baru** di bawah ini, setiap class dibuat **satu kali sampai tuntas** mengikuti urutan dependensinya, tanpa mengubah isi maupun nomor referensi tiket `TKT-001` s.d. `TKT-013`.

---

## 3. Daftar Fase dan Tahapan Baru

### FASE 1 — Fondasi Proyek, Aturan Bisnis, & Rancangan OOP/SOLID
**Target waktu:** 1–2 Desember 2026 | **CPMK:** CPMK-1001 | **Sub-CPMK:** Sub-CPMK 1 & Sub-CPMK 8 (Pertemuan 1, 13–14) | **Kontribusi Rubrik:** Soal 1a & 1b (18%)

1. **Tahap 1.1 — Validasi Workspace & Lingkungan Tim** *(Panduan Tahap 0)*
   - **Referensi Tiket:** [TKT-001](tiket/001-validasi-workspace.md)
   - **Sub-CPMK:** Sub-CPMK 1 (konsep dasar OOP & kesiapan JDK 21 / Maven / JavaFX / JUnit 5).
   - **Status Saat Ini:** `pom.xml`, `mvnw`, `mvnw.cmd`, `Main.java`, `WorkspaceTest.java` sudah tersedia di repo. Pastikan ke-3 anggota bisa menjalankan `.\mvnw.cmd test` dan `.\mvnw.cmd javafx:run`.
   - **Selesai jika:** Ke-3 anggota mengisi bukti verifikasi `TKT-001` pada mesin masing-masing.

2. **Tahap 1.2 — Penetapan Aturan Bisnis, Class Diagram Awal, & Rancangan SOLID** *(Panduan Bagian 1, 2, 5)*
   - **Referensi Tiket:** [TKT-002](tiket/002-aturan-dan-rancangan.md)
   - **Sub-CPMK:** Sub-CPMK 8 (relasi antar objek & prinsip SOLID — Pertemuan 13–14).
   - **Pekerjaan:**
     - Sepakati aturan bisnis: format ID (`PLG1`, `PES1`, `BYR1`), validasi telepon (`^\+?\d{8,15}$`), tarif contoh (Kiloan Rp7.000/kg min 1 kg max 2 desimal; Satuan Selimut Rp20.000/pcs bulat positif), nominal `long`, status `DITERIMA → DIPROSES → SIAP_DIAMBIL → SELESAI`, pembayaran 1x lunas tepat sebesar total, pengambilan hanya saat `SIAP_DIAMBIL` & lunas.
     - Susun tabel **State, Behavior, Responsibility** untuk 7 class domain + 1 enum.
     - Gambar **Class Diagram awal** (Inheritance, Association, Composition) dan tetapkan rancangan 3 prinsip SOLID (**SRP**, **OCP**, **DIP**).
   - **Selesai jika:** Catatan keputusan di `TKT-002`, tabel SBR, dan diagram awal disetujui oleh ke-3 anggota.

---

### FASE 2 — Implementasi Inti Domain Model (OOP & Collection)
**Target waktu:** 3–6 Desember 2026 | **CPMK:** CPMK-1002 | **Sub-CPMK:** Sub-CPMK 2–7 (Pertemuan 2–12) | **Kontribusi Rubrik:** Soal 2a (18%) & sebagian Soal 2b

> Prinsip fase ini: selesaikan seluruh package `model` beserta unit test-nya terlebih dahulu tanpa ketergantungan ke JavaFX atau file disk.

3. **Tahap 2.1 — Model `Pelanggan` (Class, Object, Encapsulation)** *(Panduan Tahap 1)*
   - **Referensi Tiket:** [TKT-003](tiket/003-pelanggan-dan-layanan-kiloan.md) *(bagian `Pelanggan`)*
   - **Sub-CPMK:** Sub-CPMK 2–3 (class/object & encapsulation — Pertemuan 2–4).
   - **Status Saat Ini:** `Pelanggan.java` dan `PelangganTest.java` **sudah ada** di branch `phase-1`! Verifikasi dan lengkapi bukti pada `TKT-003` setelah Tahap 2.2 selesai.

4. **Tahap 2.2 — Hierarki Layanan (`LayananLaundry`, `LayananKiloan`, `LayananSatuan`)** *(Panduan Tahap 2–4)*
   - **Referensi Tiket:** [TKT-003](tiket/003-pelanggan-dan-layanan-kiloan.md) *(bagian `LayananLaundry` & `LayananKiloan`)* **+** [TKT-006](tiket/006-layanan-satuan-dan-polymorphism.md) *(bagian `LayananSatuan`)*
   - **Sub-CPMK:** Sub-CPMK 4–6 (inheritance, polymorphism `@Override`, abstract class — Pertemuan 5–10).
   - **Pekerjaan:**
     - Buat `abstract class LayananLaundry` dengan helper validasi `BigDecimal` & pembulatan `HALF_UP`.
     - Buat `LayananKiloan` dan `LayananSatuan` (`extends LayananLaundry`, override `getJenis()`, `getSatuan()`, `hitungBiaya(BigDecimal)`).
     - Uji dengan `LayananKiloanTest` dan `LayananSatuanTest` (termasuk penolakan berat < 1 kg / > 2 desimal pada kiloan, dan penolakan jumlah pecahan / ≤ 0 pada satuan).

5. **Tahap 2.3 — `ItemPesanan` (Pembuktian Polymorphism Nyata)** *(Panduan Tahap 5)*
   - **Referensi Tiket:** [TKT-004](tiket/004-item-dan-pesanan.md) *(bagian `ItemPesanan`)* **+** [TKT-006](tiket/006-layanan-satuan-dan-polymorphism.md) *(pembuktian polymorphic dispatch)*
   - **Sub-CPMK:** Sub-CPMK 5 (polymorphism runtime — Pertemuan 6–7) & Sub-CPMK 8 (OCP).
   - **Pekerjaan:** Buat `ItemPesanan` yang memanggil `layanan.hitungBiaya(jumlah)` melalui referensi bertipe `LayananLaundry` tanpa `instanceof`, lalu uji di `ItemPesananTest` untuk campuran kiloan & satuan.

6. **Tahap 2.4 — `StatusPesanan` (Enum) & `Pembayaran`** *(Panduan Tahap 6–7)*
   - **Referensi Tiket:** [TKT-008](tiket/008-status-dan-pembayaran.md) *(bagian `StatusPesanan` & `Pembayaran`)*
   - **Sub-CPMK:** Sub-CPMK 2–3, 7 (encapsulation & exception handling).
   - **Pekerjaan:** Buat enum `StatusPesanan` (`DITERIMA`, `DIPROSES`, `SIAP_DIAMBIL`, `SELESAI`) dan class `Pembayaran` (`id`, `nominal`, `waktu`) beserta `PembayaranTest`.

7. **Tahap 2.5 — `PesananLaundry` (Collection, Transisi Status, & Pembayaran)** *(Panduan Tahap 8)*
   - **Referensi Tiket:** [TKT-004](tiket/004-item-dan-pesanan.md) *(bagian `PesananLaundry`)* **+** [TKT-008](tiket/008-status-dan-pembayaran.md) *(bagian transisi status & `bayar()` pada `PesananLaundry`)*
   - **Sub-CPMK:** Sub-CPMK 3, 7 (encapsulation, `List<ItemPesanan>`, exception handling, immutability salinan status/pembayaran).
   - **Pekerjaan:**
     - Bangun `PesananLaundry` sekali jadi lengkap (`hitungTotal`, `proses()`, `siapkan()`, `bayar(...)`, `selesaikan()`, `pulihkan(...)`).
     - Uji di `PesananLaundryTest`: total campuran item, proteksi list item, tolak loncat status, tolak bayar kurang/lebih/ganda, tolak selesai sebelum siap & lunas.
   - **Selesai Fase 2 jika:** Seluruh test di `model/` lulus tanpa menyentuh GUI atau disk.

---

### FASE 3 — Persistensi Data (Interface & DIP) dan Service Koordinasi
**Target waktu:** 7–9 Desember 2026 | **CPMK:** CPMK-1001 & CPMK-1002 | **Sub-CPMK:** Sub-CPMK 6–8 (Pertemuan 9–14) | **Kontribusi Rubrik:** Soal 2b (20%) & Soal 1b (SRP/DIP)

> Prinsip fase ini: bangun kontrak penyimpanan dan implementasinya lebih dahulu agar `PengelolaLaundry` langsung menerapkan **Dependency Inversion Principle (DIP)** sejak dibuat.

8. **Tahap 3.1 — `DataLaundry` & Kontrak Interface `PenyimpananLaundry`** *(Panduan Tahap 9–10)*
   - **Referensi Tiket:** [TKT-009](tiket/009-penyimpanan-lokal.md) *(bagian interface & wadah data)*
   - **Sub-CPMK:** Sub-CPMK 6 (interface) & Sub-CPMK 8 (DIP).
   - **Pekerjaan:** Buat `DataLaundry` (salinan tak dapat diubah dari daftar pelanggan & pesanan) dan interface `PenyimpananLaundry extends AutoCloseable` (`muat()`, `simpan(DataLaundry)`, `close()`).

9. **Tahap 3.2 — Implementasi `PenyimpananFile` (JSON / Jackson & Resource Safety)** *(Panduan Tahap 11)*
   - **Referensi Tiket:** [TKT-009](tiket/009-penyimpanan-lokal.md) *(bagian implementasi file & `@TempDir`)*
   - **Sub-CPMK:** Sub-CPMK 7 (exception handling `IOException`, validasi pemulihan data) & Sub-CPMK 8 (SRP).
   - **Pekerjaan:**
     - Tambahkan dependency Jackson pada `pom.xml` (jika memakai JSON sesuai panduan) dan dokumentasikan alasannya di `TKT-009`.
     - Implementasikan `PenyimpananFile` dengan *file lock*, penulisan file sementara + *atomic replace*, dan 5 class DTO penampung internal.
     - Uji lewat `PenyimpananFileTest` menggunakan `@TempDir` (pertama kali file kosong, simpan-muat ulang, file rusak tidak ditimpa, tarif historis tetap terjaga).

10. **Tahap 3.3 — `PengelolaLaundry` (Koordinasi, Collection, Pencarian, & DIP)** *(Panduan Tahap 12)*
    - **Referensi Tiket:** [TKT-007](tiket/007-pelanggan-dan-pencarian.md) *(service & pencarian)* **+** [TKT-008](tiket/008-status-dan-pembayaran.md) *(koordinasi aksi)* **+** [TKT-009](tiket/009-penyimpanan-lokal.md) *(constructor injection `PenyimpananLaundry`)*
    - **Sub-CPMK:** Sub-CPMK 7 (`ArrayList`, `HashMap`, `HashSet`) & Sub-CPMK 8 (DIP & SRP).
    - **Pekerjaan:**
      - Constructor menerima `PenyimpananLaundry` (DIP).
      - Implementasikan katalog layanan, pencarian (`cariPelanggan`, `cariPesanan`, `cariPesananDenganId`), pembangkit ID (`PLG`, `PES`, `BYR`) anti-bentrok, dan `terapkan(...)` (simpan ke storage sebelum mengganti state aktif).
      - Uji lengkap lewat `PengelolaLaundryTest` (termasuk simulasi gagal simpan yang mempertahankan state lama).

---

### FASE 4 — Antarmuka Grafis (JavaFX GUI), Event Handling, & Integrasi
**Target waktu:** 10–13 Desember 2026 | **CPMK:** CPMK-1002 & CPMK-1003 | **Sub-CPMK:** Integrasi Sub-CPMK 1–8 | **Kontribusi Rubrik:** Soal 3a (6%), Soal 3b (8%), & Soal 4a (bagian fungsionalitas)

11. **Tahap 4.1 — Helper Validasi Input `InputJumlah`** *(Panduan Tahap 13)*
    - **Referensi Tiket:** [TKT-005](tiket/005-gui-pesanan-kiloan.md) & [TKT-006](tiket/006-layanan-satuan-dan-polymorphism.md) *(validasi input angka di UI)*
    - **Pekerjaan:** Buat `InputJumlah` (parsing `,` / `.` ke `BigDecimal`, tolak input kosong/huruf) beserta `InputJumlahTest`.

12. **Tahap 4.2 — `TampilanUtama` dan Tiga Layar Operasional** *(Panduan Tahap 14A–14D)*
    - **Referensi Tiket:** [TKT-005](tiket/005-gui-pesanan-kiloan.md) + [TKT-006](tiket/006-layanan-satuan-dan-polymorphism.md) + [TKT-007](tiket/007-pelanggan-dan-pencarian.md) + [TKT-010](tiket/010-tiga-layar-dan-integrasi.md)
    - **Pekerjaan:**
      - Bangun `TampilanUtama` (header navigasi, pesan status, helper `tampilkanError` & `konfirmasi`, formatter rupiah/waktu).
      - Bangun 3 layar sesuai syarat minimal 3 form (Soal 3a):
        1. `FormPelanggan` (tambah pelanggan, cari, pilih untuk buat pesanan).
        2. `FormPesanan` (pilih pelanggan, pilih layanan kiloan/satuan, draft `ObservableList<ItemPesanan>`, tambah/hapus item, hitung total via model, simpan).
        3. `DaftarPesanan` (pencarian pesanan, rincian, tombol `Proses`, `Siap Diambil`, `Bayar`, `Selesai` dengan konfirmasi).
      - Pastikan **event handler tidak berisi rumus harga atau akses file** (Soal 3b / SRP).

13. **Tahap 4.3 — Perakitan `Main.java` & Styling `laundry.css`** *(Panduan Tahap 15)*
    - **Referensi Tiket:** [TKT-009](tiket/009-penyimpanan-lokal.md) (`Main` memilih `PenyimpananFile`) **+** [TKT-010](tiket/010-tiga-layar-dan-integrasi.md) (lifecycle JavaFX)
    - **Pekerjaan:** Rakit `PenyimpananFile` → `PengelolaLaundry` → `TampilanUtama` di `Main.start(Stage)`, tutup resource di `Main.stop()`, dan terapkan `laundry.css` untuk layout rapi dan responsif saat resize.

---

### FASE 5 — Verifikasi Akhir, Laporan, Presentasi, & Pengumpulan
**Target waktu:** 14–18 Desember 2026 (Deadline **18 Desember 2026, 23.59 WIB**) | **CPMK:** CPMK-1003 | **Sub-CPMK:** Integrasi Sub-CPMK 1–8 | **Kontribusi Rubrik:** Soal 4a, 4b, 4c (30%) + Finalisasi Soal 1a & 1b

14. **Tahap 5.1 — Verifikasi Build, Alur Demo, & Pengujian Lintas Komputer** *(Panduan Tahap 16)*
    - **Referensi Tiket:** [TKT-011](tiket/011-verifikasi-lintas-os.md)
    - **Pekerjaan:**
      - Jalankan `.\mvnw.cmd clean verify` (dan GUI test jika sesi desktop aktif).
      - Uji 12 skenario end-to-end (tambah pelanggan → pesanan campuran kiloan & satuan → proses → siap → bayar → selesai → restart aplikasi → input tidak valid).
      - Salin source ke folder baru dan jalankan dari nol mengikuti `README.md` di komputer ke-3 anggota; catat OS/JDK di tabel bukti `TKT-011`.

15. **Tahap 5.2 — Finalisasi Laporan, Class Diagram, Slide, Video, & Pengumpulan LeADS** *(Panduan Tahap 17)*
    - **Referensi Tiket:** [TKT-012](tiket/012-laporan-dan-diagram.md) **+** [TKT-013](tiket/013-presentasi-dan-pengumpulan.md)
    - **Pekerjaan:**
      - Cocokkan Class Diagram akhir dengan source code aktual (visibility, multiplicity, association, composition, inheritance, interface).
      - Finalisasi laporan: analisis kebutuhan, ≥6 class domain (SBR), narasi source code OOP & 3 prinsip SOLID (SRP, OCP, DIP) dengan potongan kode nyata, hasil uji, dan pembagian tugas 3 anggota.
      - Susun slide & rekam video presentasi + demonstrasi program yang melibatkan **seluruh 3 anggota**; pastikan tiap anggota menguasai bagian yang ditulis rekan lain.
      - Kumpulkan source code (`src`, `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn`, `README.md`), laporan, slide, dan video ke **LeADS sebelum 18 Desember 2026 pukul 23.59 WIB**.

---

## 4. Ringkasan Peta Tiket Lama vs Fase & Tahapan Baru

| Tiket Lama (Tetap Utuh) | Judul Tiket | Posisi di Fase & Tahapan Baru |
| --- | --- | --- |
| `TKT-001` | Validasi workspace setiap anggota | **Fase 1 — Tahap 1.1** |
| `TKT-002` | Sepakati aturan bisnis dan rancangan | **Fase 1 — Tahap 1.2** |
| `TKT-003` | Buat pelanggan dan layanan kiloan | **Fase 2 — Tahap 2.1** (`Pelanggan`) & **Tahap 2.2** (`LayananLaundry`, `LayananKiloan`) |
| `TKT-004` | Buat rincian dan total pesanan | **Fase 2 — Tahap 2.3** (`ItemPesanan`) & **Tahap 2.5** (`PesananLaundry` bagian item/total) |
| `TKT-005` | Sambungkan pesanan kiloan ke JavaFX | **Fase 4 — Tahap 4.1** (`InputJumlah`) & **Tahap 4.2** (`FormPesanan`) |
| `TKT-006` | Tambahkan layanan satuan dan buktikan polymorphism | **Fase 2 — Tahap 2.2** (`LayananSatuan`), **2.3** (`ItemPesanan`), **Fase 4 — Tahap 4.2** (pilihan satuan di GUI) |
| `TKT-007` | Kelola dan cari pelanggan | **Fase 3 — Tahap 3.3** (`PengelolaLaundry`) & **Fase 4 — Tahap 4.2** (`FormPelanggan`) |
| `TKT-008` | Terapkan status pesanan dan pembayaran | **Fase 2 — Tahap 2.4** (`StatusPesanan`, `Pembayaran`), **2.5** (`PesananLaundry`), **Fase 3 — Tahap 3.3** (aksi di `PengelolaLaundry`) |
| `TKT-009` | Simpan data lokal melalui interface | **Fase 3 — Tahap 3.1** (`DataLaundry`, `PenyimpananLaundry`), **3.2** (`PenyimpananFile`), **3.3** (DIP di `PengelolaLaundry`), **Fase 4 — Tahap 4.3** (`Main`) |
| `TKT-010` | Lengkapi tiga layar dan satu alur operasional | **Fase 4 — Tahap 4.2** (`TampilanUtama`, `DaftarPesanan`, integrasi 3 layar) & **4.3** (`Main` & CSS) |
| `TKT-011` | Verifikasi build, alur, dan komputer tim | **Fase 5 — Tahap 5.1** |
| `TKT-012` | Finalisasi laporan dan class diagram | **Fase 5 — Tahap 5.2** |
| `TKT-013` | Siapkan presentasi dan kumpulkan proyek | **Fase 5 — Tahap 5.2** |

---

## 5. Saran Pembagian Tugas Tim (3 Anggota)

Agar ketiga anggota berkontribusi seimbang dan tetap memahami seluruh sistem sesuai aturan UAS:

| Anggota | Fokus Implementasi Utama | Fokus Verifikasi & Dokumentasi | Cross-Review Wajib |
| --- | --- | --- | --- |
| **Anggota 1** | `Pelanggan`, `LayananLaundry`, `LayananKiloan`, `LayananSatuan` + `FormPelanggan` | `TKT-003`, `TKT-006`, bagian Encapsulation, Inheritance, Abstract Class, Polymorphism di laporan | Memahami `PesananLaundry` & `PenyimpananFile` |
| **Anggota 2** | `ItemPesanan`, `StatusPesanan`, `Pembayaran`, `PesananLaundry` + `DaftarPesanan` | `TKT-004`, `TKT-008`, Class Diagram (SBR ≥6 class, relasi, status/bayar) di laporan | Memahami hierarki `LayananLaundry` & `PengelolaLaundry` |
| **Anggota 3** | `DataLaundry`, `PenyimpananLaundry`, `PenyimpananFile`, `PengelolaLaundry` + `InputJumlah`, `TampilanUtama`, `FormPesanan`, `Main`, `laundry.css` | `TKT-007`, `TKT-009`, `TKT-010`, bagian Interface, Collection, Exception, & SOLID (SRP/OCP/DIP) di laporan | Memahami validasi domain model & aturan transisi |

> [!IMPORTANT]
> Status repo saat ini (1 Desember 2026, branch `phase-1`): `Pelanggan.java` dan `PelangganTest.java` sudah dibuat. Langkah berikutnya sesuai urutan baru adalah menyelesaikan **Tahap 1.1 & 1.2** (`TKT-001` & `TKT-002` bersama bertiga), lalu langsung masuk **Tahap 2.2 (`LayananLaundry`, `LayananKiloan`, `LayananSatuan`)**.
