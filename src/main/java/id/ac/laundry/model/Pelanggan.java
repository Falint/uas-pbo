package id.ac.laundry.model;

/**
 * Pelanggan
 */
public class Pelanggan {

  private String id;
  private String nama;
  private String noTelp;

  public Pelanggan(String id, String nama, String noTelp) {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("ID Pelanggan Wajib Diisi!");
    }
    this.id = id;
    if (nama == null || nama.isBlank()) {
      throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
    }
    if (noTelp == null) {
      throw new IllegalArgumentException("Telepon wajib diisi.");
    }
    // merapihkan spasi
    noTelp = noTelp.trim();
    int awalDigit = 0;
    if (noTelp.startsWith("+")) {
      awalDigit = 1;
    }
    // + tidak dihitung sebagai digit.
    int jumlahDigit = noTelp.length() - awalDigit;
    if (jumlahDigit < 8 || jumlahDigit > 15) {
      throw new IllegalArgumentException("Telepon harus berisi 8–15 digit.");
    }
    // char adalah satu karakter. Periksa setiap karakter setelah tanda +.
    for (int i = awalDigit; i < noTelp.length(); i++) {
      char karakter = noTelp.charAt(i);
      if (karakter < '0' || karakter > '9') {
        throw new IllegalArgumentException("Telepon hanya boleh berisi angka, dengan + opsional di awal.");
      }
    }

    // trim untuk hapus spasi
    this.nama = nama.trim();
    this.noTelp = noTelp.trim();

  }

  public String getId() {
    return id;
  }

  public String getNama() {
    return nama;
  }

  public String getNoTelp() {
    return noTelp;
  }
}
