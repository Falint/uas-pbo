package id.ac.laundry.model;

import java.math.BigDecimal;

public final class LayananSatuan extends LayananLaundry {
    public LayananSatuan(String nama, long tarif) { super(nama, tarif); }

    @Override
    public String getJenis() { return "SATUAN"; }

    @Override
    public String getSatuan() { return "pcs"; }

    @Override
    public long hitungBiaya(BigDecimal jumlah) {
        BigDecimal banyak = jumlahPositif(jumlah);
        if (banyak.scale() > 0) {
            throw new IllegalArgumentException("Jumlah satuan harus bilangan bulat positif.");
        }
        return kalikanTarif(banyak);
    }
}
