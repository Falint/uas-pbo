package id.ac.laundry.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public abstract class LayananLaundry {
    private final String nama;
    private final long tarif;

    protected LayananLaundry(String nama, long tarif) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama layanan wajib diisi.");
        }
        if (tarif <= 0) {
            throw new IllegalArgumentException("Tarif harus lebih dari nol.");
        }
        this.nama = nama.trim();
        this.tarif = tarif;
    }

    public final String getNama() { return nama; }
    public final long getTarif() { return tarif; }
    public abstract String getJenis();
    public abstract String getSatuan();

    /** Jumlah mengikuti satuan layanan; implementasi menolak jumlah yang tidak sah. */
    public abstract long hitungBiaya(BigDecimal jumlah);

    protected final BigDecimal jumlahPositif(BigDecimal jumlah) {
        if (jumlah == null || jumlah.signum() <= 0) {
            throw new IllegalArgumentException("Berat/jumlah harus lebih dari nol.");
        }
        return jumlah.stripTrailingZeros();
    }

    protected final long kalikanTarif(BigDecimal jumlah) {
        try {
            return jumlah.multiply(BigDecimal.valueOf(tarif))
                    .setScale(0, RoundingMode.HALF_UP).longValueExact();
        } catch (ArithmeticException error) {
            throw new IllegalArgumentException("Biaya melebihi batas nominal yang didukung.", error);
        }
    }

    @Override
    public final String toString() { return nama + " (" + getSatuan() + ")"; }
}
