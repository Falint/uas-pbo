package id.ac.laundry.penyimpanan;

import id.ac.laundry.model.Pelanggan;
import id.ac.laundry.model.PesananLaundry;

import java.util.List;

public record DataLaundry(List<Pelanggan> pelanggan, List<PesananLaundry> pesanan) {
    public DataLaundry {
        pelanggan = List.copyOf(pelanggan);
        pesanan = List.copyOf(pesanan);
    }

    public static DataLaundry kosong() { return new DataLaundry(List.of(), List.of()); }
}
