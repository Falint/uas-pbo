package id.ac.laundry.model;

public final class ItemPesanan {

  private final LayananLaundry layanan;
  private final double jumlah;
  private final long subtotal;

  public ItemPesanan(LayananLaundry layanan, double jumlah, long subtotal) {
    if (layanan == null) {
      throw new IllegalArgumentException("Layanan Wajib Dipilih!");
    }
    this.layanan = layanan;
    this.jumlah = jumlah;
    this.subtotal = subtotal;
  }

  public LayananLaundry getLayanan() {
    return layanan;
  }

  public double getJumlah() {
    return jumlah;
  }

  public long getSubtotal() {
    return subtotal;
  }
}
