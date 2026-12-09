package id.ac.laundry.penyimpanan;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import id.ac.laundry.model.ItemPesanan;
import id.ac.laundry.model.LayananKiloan;
import id.ac.laundry.model.LayananLaundry;
import id.ac.laundry.model.LayananSatuan;
import id.ac.laundry.model.Pelanggan;
import id.ac.laundry.model.Pembayaran;
import id.ac.laundry.model.PesananLaundry;
import id.ac.laundry.model.StatusPesanan;
import java.io.IOException;
import java.io.Reader;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Implementasi PenyimpananLaundry berbasis berkas JSON (laundry.json) dengan file lock dan penulisan atomik.
 */
public final class PenyimpananFile implements PenyimpananLaundry {

  private static final int VERSI_FORMAT = 1;
  private static final String NAMA_FILE_DATA = "laundry.json";
  private static final String NAMA_FILE_LOCK = ".lock";

  // 1. DTO BerkasData
  private static class BerkasData {
    private int versi;
    private List<PelangganData> pelanggan;
    private List<PesananData> pesanan;

    public BerkasData() {
    }

    public BerkasData(int versi, List<PelangganData> pelanggan, List<PesananData> pesanan) {
      this.versi = versi;
      this.pelanggan = pelanggan;
      this.pesanan = pesanan;
    }

    public int getVersi() {
      return versi;
    }

    public void setVersi(int versi) {
      this.versi = versi;
    }

    public List<PelangganData> getPelanggan() {
      return pelanggan;
    }

    public void setPelanggan(List<PelangganData> pelanggan) {
      this.pelanggan = pelanggan;
    }

    public List<PesananData> getPesanan() {
      return pesanan;
    }

    public void setPesanan(List<PesananData> pesanan) {
      this.pesanan = pesanan;
    }
  }

  // 2. DTO PelangganData
  private static class PelangganData {
    private String id;
    private String nama;
    private String telepon;

    public PelangganData() {
    }

    public PelangganData(String id, String nama, String telepon) {
      this.id = id;
      this.nama = nama;
      this.telepon = telepon;
    }

    public String getId() {
      return id;
    }

    public void setId(String id) {
      this.id = id;
    }

    public String getNama() {
      return nama;
    }

    public void setNama(String nama) {
      this.nama = nama;
    }

    public String getTelepon() {
      return telepon;
    }

    public void setTelepon(String telepon) {
      this.telepon = telepon;
    }
  }

  // 3. DTO ItemData
  private static class ItemData {
    private String jenis;
    private String nama;
    private long tarif;
    private double jumlah;

    public ItemData() {
    }

    public ItemData(String jenis, String nama, long tarif, double jumlah) {
      this.jenis = jenis;
      this.nama = nama;
      this.tarif = tarif;
      this.jumlah = jumlah;
    }

    public String getJenis() {
      return jenis;
    }

    public void setJenis(String jenis) {
      this.jenis = jenis;
    }

    public String getNama() {
      return nama;
    }

    public void setNama(String nama) {
      this.nama = nama;
    }

    public long getTarif() {
      return tarif;
    }

    public void setTarif(long tarif) {
      this.tarif = tarif;
    }

    public double getJumlah() {
      return jumlah;
    }

    public void setJumlah(double jumlah) {
      this.jumlah = jumlah;
    }
  }

  // 4. DTO PembayaranData
  private static class PembayaranData {
    private String id;
    private long nominal;
    private String waktu;

    public PembayaranData() {
    }

    public PembayaranData(String id, long nominal, String waktu) {
      this.id = id;
      this.nominal = nominal;
      this.waktu = waktu;
    }

    public String getId() {
      return id;
    }

    public void setId(String id) {
      this.id = id;
    }

    public long getNominal() {
      return nominal;
    }

    public void setNominal(long nominal) {
      this.nominal = nominal;
    }

    public String getWaktu() {
      return waktu;
    }

    public void setWaktu(String waktu) {
      this.waktu = waktu;
    }
  }

  // 5. DTO PesananData
  private static class PesananData {
    private String id;
    private String pelangganId;
    private String waktu;
    private String status;
    private List<ItemData> items;
    private PembayaranData pembayaran;

    public PesananData() {
    }

    public PesananData(String id, String pelangganId, String waktu, String status,
        List<ItemData> items, PembayaranData pembayaran) {
      this.id = id;
      this.pelangganId = pelangganId;
      this.waktu = waktu;
      this.status = status;
      this.items = items;
      this.pembayaran = pembayaran;
    }

    public String getId() {
      return id;
    }

    public void setId(String id) {
      this.id = id;
    }

    public String getPelangganId() {
      return pelangganId;
    }

    public void setPelangganId(String pelangganId) {
      this.pelangganId = pelangganId;
    }

    public String getWaktu() {
      return waktu;
    }

    public void setWaktu(String waktu) {
      this.waktu = waktu;
    }

    public String getStatus() {
      return status;
    }

    public void setStatus(String status) {
      this.status = status;
    }

    public List<ItemData> getItems() {
      return items;
    }

    public void setItems(List<ItemData> items) {
      this.items = items;
    }

    public PembayaranData getPembayaran() {
      return pembayaran;
    }

    public void setPembayaran(PembayaranData pembayaran) {
      this.pembayaran = pembayaran;
    }
  }

  private final Path direktori;
  private final Path jalurFile;
  private final Path jalurLock;
  private final FileChannel lockChannel;
  private final FileLock fileLock;
  private final ObjectMapper mapper;
  private boolean tertutup;

  public PenyimpananFile(Path direktori) throws IOException {
    Objects.requireNonNull(direktori, "Direktori penyimpanan wajib diisi.");
    this.direktori = direktori.toAbsolutePath().normalize();
    Files.createDirectories(this.direktori);

    this.jalurFile = this.direktori.resolve(NAMA_FILE_DATA);
    this.jalurLock = this.direktori.resolve(NAMA_FILE_LOCK);

    this.lockChannel = FileChannel.open(
        this.jalurLock,
        StandardOpenOption.CREATE,
        StandardOpenOption.WRITE
    );

    FileLock lockSementara;
    try {
      lockSementara = this.lockChannel.tryLock();
    } catch (OverlappingFileLockException | IOException e) {
      tutupChannelDiamDiam(this.lockChannel);
      throw new IOException("Gagal mengunci direktori penyimpanan: " + this.direktori, e);
    }

    if (lockSementara == null) {
      tutupChannelDiamDiam(this.lockChannel);
      throw new IOException("Direktori penyimpanan sedang digunakan oleh proses lain: " + this.direktori);
    }

    this.fileLock = lockSementara;
    this.mapper = new ObjectMapper();
    this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    this.tertutup = false;
  }

  @Override
  public void simpan(DataLaundry data) throws IOException {
    pastikanTerbuka();
    Objects.requireNonNull(data, "Data laundry tidak boleh null.");

    List<PelangganData> daftarPelanggan = new ArrayList<>();
    for (Pelanggan p : data.getPelanggan()) {
      daftarPelanggan.add(new PelangganData(p.getId(), p.getNama(), p.getNoTelp()));
    }

    List<PesananData> daftarPesanan = new ArrayList<>();
    for (PesananLaundry pesanan : data.getPesanan()) {
      List<ItemData> daftarItem = new ArrayList<>();
      for (ItemPesanan item : pesanan.getItems()) {
        LayananLaundry layanan = item.getLayanan();
        daftarItem.add(new ItemData(
            layanan.getJenis(),
            layanan.getNama(),
            layanan.getTarif(),
            item.getJumlah()
        ));
      }

      PembayaranData pembayaranData = null;
      if (pesanan.getPembayaran() != null) {
        Pembayaran bayar = pesanan.getPembayaran();
        pembayaranData = new PembayaranData(
            bayar.getId(),
            bayar.getNominal(),
            bayar.getWaktu().toString()
        );
      }

      daftarPesanan.add(new PesananData(
          pesanan.getId(),
          pesanan.getPelanggan().getId(),
          pesanan.getWaktu().toString(),
          pesanan.getStatus().name(),
          daftarItem,
          pembayaranData
      ));
    }

    BerkasData berkas = new BerkasData(VERSI_FORMAT, daftarPelanggan, daftarPesanan);

    Path fileSementara = Files.createTempFile(direktori, "laundry-", ".json.tmp");
    try {
      String json = mapper.writeValueAsString(berkas);
      Files.writeString(fileSementara, json, StandardCharsets.UTF_8);
      try {
        Files.move(
            fileSementara,
            jalurFile,
            StandardCopyOption.REPLACE_EXISTING,
            StandardCopyOption.ATOMIC_MOVE
        );
      } catch (AtomicMoveNotSupportedException e) {
        Files.move(fileSementara, jalurFile, StandardCopyOption.REPLACE_EXISTING);
      }
    } catch (IOException | RuntimeException e) {
      try {
        Files.deleteIfExists(fileSementara);
      } catch (IOException hapusError) {
        e.addSuppressed(hapusError);
      }
      if (e instanceof IOException ioException) {
        throw ioException;
      }
      throw new IOException("Gagal menyimpan data laundry ke JSON.", e);
    }
  }

  @Override
  public DataLaundry muat() throws IOException {
    pastikanTerbuka();
    if (Files.notExists(jalurFile)) {
      return DataLaundry.kosong();
    }

    BerkasData berkas;
    try (Reader reader = Files.newBufferedReader(jalurFile, StandardCharsets.UTF_8)) {
      berkas = mapper.readValue(reader, BerkasData.class);
    } catch (JsonProcessingException e) {
      throw new IOException("Berkas JSON laundry rusak atau tidak valid.", e);
    }

    if (berkas == null || berkas.getPelanggan() == null || berkas.getPesanan() == null) {
      throw new IOException("Struktur berkas JSON laundry tidak lengkap.");
    }
    if (berkas.getVersi() != VERSI_FORMAT) {
      throw new IOException("Versi format berkas tidak didukung: " + berkas.getVersi());
    }

    try {
      Map<String, Pelanggan> petaPelanggan = new LinkedHashMap<>();
      List<Pelanggan> daftarPelanggan = new ArrayList<>();
      for (PelangganData pd : berkas.getPelanggan()) {
        if (pd == null) {
          throw new IOException("Data pelanggan bernilai null di berkas JSON.");
        }
        Pelanggan pelanggan = new Pelanggan(pd.getId(), pd.getNama(), pd.getTelepon());
        if (petaPelanggan.containsKey(pelanggan.getId())) {
          throw new IOException("ID pelanggan duplikat di berkas JSON: " + pelanggan.getId());
        }
        petaPelanggan.put(pelanggan.getId(), pelanggan);
        daftarPelanggan.add(pelanggan);
      }

      List<PesananLaundry> daftarPesanan = new ArrayList<>();
      for (PesananData ps : berkas.getPesanan()) {
        if (ps == null) {
          throw new IOException("Data pesanan bernilai null di berkas JSON.");
        }
        Pelanggan pelanggan = petaPelanggan.get(ps.getPelangganId());
        if (pelanggan == null) {
          throw new IOException("Pelanggan dengan ID '" + ps.getPelangganId()
              + "' tidak ditemukan untuk pesanan '" + ps.getId() + "'.");
        }

        if (ps.getWaktu() == null) {
          throw new IOException("Waktu pesanan tidak boleh null pada pesanan: " + ps.getId());
        }
        Instant waktuPesanan = Instant.parse(ps.getWaktu());

        if (ps.getStatus() == null) {
          throw new IOException("Status pesanan tidak boleh null pada pesanan: " + ps.getId());
        }
        StatusPesanan status = StatusPesanan.valueOf(ps.getStatus());

        if (ps.getItems() == null) {
          throw new IOException("Daftar item tidak boleh null pada pesanan: " + ps.getId());
        }
        List<ItemPesanan> items = new ArrayList<>();
        for (ItemData itemData : ps.getItems()) {
          if (itemData == null) {
            throw new IOException("Item pesanan bernilai null pada pesanan: " + ps.getId());
          }
          LayananLaundry layanan = buatLayananDariDto(itemData);
          items.add(new ItemPesanan(layanan, itemData.getJumlah()));
        }

        Pembayaran pembayaran = null;
        if (ps.getPembayaran() != null) {
          PembayaranData pbd = ps.getPembayaran();
          if (pbd.getWaktu() == null) {
            throw new IOException("Waktu pembayaran tidak boleh null pada pesanan: " + ps.getId());
          }
          Instant waktuBayar = Instant.parse(pbd.getWaktu());
          pembayaran = new Pembayaran(pbd.getId(), pbd.getNominal(), waktuBayar);
        }

        daftarPesanan.add(PesananLaundry.pulihkan(
            ps.getId(),
            pelanggan,
            items,
            waktuPesanan,
            status,
            pembayaran
        ));
      }

      return new DataLaundry(daftarPelanggan, daftarPesanan);
    } catch (IllegalArgumentException | DateTimeParseException e) {
      throw new IOException("Isi data JSON laundry tidak memenuhi aturan model.", e);
    }
  }

  private static LayananLaundry buatLayananDariDto(ItemData itemData) throws IOException {
    if ("KILOAN".equals(itemData.getJenis())) {
      return new LayananKiloan(itemData.getNama(), itemData.getTarif());
    }
    if ("SATUAN".equals(itemData.getJenis())) {
      return new LayananSatuan(itemData.getNama(), itemData.getTarif());
    }
    throw new IOException("Jenis layanan tidak dikenal: " + itemData.getJenis());
  }

  private void pastikanTerbuka() throws IOException {
    if (tertutup) {
      throw new IOException("Penyimpanan file sudah ditutup.");
    }
  }

  private static void tutupChannelDiamDiam(FileChannel channel) {
    try {
      channel.close();
    } catch (IOException ignored) {
    }
  }

  @Override
  public void close() throws IOException {
    if (tertutup) {
      return;
    }
    tertutup = true;

    IOException error = null;
    try {
      if (fileLock != null && fileLock.isValid()) {
        fileLock.release();
      }
    } catch (IOException e) {
      error = e;
    }

    try {
      if (lockChannel != null && lockChannel.isOpen()) {
        lockChannel.close();
      }
    } catch (IOException e) {
      if (error == null) {
        error = e;
      } else {
        error.addSuppressed(e);
      }
    }

    if (error != null) {
      throw error;
    }
  }
}
