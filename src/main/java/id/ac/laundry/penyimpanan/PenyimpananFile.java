package id.ac.laundry.penyimpanan;

import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import id.ac.laundry.model.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;

public final class PenyimpananFile implements PenyimpananLaundry {
    private final Path berkas;
    private final FileChannel kanal;
    private final FileLock kunci;
    private final JsonMapper mapper = JsonMapper.builder()
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .build();

    public PenyimpananFile(Path direktori) throws IOException {
        Path lokasi = direktori.toAbsolutePath().normalize();
        Files.createDirectories(lokasi);
        berkas = lokasi.resolve("laundry.json");
        kanal = FileChannel.open(lokasi.resolve("laundry.lock"),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        FileLock hasil;
        try {
            hasil = kanal.tryLock();
        } catch (IOException | OverlappingFileLockException error) {
            kanal.close();
            throw new IOException("Direktori data sedang dipakai aplikasi lain: " + lokasi, error);
        }
        if (hasil == null) {
            kanal.close();
            throw new IOException("Direktori data sedang dipakai aplikasi lain: " + lokasi);
        }
        kunci = hasil;
    }

    @Override
    public DataLaundry muat() throws IOException {
        pastikanTerbuka();
        if (Files.notExists(berkas)) {
            return DataLaundry.kosong();
        }
        try {
            BerkasData data = mapper.readValue(berkas.toFile(), BerkasData.class);
            if (data == null || data.versi() != 1 || data.pelanggan() == null || data.pesanan() == null) {
                throw new IllegalArgumentException("Struktur atau versi data tidak didukung.");
            }
            var pelanggan = new LinkedHashMap<UUID, Pelanggan>();
            for (PelangganData orang : data.pelanggan()) {
                Pelanggan hasil = new Pelanggan(orang.id(), orang.nama(), orang.telepon());
                if (pelanggan.putIfAbsent(hasil.getId(), hasil) != null) {
                    throw new IllegalArgumentException("ID pelanggan duplikat.");
                }
            }
            var pesanan = new LinkedHashMap<UUID, PesananLaundry>();
            var idPembayaran = new java.util.HashSet<UUID>();
            for (PesananData order : data.pesanan()) {
                Pelanggan orang = pelanggan.get(order.pelangganId());
                if (orang == null) {
                    throw new IllegalArgumentException("Referensi pelanggan tidak ditemukan.");
                }
                var items = new ArrayList<ItemPesanan>();
                for (ItemData item : order.items()) {
                    LayananLaundry layanan = switch (item.jenis()) {
                        case "KILOAN" -> new LayananKiloan(item.nama(), item.tarif());
                        case "SATUAN" -> new LayananSatuan(item.nama(), item.tarif());
                        default -> throw new IllegalArgumentException("Jenis layanan tidak dikenal.");
                    };
                    items.add(new ItemPesanan(layanan, item.jumlah()));
                }
                Pembayaran bayar = order.pembayaran() == null ? null : new Pembayaran(
                        order.pembayaran().id(), order.pembayaran().nominal(),
                        Instant.parse(order.pembayaran().waktu()));
                if (bayar != null && !idPembayaran.add(bayar.getId())) {
                    throw new IllegalArgumentException("ID pembayaran duplikat.");
                }
                PesananLaundry hasil = PesananLaundry.pulihkan(order.id(), orang, items,
                        Instant.parse(order.waktu()), StatusPesanan.valueOf(order.status()), bayar);
                if (pesanan.putIfAbsent(hasil.getId(), hasil) != null) {
                    throw new IllegalArgumentException("ID pesanan duplikat.");
                }
            }
            return new DataLaundry(new ArrayList<>(pelanggan.values()), new ArrayList<>(pesanan.values()));
        } catch (IOException | RuntimeException error) {
            throw new IOException("Data tidak bisa dibaca atau tidak valid: " + berkas
                    + ". File lama tidak diubah. " + error.getMessage(), error);
        }
    }

    @Override
    public void simpan(DataLaundry data) throws IOException {
        pastikanTerbuka();
        var pelanggan = data.pelanggan().stream().map(p ->
                new PelangganData(p.getId(), p.getNama(), p.getTelepon())).toList();
        var pesanan = data.pesanan().stream().map(p -> new PesananData(
                p.getId(), p.getPelanggan().getId(), p.getWaktu().toString(), p.getStatus().name(),
                p.getItems().stream().map(i -> new ItemData(i.getLayanan().getJenis(),
                        i.getLayanan().getNama(), i.getLayanan().getTarif(), i.getJumlah())).toList(),
                p.getPembayaran().map(b -> new PembayaranData(b.getId(), b.getNominal(),
                        b.getWaktu().toString())).orElse(null))).toList();

        Path sementara = Files.createTempFile(berkas.getParent(), "laundry-", ".tmp");
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(sementara.toFile(),
                    new BerkasData(1, pelanggan, pesanan));
            try (FileChannel output = FileChannel.open(sementara, StandardOpenOption.WRITE)) {
                output.force(true);
            }
            Files.move(sementara, berkas, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(sementara);
        }
    }

    private void pastikanTerbuka() throws IOException {
        if (!kanal.isOpen()) {
            throw new IOException("Penyimpanan sudah ditutup.");
        }
    }

    @Override
    public void close() throws IOException {
        try {
            if (kunci.isValid()) {
                kunci.release();
            }
        } finally {
            kanal.close();
        }
    }

    public record BerkasData(int versi, List<PelangganData> pelanggan, List<PesananData> pesanan) {}
    public record PelangganData(UUID id, String nama, String telepon) {}
    public record ItemData(String jenis, String nama, long tarif, BigDecimal jumlah) {}
    public record PembayaranData(UUID id, long nominal, String waktu) {}
    public record PesananData(UUID id, UUID pelangganId, String waktu, String status,
                              List<ItemData> items, PembayaranData pembayaran) {}
}
