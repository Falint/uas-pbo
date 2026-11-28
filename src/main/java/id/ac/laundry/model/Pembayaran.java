package id.ac.laundry.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Pembayaran {
    private final UUID id;
    private final long nominal;
    private final Instant waktu;

    public Pembayaran(UUID id, long nominal, Instant waktu) {
        this.id = Objects.requireNonNull(id, "ID pembayaran wajib diisi.");
        if (nominal <= 0) {
            throw new IllegalArgumentException("Nominal pembayaran harus lebih dari nol.");
        }
        this.nominal = nominal;
        this.waktu = Objects.requireNonNull(waktu, "Waktu pembayaran wajib diisi.");
    }

    public UUID getId() { return id; }
    public long getNominal() { return nominal; }
    public Instant getWaktu() { return waktu; }
}
