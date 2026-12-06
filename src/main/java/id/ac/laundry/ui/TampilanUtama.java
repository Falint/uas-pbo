// Package mengelompokkan class; nama ini mengikuti susunan folder di dalam src/main/java.
package id.ac.laundry.ui;

import id.ac.laundry.model.Pelanggan;
import id.ac.laundry.model.PesananLaundry;
import id.ac.laundry.service.PengelolaLaundry;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.text.NumberFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

// BorderPane menyediakan bagian atas, bawah, kiri, kanan, dan tengah jendela.
public final class TampilanUtama extends BorderPane {
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final Label pesan = new Label("Siap menerima transaksi.");
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final FormPelanggan pelanggan;
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final FormPesanan form;
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final DaftarPesanan daftar;
    // ToggleGroup memastikan hanya satu tombol navigasi yang terpilih.
    private final ToggleGroup navigasi = new ToggleGroup();
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final ToggleButton navPelanggan = new ToggleButton("Pelanggan");
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final ToggleButton navPesanan = new ToggleButton("Pesanan baru");
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final ToggleButton navDaftar = new ToggleButton("Daftar pesanan");

    public TampilanUtama(PengelolaLaundry pengelola) {
        // Ketiga layar menerima pengelola yang sama agar data selalu konsisten.
        pelanggan = new FormPelanggan(pengelola, this);
        form = new FormPesanan(pengelola, this);
        daftar = new DaftarPesanan(pengelola, this);
        setId("aplikasi-laundry");
        buatHeader();
        buatPesanStatus();
        refresh();
        navPelanggan.fire();
    }

    private void buatHeader() {
        Label judul = new Label("Manajemen Laundry");
        // Hubungkan komponen dengan aturan tampilan pada file laundry.css.
        judul.getStyleClass().add("brand");
        Label subjudul = new Label("Pelanggan, cucian, dan pengambilan dalam satu tempat.");
        subjudul.setWrapText(true);
        // Hubungkan komponen dengan aturan tampilan pada file laundry.css.
        subjudul.getStyleClass().add("muted");
        HBox tombolNavigasi = new HBox(8, navPelanggan, navPesanan, navDaftar);
        VBox header = new VBox(8, judul, subjudul, tombolNavigasi);
        // Insets mengatur jarak isi komponen dari tepinya: atas, kanan, bawah, kiri.
        header.setPadding(new Insets(22, 24, 18, 24));
        // Hubungkan komponen dengan aturan tampilan pada file laundry.css.
        header.getStyleClass().add("header");
        setTop(header);
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        navPelanggan.setId("nav-pelanggan");
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        navPesanan.setId("nav-pesanan");
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        navDaftar.setId("nav-daftar");
        pasangNavigasi(navPelanggan, pelanggan);
        pasangNavigasi(navPesanan, form);
        pasangNavigasi(navDaftar, daftar);
    }

    private void buatPesanStatus() {
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        pesan.setId("pesan-status");
        pesan.setWrapText(true);
        // Insets mengatur jarak isi komponen dari tepinya: atas, kanan, bawah, kiri.
        pesan.setPadding(new Insets(12, 24, 12, 24));
        // Hubungkan komponen dengan aturan tampilan pada file laundry.css.
        pesan.getStyleClass().add("status-bar");
        setBottom(pesan);
    }

    private void pasangNavigasi(ToggleButton tombol, Node layar) {
        tombol.setToggleGroup(navigasi);
        // Lambda ini baru dijalankan saat pengguna menekan tombol.
        tombol.setOnAction(event -> {
            tombol.setSelected(true);
            refresh();
            setCenter(layar);
        });
    }

    public void refresh() {
        pelanggan.refresh();
        form.refresh();
        daftar.refresh();
    }

    public void pilihPelanggan(Pelanggan pelanggan) {
        form.pilihPelanggan(pelanggan);
    }

    public void bukaPesanan(PesananLaundry pesanan) {
        navDaftar.fire();
        daftar.pilih(pesanan.getId());
    }

    public void berhasil() {
        refresh();
        pesan.setText("Perubahan tersimpan.");
    }

    public void tampilkanError(Throwable masalah) {
        pesan.setText("Perubahan gagal. Data sebelumnya tetap dipertahankan.");
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(getScene().getWindow());
        alert.setTitle("Tindakan belum berhasil");
        alert.setHeaderText("Periksa kembali data atau lokasi penyimpanan.");
        String penjelasan = masalah.getMessage();
        if (penjelasan == null) {
            penjelasan = masalah.getClass().getSimpleName();
        }
        alert.setContentText(penjelasan);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.showAndWait();
    }

    public boolean konfirmasi(String judul, String isi) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, isi, ButtonType.OK, ButtonType.CANCEL);
        alert.initOwner(getScene().getWindow());
        alert.setTitle(judul);
        alert.setHeaderText(judul);
        Button tombolOk = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
        Button tombolBatal = (Button) alert.getDialogPane().lookupButton(ButtonType.CANCEL);
        tombolOk.setText("Ya, lanjutkan");
        tombolBatal.setText("Batal");
        // JavaFX mengembalikan Optional karena jendela bisa ditutup tanpa memilih tombol.
        Optional<ButtonType> pilihan = alert.showAndWait();
        if (pilihan.isPresent()) {
            return pilihan.get() == ButtonType.OK;
        }
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return false;
    }

    public static Label heading(String teks) {
        Label label = new Label(teks);
        // Hubungkan komponen dengan aturan tampilan pada file laundry.css.
        label.getStyleClass().add("heading");
        // Kembalikan nilai ini kepada kode yang memanggil method.
        return label;
    }

    public static VBox field(String teks, Control input) {
        Label label = new Label(teks);
        label.setLabelFor(input);
        return new VBox(6, label, input);
    }

    public static String rupiah(long nominal) {
        Locale indonesia = Locale.forLanguageTag("id-ID");
        NumberFormat format = NumberFormat.getCurrencyInstance(indonesia);
        format.setMaximumFractionDigits(0);
        return format.format(nominal);
    }

    public static String waktu(Instant waktu) {
        Locale indonesia = Locale.forLanguageTag("id-ID");
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", indonesia);
        format = format.withZone(ZoneId.systemDefault());
        return format.format(waktu);
    }
}
