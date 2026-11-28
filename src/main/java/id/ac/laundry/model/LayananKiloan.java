package id.ac.laundry.model;

import java.math.BigDecimal;

public final class LayananKiloan extends LayananLaundry {
    public LayananKiloan(String nama, long tarif) { super(nama, tarif); }

    @Override
    public String getJenis() { return "KILOAN"; }

    @Override
    public String getSatuan() { return "kg"; }

    @Override
    public long hitungBiaya(BigDecimal jumlah) {
        BigDecimal berat = jumlahPositif(jumlah);
        if (berat.compareTo(BigDecimal.ONE) < 0 || berat.scale() > 2) {
            throw new IllegalArgumentException("Berat minimal 1 kg dan maksimal dua angka desimal.");
        }
        return kalikanTarif(berat);
    }
}
