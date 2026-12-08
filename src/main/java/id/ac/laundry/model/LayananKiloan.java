package id.ac.laundry.model;

/**
 * LayananKiloan
 */
public final class LayananKiloan extends LayananLaundry {

  public LayananKiloan(String nama, long tarif) {
    super(nama, tarif);
  }

  @Override
  public String getJenis() {
    return "KILOAN";
  }

  @Override
  public String getSatuan() {
    return "kg";
  }

  @Override
  public long hitungBiaya(double jumlah) {
    double berat = jumlahPositif(jumlah);

    // Cek minimal 1 kg dan maksimal 2 angka di belakang koma
    if (berat < 1.0 || Math.round(berat * 100.0) != berat * 100.0) {
      throw new IllegalArgumentException("Berat minimal 1 kg dan maksimal dua angka desimal.");
    }

    return hasilTarif(berat);
  }

}
