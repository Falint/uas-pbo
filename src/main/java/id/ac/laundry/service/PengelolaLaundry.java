// Package mengelompokkan class; nama ini mengikuti susunan folder di dalam src/main/java.
package id.ac.laundry.service;

import id.ac.laundry.model.*;
import id.ac.laundry.penyimpanan.DataLaundry;
import id.ac.laundry.penyimpanan.PenyimpananLaundry;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

// Menghubungkan model, daftar data, dan penyimpanan. Tidak menyusun tampilan GUI.
public final class PengelolaLaundry {
    // Bergantung pada interface agar pengelola tidak terikat pada cara menyimpan file.
    private final PenyimpananLaundry penyimpanan;
    private DataLaundry data;
    // List.of membuat daftar awal yang tidak dapat diubah langsung.
    private final List<LayananLaundry> layanan = List.of(
            new LayananKiloan("Cuci, kering, setrika", 7_000),
            new LayananSatuan("Selimut", 20_000));

    public PengelolaLaundry(PenyimpananLaundry penyimpanan) throws IOException {
        // Tolak null sebelum data tersebut dipakai oleh objek.
        if (penyimpanan == null) {
            throw new IllegalArgumentException("Penyimpanan wajib diisi.");
        }
        this.penyimpanan = penyimpanan;
        DataLaundry dataAwal = penyimpanan.muat();
        validasiData(dataAwal);
        data = dataAwal;
    }

    private void validasiData(DataLaundry dataAwal) throws IOException {
        // Map memasangkan ID dengan objek pelanggan agar pencarian berdasarkan ID cepat.
        HashMap<String, Pelanggan> pelangganMenurutId = new HashMap<>();
        // Periksa setiap elemen daftar satu per satu.
        for (Pelanggan pelanggan : dataAwal.getPelanggan()) {
            if (pelangganMenurutId.containsKey(pelanggan.getId())) {
                // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
                throw new IOException("ID pelanggan duplikat dalam penyimpanan.");
            }
            pelangganMenurutId.put(pelanggan.getId(), pelanggan);
        }
        // Set hanya menyimpan satu kemunculan setiap ID.
        HashSet<String> idPesanan = new HashSet<>();
        HashSet<String> idPembayaran = new HashSet<>();
        // Periksa setiap elemen daftar satu per satu.
        for (PesananLaundry pesanan : dataAwal.getPesanan()) {
            Pelanggan pelanggan = pelangganMenurutId.get(pesanan.getPelanggan().getId());
            // != membandingkan identitas objek, bukan hanya kesamaan ID.
            if (pelanggan != pesanan.getPelanggan() || idPesanan.contains(pesanan.getId())) {
                // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
                throw new IOException("Referensi pelanggan atau ID pesanan tidak valid.");
            }
            idPesanan.add(pesanan.getId());
            if (pesanan.isLunas()) {
                String id = pesanan.getPembayaran().getId();
                if (idPembayaran.contains(id)) {
                    // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
                    throw new IOException("ID pembayaran duplikat dalam penyimpanan.");
                }
                idPembayaran.add(id);
            }
        }
    }

    // Getter memberi akses baca tanpa membuka field untuk diubah langsung.
    public List<LayananLaundry> getLayanan() {
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return layanan;
    }

    public List<Pelanggan> cariPelanggan(String pencarian) {
        String kataKunci = rapikanKataKunci(pencarian);
        ArrayList<Pelanggan> hasil = new ArrayList<>();
        // Periksa setiap elemen daftar satu per satu.
        for (Pelanggan pelanggan : data.getPelanggan()) {
            if (cocok(pelanggan.getNama(), kataKunci)
                    || cocok(pelanggan.getTelepon(), kataKunci)
                    || cocok(pelanggan.getId(), kataKunci)) {
                hasil.add(pelanggan);
            }
        }
        // Hasil boleh dibaca, tetapi tidak boleh dipakai mengubah daftar milik pengelola.
        return List.copyOf(hasil);
    }

    public List<PesananLaundry> cariPesanan(String pencarian) {
        String kataKunci = rapikanKataKunci(pencarian);
        ArrayList<PesananLaundry> hasil = new ArrayList<>();
        // Periksa setiap elemen daftar satu per satu.
        for (PesananLaundry pesanan : data.getPesanan()) {
            Pelanggan pelanggan = pesanan.getPelanggan();
            if (cocok(pesanan.getId(), kataKunci)
                    || cocok(pelanggan.getNama(), kataKunci)
                    || cocok(pelanggan.getTelepon(), kataKunci)) {
                hasil.add(pesanan);
            }
        }
        // Salin isi daftar dan cegah pemanggil mengubahnya tanpa melewati aturan aplikasi.
        return List.copyOf(hasil);
    }

    public Pelanggan tambahPelanggan(String nama, String telepon) throws IOException {
        Pelanggan pelanggan = new Pelanggan(idPelangganBaru(), nama, telepon);
        ArrayList<Pelanggan> daftarBaru = new ArrayList<>(data.getPelanggan());
        daftarBaru.add(pelanggan);
        terapkan(new DataLaundry(daftarBaru, data.getPesanan()));
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return pelanggan;
    }

    public PesananLaundry buatPesanan(String pelangganId, List<ItemPesanan> items) throws IOException {
        Pelanggan pelangganTerpilih = null;
        // Periksa setiap elemen daftar satu per satu.
        for (Pelanggan pelanggan : data.getPelanggan()) {
            if (pelanggan.getId().equals(pelangganId)) {
                pelangganTerpilih = pelanggan;
                // Keluar dari perulangan setelah data yang dicari ditemukan.
                break;
            }
        }
        if (pelangganTerpilih == null) {
            // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
            throw new IllegalArgumentException("Pelanggan tidak ditemukan.");
        }
        PesananLaundry pesanan = new PesananLaundry(idPesananBaru(), pelangganTerpilih, items, Instant.now());
        ArrayList<PesananLaundry> daftarBaru = new ArrayList<>(data.getPesanan());
        daftarBaru.add(pesanan);
        terapkan(new DataLaundry(data.getPelanggan(), daftarBaru));
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return pesanan;
    }

    public PesananLaundry prosesPesanan(String id) throws IOException {
        PesananLaundry pesanan = cariPesananDenganId(id);
        PesananLaundry perubahan = pesanan.proses();
        return simpanPerubahanPesanan(perubahan);
    }

    public PesananLaundry siapkanPesanan(String id) throws IOException {
        PesananLaundry pesanan = cariPesananDenganId(id);
        PesananLaundry perubahan = pesanan.siapkan();
        return simpanPerubahanPesanan(perubahan);
    }

    public PesananLaundry selesaikanPesanan(String id) throws IOException {
        PesananLaundry pesanan = cariPesananDenganId(id);
        PesananLaundry perubahan = pesanan.selesaikan();
        return simpanPerubahanPesanan(perubahan);
    }

    public PesananLaundry bayarPesanan(String id, long nominal) throws IOException {
        PesananLaundry pesanan = cariPesananDenganId(id);
        PesananLaundry perubahan = pesanan.bayar(idPembayaranBaru(), nominal, Instant.now());
        return simpanPerubahanPesanan(perubahan);
    }

    private PesananLaundry cariPesananDenganId(String id) {
        // Periksa setiap elemen daftar satu per satu.
        for (PesananLaundry pesanan : data.getPesanan()) {
            if (pesanan.getId().equals(id)) {
                // Kembalikan nilai ini kepada kode yang memanggil method.
                return pesanan;
            }
        }
        // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
        throw new IllegalArgumentException("Pesanan tidak ditemukan.");
    }

    private PesananLaundry simpanPerubahanPesanan(PesananLaundry perubahan) throws IOException {
        ArrayList<PesananLaundry> daftarBaru = new ArrayList<>(data.getPesanan());
        // Periksa setiap elemen daftar satu per satu.
        for (int indeks = 0; indeks < daftarBaru.size(); indeks++) {
            if (daftarBaru.get(indeks).getId().equals(perubahan.getId())) {
                daftarBaru.set(indeks, perubahan);
                terapkan(new DataLaundry(data.getPelanggan(), daftarBaru));
                // Kembalikan nilai ini kepada kode yang memanggil method.
                return perubahan;
            }
        }
        // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau ditampilkan GUI.
        throw new IllegalArgumentException("Pesanan tidak ditemukan.");
    }


    // Mulai dari 1 dan cari nomor kosong di data yang sudah dimuat, termasuk setelah restart.
    private String idPelangganBaru() {
        int nomor = 1;
        while (true) {
            String calonId = "PLG" + nomor;
            boolean sudahDipakai = false;
            for (Pelanggan item : data.getPelanggan()) {
                if (item.getId().equals(calonId)) {
                    sudahDipakai = true;
                    break;
                }
            }
            if (!sudahDipakai) {
                return calonId;
            }
            nomor++;
        }
    }

    // Mulai dari 1 dan cari nomor kosong di data yang sudah dimuat, termasuk setelah restart.
    private String idPesananBaru() {
        int nomor = 1;
        while (true) {
            String calonId = "PES" + nomor;
            boolean sudahDipakai = false;
            for (PesananLaundry item : data.getPesanan()) {
                if (item.getId().equals(calonId)) {
                    sudahDipakai = true;
                    break;
                }
            }
            if (!sudahDipakai) {
                return calonId;
            }
            nomor++;
        }
    }

    // Mulai dari 1 dan cari nomor kosong di data yang sudah dimuat, termasuk setelah restart.
    private String idPembayaranBaru() {
        int nomor = 1;
        while (true) {
            String calonId = "BYR" + nomor;
            boolean sudahDipakai = false;
            for (PesananLaundry item : data.getPesanan()) {
                if (item.isLunas() && item.getPembayaran().getId().equals(calonId)) {
                    sudahDipakai = true;
                    break;
                }
            }
            if (!sudahDipakai) {
                return calonId;
            }
            nomor++;
        }
    }

    private void terapkan(DataLaundry dataBaru) throws IOException {
        // Simpan dahulu. Jika gagal, exception menghentikan method sebelum data aktif diganti.
        penyimpanan.simpan(dataBaru);
        data = dataBaru;
    }

    private String rapikanKataKunci(String pencarian) {
        if (pencarian == null) {
            return "";
        }
        // ROOT membuat perubahan huruf konsisten, terlepas dari bahasa sistem operasi.
        return pencarian.trim().toLowerCase(Locale.ROOT);
    }

    private boolean cocok(String teks, String kataKunci) {
        return teks.toLowerCase(Locale.ROOT).contains(kataKunci);
    }
}
