package id.ac.laundry.ui;

import id.ac.laundry.model.Pelanggan;
import id.ac.laundry.model.PesananLaundry;
import id.ac.laundry.service.PengelolaLaundry;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.text.NumberFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Function;

public final class TampilanUtama extends BorderPane {
    private final Executor executor;
    private final Label pesan = new Label("Siap menerima transaksi.");
    private final FormPelanggan pelanggan;
    private final FormPesanan form;
    private final DaftarPesanan daftar;
    private final ToggleGroup navigasi = new ToggleGroup();
    private final ToggleButton navPelanggan = new ToggleButton("Pelanggan");
    private final ToggleButton navPesanan = new ToggleButton("Pesanan baru");
    private final ToggleButton navDaftar = new ToggleButton("Daftar pesanan");

    public TampilanUtama(PengelolaLaundry pengelola, Executor executor) {
        this.executor = executor;
        setId("aplikasi-laundry");
        pelanggan = new FormPelanggan(pengelola, this);
        form = new FormPesanan(pengelola, this);
        daftar = new DaftarPesanan(pengelola, this);
        Label judul = new Label("Manajemen Laundry");
        judul.getStyleClass().add("brand");
        Label subjudul = new Label("Pelanggan, cucian, dan pengambilan dalam satu tempat.");
        subjudul.setWrapText(true);
        subjudul.getStyleClass().add("muted");
        VBox header = new VBox(8, judul, subjudul, new HBox(8, navPelanggan, navPesanan, navDaftar));
        header.setPadding(new Insets(22, 24, 18, 24));
        header.getStyleClass().add("header");
        setTop(header);
        navPelanggan.setId("nav-pelanggan");
        navPesanan.setId("nav-pesanan");
        navDaftar.setId("nav-daftar");
        pasangNavigasi(navPelanggan, pelanggan);
        pasangNavigasi(navPesanan, form);
        pasangNavigasi(navDaftar, daftar);
        pesan.setId("pesan-status");
        pesan.setWrapText(true);
        pesan.setPadding(new Insets(12, 24, 12, 24));
        pesan.getStyleClass().add("status-bar");
        setBottom(pesan);
        refresh();
        navPelanggan.fire();
    }

    private void pasangNavigasi(ToggleButton tombol, Node layar) {
        tombol.setToggleGroup(navigasi);
        tombol.setOnAction(event -> {
            tombol.setSelected(true);
            refresh();
            setCenter(layar);
        });
    }

    private void refresh() {
        pelanggan.refresh();
        form.refresh();
        daftar.refresh();
    }

    public void pilihPelanggan(Pelanggan orang) { form.pilihPelanggan(orang); }

    public void bukaPesanan(PesananLaundry pesanan) {
        navDaftar.fire();
        daftar.pilih(pesanan.getId());
    }

    public <T> void jalankan(String kegiatan, Callable<T> operasi, Consumer<T> selesai) {
        if (isDisabled()) { return; }
        setDisable(true);
        pesan.setText(kegiatan + "…");
        Task<T> task = new Task<>() {
            @Override protected T call() throws Exception { return operasi.call(); }
        };
        task.setOnSucceeded(event -> {
            setDisable(false);
            refresh();
            selesai.accept(task.getValue());
            pesan.setText("Perubahan tersimpan.");
        });
        task.setOnFailed(event -> {
            setDisable(false);
            pesan.setText("Perubahan gagal. Data sebelumnya tetap dipertahankan.");
            tampilkanError(task.getException());
        });
        executor.execute(task);
    }

    public void tampilkanError(Throwable masalah) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(getScene().getWindow());
        alert.setTitle("Tindakan belum berhasil");
        alert.setHeaderText("Periksa kembali data atau lokasi penyimpanan.");
        alert.setContentText(masalah.getMessage() == null ? masalah.getClass().getSimpleName() : masalah.getMessage());
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.showAndWait();
    }

    public boolean konfirmasi(String judul, String isi) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, isi, ButtonType.OK, ButtonType.CANCEL);
        alert.initOwner(getScene().getWindow());
        alert.setTitle(judul);
        alert.setHeaderText(judul);
        ((Button) alert.getDialogPane().lookupButton(ButtonType.OK)).setText("Ya, lanjutkan");
        ((Button) alert.getDialogPane().lookupButton(ButtonType.CANCEL)).setText("Batal");
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    public static <T> TableColumn<T, String> kolom(String judul, Function<T, String> nilai, double lebar) {
        TableColumn<T, String> kolom = new TableColumn<>(judul);
        kolom.setCellValueFactory(cell -> new ReadOnlyStringWrapper(nilai.apply(cell.getValue())));
        kolom.setPrefWidth(lebar);
        return kolom;
    }

    public static Label heading(String teks) {
        Label label = new Label(teks);
        label.getStyleClass().add("heading");
        return label;
    }

    public static VBox field(String teks, Control input) {
        Label label = new Label(teks);
        label.setLabelFor(input);
        return new VBox(6, label, input);
    }

    public static String rupiah(long nominal) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        format.setMaximumFractionDigits(0);
        return format.format(nominal);
    }

    public static String waktu(Instant waktu) {
        return DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
                .withZone(ZoneId.systemDefault()).format(waktu);
    }

}
