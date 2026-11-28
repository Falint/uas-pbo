package id.ac.laundry.model;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class PesananLaundry {
    private final UUID id;
    private final Pelanggan pelanggan;
    private final List<ItemPesanan> items;
    private final Instant waktu;
    private final StatusPesanan status;
    private final Pembayaran pembayaran;
    private final long total;

    public PesananLaundry(UUID id, Pelanggan pelanggan, List<ItemPesanan> items, Instant waktu) {
        this(id, pelanggan, items, waktu, StatusPesanan.DITERIMA, null);
    }

    private PesananLaundry(UUID id, Pelanggan pelanggan, List<ItemPesanan> items, Instant waktu,
                           StatusPesanan status, Pembayaran pembayaran) {
        this.id = Objects.requireNonNull(id, "ID pesanan wajib diisi.");
        this.pelanggan = Objects.requireNonNull(pelanggan, "Pelanggan wajib dipilih.");
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Pesanan harus memiliki minimal satu item.");
        }
        this.items = List.copyOf(items);
        this.waktu = Objects.requireNonNull(waktu, "Waktu pesanan wajib diisi.");
        this.status = Objects.requireNonNull(status, "Status wajib diisi.");
        this.total = hitungTotal(this.items);
        if (pembayaran != null && (pembayaran.getNominal() != total
                || pembayaran.getWaktu().isBefore(waktu))) {
            throw new IllegalArgumentException("Pembayaran tidak sesuai total atau waktu pesanan.");
        }
        if (status == StatusPesanan.SELESAI && pembayaran == null) {
            throw new IllegalArgumentException("Pesanan selesai harus sudah lunas.");
        }
        this.pembayaran = pembayaran;
    }

    public static long hitungTotal(List<ItemPesanan> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Pesanan harus memiliki minimal satu item.");
        }
        long jumlah = 0;
        try {
            for (ItemPesanan item : items) {
                jumlah = Math.addExact(jumlah, item.getSubtotal());
            }
        } catch (ArithmeticException error) {
            throw new IllegalArgumentException("Total pesanan melebihi batas nominal.", error);
        }
        return jumlah;
    }

    public static PesananLaundry pulihkan(UUID id, Pelanggan pelanggan, List<ItemPesanan> items,
                                          Instant waktu, StatusPesanan status, Pembayaran pembayaran) {
        return new PesananLaundry(id, pelanggan, items, waktu, status, pembayaran);
    }

    public PesananLaundry proses() {
        pastikanStatus(StatusPesanan.DITERIMA);
        return salin(StatusPesanan.DIPROSES, pembayaran);
    }

    public PesananLaundry siapkan() {
        pastikanStatus(StatusPesanan.DIPROSES);
        return salin(StatusPesanan.SIAP_DIAMBIL, pembayaran);
    }

    public PesananLaundry selesaikan() {
        pastikanStatus(StatusPesanan.SIAP_DIAMBIL);
        if (pembayaran == null) {
            throw new IllegalStateException("Pesanan harus lunas sebelum diambil.");
        }
        return salin(StatusPesanan.SELESAI, pembayaran);
    }

    public PesananLaundry bayar(long nominal, Instant waktuBayar) {
        if (pembayaran != null) {
            throw new IllegalStateException("Pesanan ini sudah lunas.");
        }
        if (nominal != total) {
            throw new IllegalArgumentException("Pembayaran harus tepat sebesar total pesanan.");
        }
        return salin(status, new Pembayaran(UUID.randomUUID(), nominal, waktuBayar));
    }

    private void pastikanStatus(StatusPesanan diharapkan) {
        if (status != diharapkan) {
            throw new IllegalStateException("Tindakan tidak sesuai status pesanan saat ini: " + status + ".");
        }
    }

    private PesananLaundry salin(StatusPesanan statusBaru, Pembayaran pembayaranBaru) {
        return new PesananLaundry(id, pelanggan, items, waktu, statusBaru, pembayaranBaru);
    }

    public UUID getId() { return id; }
    public Pelanggan getPelanggan() { return pelanggan; }
    public List<ItemPesanan> getItems() { return items; }
    public Instant getWaktu() { return waktu; }
    public StatusPesanan getStatus() { return status; }
    public Optional<Pembayaran> getPembayaran() { return Optional.ofNullable(pembayaran); }
    public long getTotal() { return total; }
}
