package id.ac.laundry.service;

import id.ac.laundry.model.ItemPesanan;
import id.ac.laundry.model.LayananKiloan;
import id.ac.laundry.model.LayananLaundry;
import id.ac.laundry.model.LayananSatuan;
import id.ac.laundry.model.Pelanggan;
import id.ac.laundry.model.PesananLaundry;
import id.ac.laundry.penyimpanan.DataLaundry;
import id.ac.laundry.penyimpanan.PenyimpananLaundry;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Service koordinasi utama manajemen laundry yang bergantung pada abstraksi PenyimpananLaundry (DIP).
 */
public final class PengelolaLaundry {

  private static final List<LayananLaundry> KATALOG_LAYANAN = List.of(
      new LayananKiloan("Cuci Kering Lipat", 7_000),
      new LayananSatuan("Selimut", 20_000)
  );

  private final PenyimpananLaundry penyimpanan;
  private DataLaundry dataAktif;

  public PengelolaLaundry(PenyimpananLaundry penyimpanan) throws IOException {
    if (penyimpanan == null) {
      throw new IllegalArgumentException("Penyimpanan laundry wajib diisi.");
    }
    this.penyimpanan = penyimpanan;
    DataLaundry dataAwal = penyimpanan.muat();
    validasiIntegritas(dataAwal);
    this.dataAktif = dataAwal;
  }

  private static void validasiIntegritas(DataLaundry data) throws IOException {
    if (data == null) {
      throw new IOException("Data awal dari penyimpanan tidak boleh null.");
    }

    Map<String, Pelanggan> petaPelanggan = new HashMap<>();
    for (Pelanggan p : data.getPelanggan()) {
      if (petaPelanggan.putIfAbsent(p.getId(), p) != null) {
        throw new IllegalArgumentException("ID pelanggan duplikat ditemukan: " + p.getId());
      }
    }

    Set<String> idPesananTerpakai = new HashSet<>();
    Set<String> idPembayaranTerpakai = new HashSet<>();
    for (PesananLaundry ps : data.getPesanan()) {
      if (!idPesananTerpakai.add(ps.getId())) {
        throw new IllegalArgumentException("ID pesanan duplikat ditemukan: " + ps.getId());
      }
      String pelangganId = ps.getPelanggan().getId();
      if (!petaPelanggan.containsKey(pelangganId)) {
        throw new IllegalArgumentException(
            "Pelanggan dengan ID '" + pelangganId + "' tidak ditemukan untuk pesanan '" + ps.getId() + "'.");
      }
      if (ps.getPembayaran() != null && !idPembayaranTerpakai.add(ps.getPembayaran().getId())) {
        throw new IllegalArgumentException(
            "ID pembayaran duplikat ditemukan: " + ps.getPembayaran().getId());
      }
    }
  }

  public List<LayananLaundry> getLayanan() {
    return KATALOG_LAYANAN;
  }

  public List<Pelanggan> getPelanggan() {
    return dataAktif.getPelanggan();
  }

  public List<PesananLaundry> getPesanan() {
    return dataAktif.getPesanan();
  }

  public List<Pelanggan> cariPelanggan(String kataKunci) {
    if (kataKunci == null || kataKunci.isBlank()) {
      return new ArrayList<>(dataAktif.getPelanggan());
    }
    String kunci = kataKunci.trim().toLowerCase(Locale.ROOT);
    List<Pelanggan> hasil = new ArrayList<>();
    for (Pelanggan p : dataAktif.getPelanggan()) {
      if (p.getId().toLowerCase(Locale.ROOT).contains(kunci)
          || p.getNama().toLowerCase(Locale.ROOT).contains(kunci)
          || p.getNoTelp().toLowerCase(Locale.ROOT).contains(kunci)) {
        hasil.add(p);
      }
    }
    return hasil;
  }

  public List<PesananLaundry> cariPesanan(String kataKunci) {
    if (kataKunci == null || kataKunci.isBlank()) {
      return new ArrayList<>(dataAktif.getPesanan());
    }
    String kunci = kataKunci.trim().toLowerCase(Locale.ROOT);
    List<PesananLaundry> hasil = new ArrayList<>();
    for (PesananLaundry p : dataAktif.getPesanan()) {
      Pelanggan pelanggan = p.getPelanggan();
      if (p.getId().toLowerCase(Locale.ROOT).contains(kunci)
          || pelanggan.getId().toLowerCase(Locale.ROOT).contains(kunci)
          || pelanggan.getNama().toLowerCase(Locale.ROOT).contains(kunci)
          || pelanggan.getNoTelp().toLowerCase(Locale.ROOT).contains(kunci)
          || p.getStatus().getLabel().toLowerCase(Locale.ROOT).contains(kunci)
          || p.getStatus().name().toLowerCase(Locale.ROOT).contains(kunci)) {
        hasil.add(p);
      }
    }
    return hasil;
  }

  public PesananLaundry cariPesananDenganId(String idPesanan) {
    if (idPesanan == null || idPesanan.isBlank()) {
      return null;
    }
    String kunci = idPesanan.trim();
    for (PesananLaundry p : dataAktif.getPesanan()) {
      if (p.getId().equalsIgnoreCase(kunci)) {
        return p;
      }
    }
    return null;
  }

  public String idPelangganBaru() {
    Set<String> terpakai = new HashSet<>();
    for (Pelanggan p : dataAktif.getPelanggan()) {
      terpakai.add(p.getId().toUpperCase(Locale.ROOT));
    }
    return hasilkanIdBerikutnya("PLG", terpakai);
  }

  public String idPesananBaru() {
    Set<String> terpakai = new HashSet<>();
    for (PesananLaundry p : dataAktif.getPesanan()) {
      terpakai.add(p.getId().toUpperCase(Locale.ROOT));
    }
    return hasilkanIdBerikutnya("PES", terpakai);
  }

  public String idPembayaranBaru() {
    Set<String> terpakai = new HashSet<>();
    for (PesananLaundry p : dataAktif.getPesanan()) {
      if (p.getPembayaran() != null) {
        terpakai.add(p.getPembayaran().getId().toUpperCase(Locale.ROOT));
      }
    }
    return hasilkanIdBerikutnya("BYR", terpakai);
  }

  private static String hasilkanIdBerikutnya(String prefix, Set<String> terpakai) {
    int nomorTertinggi = 0;
    for (String id : terpakai) {
      if (id.startsWith(prefix)) {
        String sisa = id.substring(prefix.length());
        if (!sisa.isEmpty()) {
          try {
            int nomor = Integer.parseInt(sisa);
            if (nomor > nomorTertinggi) {
              nomorTertinggi = nomor;
            }
          } catch (NumberFormatException ignored) {
            // Abaikan ID dengan suffix non-angka
          }
        }
      }
    }

    int kandidatNomor = nomorTertinggi + 1;
    String kandidat = prefix + kandidatNomor;
    while (terpakai.contains(kandidat)) {
      kandidatNomor++;
      kandidat = prefix + kandidatNomor;
    }
    return kandidat;
  }

  private void terapkan(DataLaundry dataBaru) throws IOException {
    penyimpanan.simpan(dataBaru);
    this.dataAktif = dataBaru;
  }

  public Pelanggan tambahPelanggan(String nama, String noTelp) throws IOException {
    return tambahPelanggan(idPelangganBaru(), nama, noTelp);
  }

  public Pelanggan tambahPelanggan(String id, String nama, String noTelp) throws IOException {
    Pelanggan pelangganBaru = new Pelanggan(id, nama, noTelp);
    for (Pelanggan p : dataAktif.getPelanggan()) {
      if (p.getId().equalsIgnoreCase(pelangganBaru.getId())) {
        throw new IllegalArgumentException("ID pelanggan sudah digunakan: " + pelangganBaru.getId());
      }
    }

    List<Pelanggan> daftarPelangganBaru = new ArrayList<>(dataAktif.getPelanggan());
    daftarPelangganBaru.add(pelangganBaru);
    terapkan(new DataLaundry(daftarPelangganBaru, dataAktif.getPesanan()));
    return pelangganBaru;
  }

  public PesananLaundry buatPesanan(Pelanggan pelanggan, List<ItemPesanan> items) throws IOException {
    if (pelanggan == null) {
      throw new IllegalArgumentException("Pelanggan wajib dipilih.");
    }
    return buatPesanan(pelanggan.getId(), items);
  }

  public PesananLaundry buatPesanan(String pelangganId, List<ItemPesanan> items) throws IOException {
    if (pelangganId == null || pelangganId.isBlank()) {
      throw new IllegalArgumentException("Pelanggan wajib dipilih.");
    }
    Pelanggan pelangganTerdaftar = cariPelangganDenganId(pelangganId);
    if (pelangganTerdaftar == null) {
      throw new IllegalArgumentException("Pelanggan tidak ditemukan: " + pelangganId);
    }

    PesananLaundry pesananBaru = new PesananLaundry(
        idPesananBaru(),
        pelangganTerdaftar,
        items,
        Instant.now()
    );

    List<PesananLaundry> daftarPesananBaru = new ArrayList<>(dataAktif.getPesanan());
    daftarPesananBaru.add(pesananBaru);
    terapkan(new DataLaundry(dataAktif.getPelanggan(), daftarPesananBaru));
    return pesananBaru;
  }

  public PesananLaundry prosesPesanan(String idPesanan) throws IOException {
    int indeks = indeksPesanan(idPesanan);
    PesananLaundry diperbarui = dataAktif.getPesanan().get(indeks).proses();
    return simpanPembaruanPesanan(indeks, diperbarui);
  }

  public PesananLaundry siapkanPesanan(String idPesanan) throws IOException {
    int indeks = indeksPesanan(idPesanan);
    PesananLaundry diperbarui = dataAktif.getPesanan().get(indeks).siapkan();
    return simpanPembaruanPesanan(indeks, diperbarui);
  }

  public PesananLaundry bayarPesanan(String idPesanan, long nominal) throws IOException {
    return bayarPesanan(idPesanan, nominal, Instant.now());
  }

  public PesananLaundry bayarPesanan(String idPesanan, long nominal, Instant waktuBayar) throws IOException {
    int indeks = indeksPesanan(idPesanan);
    PesananLaundry diperbarui = dataAktif.getPesanan().get(indeks)
        .bayar(idPembayaranBaru(), nominal, waktuBayar);
    return simpanPembaruanPesanan(indeks, diperbarui);
  }

  public PesananLaundry selesaikanPesanan(String idPesanan) throws IOException {
    int indeks = indeksPesanan(idPesanan);
    PesananLaundry diperbarui = dataAktif.getPesanan().get(indeks).selesaikan();
    return simpanPembaruanPesanan(indeks, diperbarui);
  }

  private Pelanggan cariPelangganDenganId(String idPelanggan) {
    String kunci = idPelanggan.trim();
    for (Pelanggan p : dataAktif.getPelanggan()) {
      if (p.getId().equalsIgnoreCase(kunci)) {
        return p;
      }
    }
    return null;
  }

  private int indeksPesanan(String idPesanan) {
    if (idPesanan == null || idPesanan.isBlank()) {
      throw new IllegalArgumentException("ID pesanan wajib diisi.");
    }
    String kunci = idPesanan.trim();
    List<PesananLaundry> daftar = dataAktif.getPesanan();
    for (int i = 0; i < daftar.size(); i++) {
      if (daftar.get(i).getId().equalsIgnoreCase(kunci)) {
        return i;
      }
    }
    throw new IllegalArgumentException("Pesanan dengan ID '" + idPesanan + "' tidak ditemukan.");
  }

  private PesananLaundry simpanPembaruanPesanan(int indeks, PesananLaundry diperbarui) throws IOException {
    List<PesananLaundry> daftarPesananBaru = new ArrayList<>(dataAktif.getPesanan());
    daftarPesananBaru.set(indeks, diperbarui);
    terapkan(new DataLaundry(dataAktif.getPelanggan(), daftarPesananBaru));
    return diperbarui;
  }
}
