package id.ac.laundry.service;

import id.ac.laundry.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.time.Instant;

public final class PengelolaLaundry {

  private final List<Pelanggan> pelanggan = new ArrayList<>();
  private final List<PesananLaundry> pesanan = new ArrayList<>();
  private final List<LayananLaundry> layanan = List.of(
      new LayananKiloan("Cuci, Kering, Setrika", 7000),
      new LayananSatuan("Selimut", 15000));
  private int urutanPembayaran = 0;

  public PengelolaLaundry() {
    pelanggan.add(new Pelanggan("PLG1", "Tenyom", "081234567899"));
    pelanggan.add(new Pelanggan("PLG2", "Ler", "08998765432"));
    ItemPesanan contoh = new ItemPesanan(layanan.get(0), 2.0);
    pesanan.add(new PesananLaundry("PES1", pelanggan.get(0), List.of(contoh), Instant.now()));
  }

  public List<LayananLaundry> getLayanan() {
    return layanan;
  }

  public List<Pelanggan> cariPelanggan(String pencarian) {
    List<Pelanggan> hasil = new ArrayList<>();
    String kata = rapikan(pencarian);
    for (Pelanggan item : pelanggan) {
      if (cocok(item.getNama(), kata) || cocok(item.getNoTelp(), kata) || cocok(item.getId(), kata)) {
        hasil.add(item);
      }
    }
    return hasil;
  }

  public Pelanggan tambahPelanggan(String nama, String noTelp) {
    Pelanggan baru = new Pelanggan("PLG" + (pelanggan.size() + 1), nama, noTelp);
    pelanggan.add(baru);
    return baru;
  }

  public List<PesananLaundry> cariPesanan(String pencarian) {
    List<PesananLaundry> hasil = new ArrayList<>();
    String kata = rapikan(pencarian);
    for (PesananLaundry item : pesanan) {
      Pelanggan pemilik = item.getPelanggan();
      if (cocok(item.getId(), kata) || cocok(pemilik.getNama(), kata) || cocok(pemilik.getNoTelp(), kata)) {
        hasil.add(item);
      }
    }
    return hasil;
  }

  public PesananLaundry buatPesanan(String pelangganId, List<ItemPesanan> items) {
    Pelanggan pemilik = null;
    for (Pelanggan item : pelanggan) {
      if (item.getId().equals(pelangganId)) {
        pemilik = item;
        break;
      }
    }

    if (pemilik == null) {
      throw new IllegalArgumentException("Pelanggan Tidak Ditemukan!");
    }

    PesananLaundry baru = new PesananLaundry("PES" + (pesanan.size() + 1), pemilik, items, Instant.now());
    pesanan.add(baru);
    return baru;
  }

  public PesananLaundry prosesPesanan(String id) {
    PesananLaundry lama = cariIdPesanan(id);
    return gantiPesanan(lama, lama.proses());
  }

  public PesananLaundry siapkanPesanan(String id) {
    PesananLaundry lama = cariIdPesanan(id);
    return gantiPesanan(lama, lama.siapkan());
  }

  public PesananLaundry selesaikanPesanan(String id) {
    PesananLaundry lama = cariIdPesanan(id);
    return gantiPesanan(lama, lama.selesaikan());
  }

  public PesananLaundry bayarPesanan(String id, long nominal) {
    PesananLaundry lama = cariIdPesanan(id);
    urutanPembayaran++;
    String idBayar = "BYR" + urutanPembayaran;
    return gantiPesanan(lama, lama.bayar(idBayar, nominal, Instant.now()));
  }

  private PesananLaundry cariIdPesanan(String id) {
    for (PesananLaundry item : pesanan) {
      if (item.getId().equals(id)) {
        return item;
      }
    }
    throw new IllegalArgumentException("Pesanan Tidak Ditemukan!!");
  }

  private PesananLaundry gantiPesanan(PesananLaundry lama, PesananLaundry baru) {
    pesanan.set(pesanan.indexOf(lama), baru);
    return baru;
  }

  private String rapikan(String kalimat) {
    return kalimat == null ? "" : kalimat.trim().toLowerCase(Locale.ROOT);
  }

  private boolean cocok(String kalimat, String kataKunci) {
    return kalimat.toLowerCase(Locale.ROOT).contains(kataKunci);
  }
}
