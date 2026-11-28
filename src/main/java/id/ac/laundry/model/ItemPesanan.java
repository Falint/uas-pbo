package id.ac.laundry.model;

import java.math.BigDecimal;
import java.util.Objects;

public final class ItemPesanan {
    private final LayananLaundry layanan;
    private final BigDecimal jumlah;
    private final long subtotal;

    public ItemPesanan(LayananLaundry layanan, BigDecimal jumlah) {
        this.layanan = Objects.requireNonNull(layanan, "Layanan wajib dipilih.");
        this.subtotal = layanan.hitungBiaya(jumlah);
        this.jumlah = jumlah.stripTrailingZeros();
    }

    public LayananLaundry getLayanan() { return layanan; }
    public BigDecimal getJumlah() { return jumlah; }
    public long getSubtotal() { return subtotal; }
}
