package id.ac.laundry;

import id.ac.laundry.model.ItemPesanan;
import id.ac.laundry.model.LayananKiloan;
import id.ac.laundry.model.LayananLaundry;
import id.ac.laundry.model.LayananSatuan;
import id.ac.laundry.model.Pelanggan;
import id.ac.laundry.model.Pembayaran;
import id.ac.laundry.model.PesananLaundry;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Simulasi TUI sementara untuk menguji seluruh class model di terminal
 * sebelum membangun GUI JavaFX. Hapus file ini sebelum pengumpulan akhir jika tidak diperlukan.
 */
public class SimulasiTui {

    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter
            .ofPattern("dd-MM-yyyy HH:mm:ss")
            .withZone(ZoneId.systemDefault());

    private final Scanner scanner = new Scanner(System.in);
    private final List<Pelanggan> daftarPelanggan = new ArrayList<>();
    private final List<PesananLaundry> daftarPesanan = new ArrayList<>();
    private final List<LayananLaundry> katalogLayanan = List.of(
            new LayananKiloan("Cuci Kering Lipat", 7_000),
            new LayananSatuan("Selimut", 20_000)
    );

    private int urutPelanggan = 1;
    private int urutPesanan = 1;
    private int urutPembayaran = 1;

    public static void main(String[] args) {
        new SimulasiTui().jalankan();
    }

    private void jalankan() {
        System.out.println("=== SIMULASI TUI MODEL MANAJEMEN LAUNDRY ===");
        boolean jalan = true;
        while (jalan) {
            tampilkanMenu();
            String pilihan = bacaBaris("Pilih menu [0-6]: ");
            System.out.println();
            switch (pilihan) {
                case "1" -> tambahPelanggan();
                case "2" -> tampilkanPelanggan();
                case "3" -> buatPesanan();
                case "4" -> tampilkanDaftarPesanan();
                case "5" -> ubahStatusPesanan();
                case "6" -> bayarPesanan();
                case "0" -> {
                    jalan = false;
                    System.out.println("Simulasi TUI selesai.");
                }
                default -> System.out.println("[!] Pilihan menu tidak dikenali.");
            }
        }
    }

    private void tampilkanMenu() {
        System.out.println();
        System.out.println("---------------------------------------------");
        System.out.println("1. Tambah Pelanggan");
        System.out.println("2. Daftar / Cari Pelanggan");
        System.out.println("3. Buat Pesanan Baru");
        System.out.println("4. Lihat Daftar & Detail Pesanan");
        System.out.println("5. Ubah Status Pesanan (Proses/Siap/Selesai)");
        System.out.println("6. Catat Pembayaran Pesanan");
        System.out.println("0. Keluar");
        System.out.println("---------------------------------------------");
    }

    private void tambahPelanggan() {
        String nama = bacaBaris("Nama pelanggan: ");
        String noTelp = bacaBaris("No. telepon (8-15 digit, + opsional): ");
        String id = "PLG" + urutPelanggan;
        try {
            Pelanggan pelanggan = new Pelanggan(id, nama, noTelp);
            daftarPelanggan.add(pelanggan);
            urutPelanggan++;
            System.out.printf("[OK] Pelanggan ditambahkan: %s | %s | %s%n",
                    pelanggan.getId(), pelanggan.getNama(), pelanggan.getNoTelp());
        } catch (RuntimeException e) {
            System.out.println("[DITOLAK] " + e.getMessage());
        }
    }

    private void tampilkanPelanggan() {
        if (daftarPelanggan.isEmpty()) {
            System.out.println("(Belum ada pelanggan.)");
            return;
        }
        String kataKunci = bacaBaris("Cari nama/telepon (kosong = tampil semua): ").toLowerCase();
        int jumlahCocok = 0;
        for (Pelanggan p : daftarPelanggan) {
            boolean cocok = kataKunci.isEmpty()
                    || p.getId().toLowerCase().contains(kataKunci)
                    || p.getNama().toLowerCase().contains(kataKunci)
                    || p.getNoTelp().toLowerCase().contains(kataKunci);
            if (cocok) {
                System.out.printf("- %s | %s | %s%n", p.getId(), p.getNama(), p.getNoTelp());
                jumlahCocok++;
            }
        }
        if (jumlahCocok == 0) {
            System.out.println("(Tidak ada pelanggan yang cocok.)");
        }
    }

    private void buatPesanan() {
        Pelanggan pelanggan = pilihPelanggan();
        if (pelanggan == null) {
            return;
        }

        List<ItemPesanan> draft = new ArrayList<>();
        boolean tambahLagi = true;
        while (tambahLagi) {
            System.out.println("Katalog Layanan:");
            for (int i = 0; i < katalogLayanan.size(); i++) {
                LayananLaundry l = katalogLayanan.get(i);
                System.out.printf("%d. %s [%s] - Rp%,d/%s%n",
                        i + 1, l.getNama(), l.getJenis(), l.getTarif(), l.getSatuan());
            }

            LayananLaundry layanan = pilihLayanan();
            if (layanan == null) {
                continue;
            }

            String inputJumlah = bacaBaris("Masukkan jumlah (" + layanan.getSatuan() + "): ");
            try {
                double jumlah = parseAngka(inputJumlah);
                ItemPesanan item = new ItemPesanan(layanan, jumlah);
                draft.add(item);
                long totalSementara = PesananLaundry.hitungTotal(draft);
                System.out.printf("[OK] Item masuk draft: %s (%.2f %s) = Rp%,d | Total sementara: Rp%,d%n",
                        layanan.getNama(), jumlah, layanan.getSatuan(), item.getSubtotal(), totalSementara);
            } catch (RuntimeException e) {
                System.out.println("[DITOLAK] " + e.getMessage());
            }

            String jawab = bacaBaris("Tambah item lagi? (y/n): ");
            tambahLagi = jawab.equalsIgnoreCase("y");
        }

        try {
            String idPesanan = "PES" + urutPesanan;
            PesananLaundry pesanan = new PesananLaundry(idPesanan, pelanggan, draft, Instant.now());
            daftarPesanan.add(pesanan);
            urutPesanan++;
            System.out.printf("[OK] Pesanan %s tersimpan! Status: %s | Total: Rp%,d%n",
                    pesanan.getId(), pesanan.getStatus().getLabel(), pesanan.getTotal());
        } catch (RuntimeException e) {
            System.out.println("[DITOLAK] Pesanan gagal dibuat: " + e.getMessage());
        }
    }

    private void tampilkanDaftarPesanan() {
        if (daftarPesanan.isEmpty()) {
            System.out.println("(Belum ada pesanan.)");
            return;
        }
        for (PesananLaundry p : daftarPesanan) {
            System.out.printf("=== %s | %s (%s) ===%n",
                    p.getId(), p.getPelanggan().getNama(), p.getPelanggan().getNoTelp());
            System.out.printf("Waktu  : %s%n", FORMAT_WAKTU.format(p.getWaktu()));
            System.out.printf("Status : %s | Lunas: %s%n",
                    p.getStatus().getLabel(), p.isLunas() ? "YA" : "BELUM");
            for (ItemPesanan item : p.getItems()) {
                System.out.printf("  - %s: %.2f %s -> Rp%,d%n",
                        item.getLayanan().getNama(),
                        item.getJumlah(),
                        item.getLayanan().getSatuan(),
                        item.getSubtotal());
            }
            System.out.printf("Total  : Rp%,d%n", p.getTotal());
            if (p.isLunas()) {
                Pembayaran bayar = p.getPembayaran();
                System.out.printf("Bayar  : %s sebesar Rp%,d (%s)%n",
                        bayar.getId(), bayar.getNominal(), FORMAT_WAKTU.format(bayar.getWaktu()));
            }
            System.out.println();
        }
    }

    private void ubahStatusPesanan() {
        int indeks = pilihIndeksPesanan();
        if (indeks < 0) {
            return;
        }
        PesananLaundry pesanan = daftarPesanan.get(indeks);
        System.out.println("Status saat ini: " + pesanan.getStatus().getLabel()
                + " | Lunas: " + (pesanan.isLunas() ? "YA" : "BELUM"));
        System.out.println("1. Proses (DITERIMA -> DIPROSES)");
        System.out.println("2. Siap Diambil (DIPROSES -> SIAP_DIAMBIL)");
        System.out.println("3. Selesai (SIAP_DIAMBIL + Lunas -> SELESAI)");
        String aksi = bacaBaris("Pilih aksi [1-3]: ");

        try {
            PesananLaundry baru = switch (aksi) {
                case "1" -> pesanan.proses();
                case "2" -> pesanan.siapkan();
                case "3" -> pesanan.selesaikan();
                default -> throw new IllegalArgumentException("Pilihan aksi tidak dikenali.");
            };
            daftarPesanan.set(indeks, baru);
            System.out.println("[OK] Status diperbarui menjadi: " + baru.getStatus().getLabel());
        } catch (RuntimeException e) {
            System.out.println("[DITOLAK] " + e.getMessage());
        }
    }

    private void bayarPesanan() {
        int indeks = pilihIndeksPesanan();
        if (indeks < 0) {
            return;
        }
        PesananLaundry pesanan = daftarPesanan.get(indeks);
        System.out.printf("Tagihan pesanan %s: Rp%,d | Lunas: %s%n",
                pesanan.getId(), pesanan.getTotal(), pesanan.isLunas() ? "YA" : "BELUM");
        String inputNominal = bacaBaris("Masukkan nominal pembayaran (angka rupiah): ");
        try {
            long nominal = Long.parseLong(inputNominal);
            String idBayar = "BYR" + urutPembayaran;
            PesananLaundry baru = pesanan.bayar(idBayar, nominal, Instant.now());
            daftarPesanan.set(indeks, baru);
            urutPembayaran++;
            System.out.printf("[OK] Pembayaran %s tercatat! Status pesanan: %s%n",
                    idBayar, baru.getStatus().getLabel());
        } catch (NumberFormatException e) {
            System.out.println("[DITOLAK] Nominal harus berupa bilangan bulat.");
        } catch (RuntimeException e) {
            System.out.println("[DITOLAK] " + e.getMessage());
        }
    }

    private Pelanggan pilihPelanggan() {
        if (daftarPelanggan.isEmpty()) {
            System.out.println("[!] Tambah pelanggan terlebih dahulu (menu 1).");
            return null;
        }
        System.out.println("Pilih Pelanggan:");
        for (int i = 0; i < daftarPelanggan.size(); i++) {
            Pelanggan p = daftarPelanggan.get(i);
            System.out.printf("%d. %s - %s (%s)%n", i + 1, p.getId(), p.getNama(), p.getNoTelp());
        }
        String pilih = bacaBaris("Nomor pelanggan: ");
        try {
            int idx = Integer.parseInt(pilih) - 1;
            if (idx < 0 || idx >= daftarPelanggan.size()) {
                System.out.println("[!] Nomor pelanggan di luar daftar.");
                return null;
            }
            return daftarPelanggan.get(idx);
        } catch (NumberFormatException e) {
            System.out.println("[!] Masukkan angka nomor urut pelanggan.");
            return null;
        }
    }

    private LayananLaundry pilihLayanan() {
        String pilih = bacaBaris("Nomor layanan: ");
        try {
            int idx = Integer.parseInt(pilih) - 1;
            if (idx < 0 || idx >= katalogLayanan.size()) {
                System.out.println("[!] Nomor layanan tidak valid.");
                return null;
            }
            return katalogLayanan.get(idx);
        } catch (NumberFormatException e) {
            System.out.println("[!] Masukkan angka nomor layanan.");
            return null;
        }
    }

    private int pilihIndeksPesanan() {
        if (daftarPesanan.isEmpty()) {
            System.out.println("(Belum ada pesanan.)");
            return -1;
        }
        for (int i = 0; i < daftarPesanan.size(); i++) {
            PesananLaundry p = daftarPesanan.get(i);
            System.out.printf("%d. %s | %s | %s | Rp%,d | Lunas: %s%n",
                    i + 1, p.getId(), p.getPelanggan().getNama(),
                    p.getStatus().getLabel(), p.getTotal(), p.isLunas() ? "YA" : "BELUM");
        }
        String pilih = bacaBaris("Nomor urut pesanan: ");
        try {
            int idx = Integer.parseInt(pilih) - 1;
            if (idx < 0 || idx >= daftarPesanan.size()) {
                System.out.println("[!] Nomor pesanan di luar daftar.");
                return -1;
            }
            return idx;
        } catch (NumberFormatException e) {
            System.out.println("[!] Masukkan angka nomor urut pesanan.");
            return -1;
        }
    }

    private double parseAngka(String teks) {
        if (teks.isEmpty()) {
            throw new IllegalArgumentException("Jumlah wajib diisi.");
        }
        try {
            return Double.parseDouble(teks.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Format angka tidak valid.");
        }
    }

    private String bacaBaris(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
