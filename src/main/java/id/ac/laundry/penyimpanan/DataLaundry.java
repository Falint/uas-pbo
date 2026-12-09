package id.ac.laundry.penyimpanan;

import id.ac.laundry.model.Pelanggan;
import id.ac.laundry.model.PesananLaundry;
import java.util.List;


public final class DataLaundry {

  private final List<Pelanggan> pelanggan;
  private final List<PesananLaundry> pesanan;

  public DataLaundry(List<Pelanggan> pelanggan, List<PesananLaundry> pesanan) {
    this.pelanggan = List.copyOf(pelanggan);
    this.pesanan = List.copyOf(pesanan);
  }

  public static DataLaundry kosong() {
    return new DataLaundry(List.of(), List.of());
  }

  public List<Pelanggan> getPelanggan() {
    return pelanggan;
  }

  public List<PesananLaundry> getPesanan() {
    return pesanan;
  }
}
