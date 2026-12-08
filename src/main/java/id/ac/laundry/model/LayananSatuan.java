package id.ac.laundry.model;

/**
 * LayananSatuan
 */
public class LayananSatuan extends LayananLaundry {

  public LayananSatuan(String nama, long tarif) {
    super(nama, tarif);
  }

  @Override
  public String getJenis() {
    return "SATUAN";
  }

  @Override
  public String getSatuan() {
    return "pcs";
  }

  @Override
  public long hitungBiaya(double jumlah) {
    double banyak = jumlahPositif(jumlah);

    if (banyak % 1 != 0) {
      throw new IllegalArgumentException("Jumlah Satuan Harus Bilangan Bulat!");
    }

    return hasilTarif(banyak);
  }

}
