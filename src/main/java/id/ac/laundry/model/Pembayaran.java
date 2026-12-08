package id.ac.laundry.model;

import java.time.Instant;

public final class Pembayaran {

  private final String id;
  private final long nominal;
  private final Instant waktu;

  public Pembayaran(String id, long nominal, Instant waktu) {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("ID Tidak Boleh Kosong!");
    }
    this.id = id;

    if (nominal <= 0) {
      throw new IllegalArgumentException("Nominal Harus Lebih Dari Nol!");
    }
    this.nominal = nominal;

    if (waktu == null) {
      throw new IllegalArgumentException("Waktu Pembayaran Wajib Diisi!");
    }
    this.waktu = waktu;
  }

  public String getId() {
    return id;
  }

  public long getNominal() {
    return nominal;
  }

  public Instant getWaktu() {
    return waktu;
  }
}
