package id.ac.laundry.model;

import java.util.Objects;
import java.util.UUID;

public final class Pelanggan {
    private final UUID id;
    private final String nama;
    private final String telepon;

    public Pelanggan(UUID id, String nama, String telepon) {
        this.id = Objects.requireNonNull(id, "ID pelanggan wajib diisi.");
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        }
        if (telepon == null || !telepon.trim().matches("\\+?[0-9]{8,15}")) {
            throw new IllegalArgumentException("Telepon harus berisi 8–15 digit, dengan + opsional di awal.");
        }
        this.nama = nama.trim();
        this.telepon = telepon.trim();
    }

    public UUID getId() { return id; }
    public String getNama() { return nama; }
    public String getTelepon() { return telepon; }

    @Override
    public String toString() { return nama + " — " + telepon; }
}
