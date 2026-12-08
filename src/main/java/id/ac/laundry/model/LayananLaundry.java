package id.ac.laundry.model;

/**
 * LayananLaundry
 */
public abstract class LayananLaundry {

  private final String nama;
  private final long tarif;

  protected LayananLaundry(String nama, long tarif) {
    if (nama == null || nama.isBlank()) {
      throw new IllegalArgumentException("Nama Tidak Boleh Kosong!");
    }

    if (tarif <= 0) {
      throw new IllegalArgumentException("Tarif Harus Lebih Dari Nol!");
    }

    this.nama = nama;
    this.tarif = tarif;
  }

  public final String getNama() {
    return nama;
  }

  public final long getTarif() {
    return tarif;
  }

  public abstract String getJenis();

  public abstract String getSatuan();

  public abstract long hitungBiaya(double jumlah);

  protected final double jumlahPositif(double jumlah) {
    if (Double.isNaN(jumlah) || Double.isInfinite(jumlah) || jumlah <= 0) {
      throw new IllegalArgumentException("Berat Harus Diatas Nol!");
    }
    return jumlah;
  }

  protected final long hasilTarif(double jumlah) {
    return Math.round(jumlah * tarif);
  }

}
