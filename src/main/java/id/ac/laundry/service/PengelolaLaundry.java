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
import java.util.Objects;
import java.util.UUID;
import java.util.function.UnaryOperator;

public final class PengelolaLaundry {
    private final PenyimpananLaundry penyimpanan;
    private DataLaundry data;
    private final List<LayananLaundry> layanan = List.of(
            new LayananKiloan("Cuci, kering, setrika", 7_000),
            new LayananSatuan("Selimut", 20_000));

    public PengelolaLaundry(PenyimpananLaundry penyimpanan) throws IOException {
        this.penyimpanan = Objects.requireNonNull(penyimpanan);
        DataLaundry awal = penyimpanan.muat();
        validasiData(awal);
        data = awal;
    }

    private void validasiData(DataLaundry awal) throws IOException {
        var pelanggan = new HashMap<UUID, Pelanggan>();
        for (Pelanggan orang : awal.pelanggan()) {
            if (pelanggan.putIfAbsent(orang.getId(), orang) != null) {
                throw new IOException("ID pelanggan duplikat dalam penyimpanan.");
            }
        }
        var pesanan = new HashSet<UUID>();
        var pembayaran = new HashSet<UUID>();
        for (PesananLaundry order : awal.pesanan()) {
            Pelanggan orang = pelanggan.get(order.getPelanggan().getId());
            if (orang != order.getPelanggan() || !pesanan.add(order.getId())) {
                throw new IOException("Referensi pelanggan atau ID pesanan tidak valid.");
            }
            if (order.getPembayaran().isPresent()
                    && !pembayaran.add(order.getPembayaran().orElseThrow().getId())) {
                throw new IOException("ID pembayaran duplikat dalam penyimpanan.");
            }
        }
    }

    public List<LayananLaundry> getLayanan() { return layanan; }

    public List<Pelanggan> cariPelanggan(String query) {
        String q = kataKunci(query);
        return data.pelanggan().stream().filter(p -> cocok(p.getNama(), q)
                || cocok(p.getTelepon(), q) || cocok(p.getId().toString(), q)).toList();
    }

    public List<PesananLaundry> cariPesanan(String query) {
        String q = kataKunci(query);
        return data.pesanan().stream().filter(p -> cocok(p.getId().toString(), q)
                || cocok(p.getPelanggan().getNama(), q)
                || cocok(p.getPelanggan().getTelepon(), q)).toList();
    }

    public Pelanggan tambahPelanggan(String nama, String telepon) throws IOException {
        Pelanggan orang = new Pelanggan(UUID.randomUUID(), nama, telepon);
        var baru = new ArrayList<>(data.pelanggan());
        baru.add(orang);
        terapkan(new DataLaundry(baru, data.pesanan()));
        return orang;
    }

    public PesananLaundry buatPesanan(UUID pelangganId, List<ItemPesanan> items) throws IOException {
        Pelanggan orang = data.pelanggan().stream().filter(p -> p.getId().equals(pelangganId))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Pelanggan tidak ditemukan."));
        PesananLaundry pesanan = new PesananLaundry(UUID.randomUUID(), orang, items, Instant.now());
        var baru = new ArrayList<>(data.pesanan());
        baru.add(pesanan);
        terapkan(new DataLaundry(data.pelanggan(), baru));
        return pesanan;
    }

    public PesananLaundry prosesPesanan(UUID id) throws IOException { return ubah(id, PesananLaundry::proses); }
    public PesananLaundry siapkanPesanan(UUID id) throws IOException { return ubah(id, PesananLaundry::siapkan); }
    public PesananLaundry selesaikanPesanan(UUID id) throws IOException { return ubah(id, PesananLaundry::selesaikan); }
    public PesananLaundry bayarPesanan(UUID id, long nominal) throws IOException {
        return ubah(id, p -> p.bayar(nominal, Instant.now()));
    }

    private PesananLaundry ubah(UUID id, UnaryOperator<PesananLaundry> tindakan) throws IOException {
        var baru = new ArrayList<>(data.pesanan());
        for (int i = 0; i < baru.size(); i++) {
            if (baru.get(i).getId().equals(id)) {
                PesananLaundry hasil = tindakan.apply(baru.get(i));
                baru.set(i, hasil);
                terapkan(new DataLaundry(data.pelanggan(), baru));
                return hasil;
            }
        }
        throw new IllegalArgumentException("Pesanan tidak ditemukan.");
    }

    private void terapkan(DataLaundry kandidat) throws IOException {
        penyimpanan.simpan(kandidat);
        data = kandidat;
    }

    private String kataKunci(String query) { return query == null ? "" : query.trim().toLowerCase(Locale.ROOT); }
    private boolean cocok(String teks, String query) { return teks.toLowerCase(Locale.ROOT).contains(query); }
}
