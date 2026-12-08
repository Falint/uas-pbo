package id.ac.laundry.model;

import java.time.Instant;
import java.util.List;

/**
 * PesananLaundry
 */
public final class PesananLaundry {

  private final String id;
  private final Pelanggan pelanggan;
  private final List<ItemPesanan> items;
  private final Instant waktu;
  private final StatusPesanan status;
  private final Pembayaran pembayaran;
  private final long total;

  public PesananLaundry(String id, Pelanggan pelanggan, List<ItemPesanan> items, Instant waktu) {
    this(id, pelanggan, items, waktu, StatusPesanan.DITERIMA, null);
  }

  private PesananLaundry(String id, Pelanggan pelanggan, List<ItemPesanan> items, Instant waktu,
      StatusPesanan status, Pembayaran pembayaran) {
    // Tolak null sebelum data tersebut dipakai oleh objek.
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("ID pesanan wajib diisi.");
    }
    this.id = id;
    // Tolak null sebelum data tersebut dipakai oleh objek.
    if (pelanggan == null) {
      throw new IllegalArgumentException("Pelanggan wajib dipilih.");
    }
    this.pelanggan = pelanggan;
    if (items == null || items.isEmpty()) {
      // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau
      // ditampilkan GUI.
      throw new IllegalArgumentException("Pesanan harus memiliki minimal satu item.");
    }
    // Salin daftar sekaligus larang perubahan dari luar agar total dan rincian
    // tetap sesuai.
    this.items = List.copyOf(items);
    // Tolak null sebelum data tersebut dipakai oleh objek.
    if (waktu == null) {
      throw new IllegalArgumentException("Waktu pesanan wajib diisi.");
    }
    this.waktu = waktu;
    // Tolak null sebelum data tersebut dipakai oleh objek.
    if (status == null) {
      throw new IllegalArgumentException("Status wajib diisi.");
    }
    this.status = status;
    // Simpan nilai ke field total milik objek ini.
    this.total = hitungTotal(this.items);
    if (pembayaran != null && (pembayaran.getNominal() != total
        || pembayaran.getWaktu().isBefore(waktu))) {
      // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau
      // ditampilkan GUI.
      throw new IllegalArgumentException("Pembayaran tidak sesuai total atau waktu pesanan.");
    }
    if (status == StatusPesanan.SELESAI && pembayaran == null) {
      // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau
      // ditampilkan GUI.
      throw new IllegalArgumentException("Pesanan selesai harus sudah lunas.");
    }
    // Simpan nilai ke field pembayaran milik objek ini.
    this.pembayaran = pembayaran;
  }

  public static long hitungTotal(List<ItemPesanan> items) {
    if (items == null || items.isEmpty()) {
      throw new IllegalArgumentException("Pesanan Harus Memiliki Satu Item!");
    }

    long jumlah = 0;

    try {
      for (ItemPesanan item : items) {
        jumlah = Math.addExact(jumlah, item.getSubtotal());
      }
    } catch (ArithmeticException error) {
      throw new IllegalArgumentException("Total Pesanan Melebihi Batas Nominal!", error);
    }
    return jumlah;
  }

  public static PesananLaundry pulihkan(String id, Pelanggan pelanggan, List<ItemPesanan> items, Instant waktu,
      StatusPesanan status,
      Pembayaran pembayaran) {
    return new PesananLaundry(id, pelanggan, items, waktu, status, pembayaran);
  }

  private void pastikanStatus(StatusPesanan diharapkan) {
    if (status != diharapkan) {
      throw new IllegalArgumentException("Tindakan Tidak Sesuai Status Saat ini!");
    }
  }

  private PesananLaundry salin(StatusPesanan statusBaru, Pembayaran pembayaranBaru) {
    return new PesananLaundry(id, pelanggan, items, waktu, statusBaru, pembayaranBaru);
  }

  public PesananLaundry proses() {
    pastikanStatus(StatusPesanan.DITERIMA);
    return salin(StatusPesanan.DIPROSES, pembayaran);
  }

  public PesananLaundry siapkan() {
    pastikanStatus(StatusPesanan.DIPROSES);
    return salin(StatusPesanan.SIAP_DIAMBIL, pembayaran);
  }

  public PesananLaundry selesaikan() {
    pastikanStatus(StatusPesanan.SIAP_DIAMBIL);
    if (pembayaran == null) {
      throw new IllegalStateException("Pesanan harus lunas sebelum diambil.");
    }
    return salin(StatusPesanan.SELESAI, pembayaran);
  }

  public PesananLaundry bayar(String idPembayaran, long nominal, Instant waktuBayar) {
    if (pembayaran != null) {
      // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau
      // ditampilkan GUI.
      throw new IllegalStateException("Pesanan ini sudah lunas.");
    }
    if (nominal != total) {
      // Hentikan operasi dengan pesan yang dapat diteruskan ke pemanggil atau
      // ditampilkan GUI.
      throw new IllegalArgumentException("Pembayaran harus tepat sebesar total pesanan.");
    }
    Pembayaran pembayaranBaru = new Pembayaran(idPembayaran, nominal, waktuBayar);
    return salin(status, pembayaranBaru);
  }

  public String getId() {
    return id;
  }

  public Pelanggan getPelanggan() {
    return pelanggan;
  }

  public List<ItemPesanan> getItems() {
    return items;
  }

  public Instant getWaktu() {
    return waktu;
  }

  public StatusPesanan getStatus() {
    return status;
  }

  // private final String id;
  // private final Pelanggan pelanggan;
  // private final List<ItemPesanan> items;
  // private final Instant waktu;
  // private final StatusPesanan status;
  // private final Pembayaran pembayaran;
  // private final long total;
  //
  public Pembayaran getPembayaran() {
    return pembayaran;
  }

  public boolean isLunas() {
    return pembayaran != null;
  }

  public long getTotal() {
    return total;
  }
}
