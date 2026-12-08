package id.ac.laundry.model;

public enum StatusPesanan {
  DITERIMA("Diterima"), DIPROSES("Diproses"),
  SIAP_DIAMBIL("Siap Diambil"), SELESAI("Selesai");

  private final String label;

  StatusPesanan(String label) {
    this.label = label;
  }

  public String getLabel() {
    // Kembalikan nilai ini kepada kode yang memanggil method.
    return label;
  }
}
