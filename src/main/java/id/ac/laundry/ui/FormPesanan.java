// Package mengelompokkan class; nama ini mengikuti susunan folder di dalam src/main/java.
package id.ac.laundry.ui;

import id.ac.laundry.model.*;
import id.ac.laundry.service.PengelolaLaundry;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Layar menyusun draft pesanan; perhitungan dan validasi tetap dikerjakan model.
public final class FormPesanan extends VBox {
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final PengelolaLaundry pengelola;
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    // ComboBox<String> adalah dropdown berisi teks; indeks pilihannya menunjuk daftar objek di bawah.
    private final ComboBox<String> pelanggan = new ComboBox<>();
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final ComboBox<String> layanan = new ComboBox<>();
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    // ObservableList memberi tahu TableView saat item ditambah atau dihapus.
    // final menjaga referensi daftarnya; isi daftar tetap dapat diubah.
    private final ObservableList<ItemPesanan> items = FXCollections.observableArrayList();
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final Label total = new Label(TampilanUtama.rupiah(0));

    // Urutan daftar ini harus sama dengan urutan teks pada dropdown pelanggan.
    private List<Pelanggan> daftarPelanggan = new ArrayList<>();

    public FormPesanan(PengelolaLaundry pengelola, TampilanUtama ui) {
        super(14);
        // Simpan nilai ke field pengelola milik objek ini.
        this.pengelola = pengelola;
        setPadding(new Insets(22, 24, 16, 24));
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        pelanggan.setId("pesanan-pelanggan");
        pelanggan.setMaxWidth(Double.MAX_VALUE);
        pelanggan.setPromptText("Tambahkan pelanggan di layar Pelanggan terlebih dahulu");
        GridPane input = buatInputLayanan(ui);
        TableView<ItemPesanan> tabel = buatTabelItem();
        HBox footer = buatFooter(tabel, ui);
        getChildren().addAll(TampilanUtama.heading("Pesanan baru"), TampilanUtama.field("Pelanggan", pelanggan),
                input, tabel, footer);
    }

    // Gabungkan pilihan layanan, petunjuk jumlah, dan tombol tambah item.
    private GridPane buatInputLayanan(TampilanUtama ui) {
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        layanan.setId("pesanan-layanan");
        for (LayananLaundry pilihan : pengelola.getLayanan()) {
            layanan.getItems().add(pilihan.getNama() + " (" + pilihan.getSatuan() + ")");
        }
        layanan.getSelectionModel().selectFirst();
        layanan.setMaxWidth(Double.MAX_VALUE);
        TextField jumlah = new TextField();
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        jumlah.setId("pesanan-jumlah");
        Label satuan = new Label();
        Label tarif = new Label();
        // Listener dipanggil ketika pengguna mengganti layanan pada ComboBox.
        layanan.valueProperty().addListener((perubahan, nilaiLama, nilaiBaru) -> perbaruiInfoLayanan(satuan, tarif, jumlah));
        perbaruiInfoLayanan(satuan, tarif, jumlah);
        Button tambah = new Button("Tambahkan item");
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        tambah.setId("pesanan-tambah-item");
        // Isi lambda dijalankan saat tombol ditekan, bukan saat layar pertama kali dibuat.
        tambah.setOnAction(event -> {
            // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
            try {
                ItemPesanan item = new ItemPesanan(layananTerpilih(), InputJumlah.baca(jumlah.getText()));
                ArrayList<ItemPesanan> calon = new ArrayList<>(items);
                calon.add(item);
                PesananLaundry.hitungTotal(calon);
                items.setAll(calon);
                perbaruiTotal();
                jumlah.clear();
                jumlah.requestFocus();
            } catch (IllegalArgumentException error) {
                // Tangani hanya jenis kegagalan yang disebutkan; jangan menganggap operasi berhasil.
                ui.tampilkanError(error);
            }
        });
        VBox pilihanLayanan = TampilanUtama.field("Layanan", layanan);
        GridPane input = new GridPane();
        input.setHgap(16);
        input.setVgap(12);
        ColumnConstraints kiri = new ColumnConstraints();
        kiri.setPercentWidth(55);
        ColumnConstraints kanan = new ColumnConstraints();
        kanan.setPercentWidth(45);
        input.getColumnConstraints().addAll(kiri, kanan);
        input.add(pilihanLayanan, 0, 0);
        input.add(new VBox(6, satuan, jumlah), 1, 0);
        input.add(tarif, 0, 1);
        input.add(tambah, 1, 1);
        GridPane.setHalignment(tambah, javafx.geometry.HPos.RIGHT);
        return input;
    }

    // Tabel mengamati items sehingga perubahan draft langsung terlihat di layar.
    private TableView<ItemPesanan> buatTabelItem() {
        TableView<ItemPesanan> tabel = new TableView<>(items);
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        tabel.setId("pesanan-items");
        tabel.setPlaceholder(new Label("Tambahkan cucian pertama ke pesanan ini."));
        TableColumn<ItemPesanan, String> kolomLayanan = new TableColumn<>("Layanan");
        // JavaFX memanggil fungsi ini untuk mengambil teks setiap baris tabel.
        kolomLayanan.setCellValueFactory(selTabel -> {
            ItemPesanan baris = selTabel.getValue();
            // TableView membutuhkan property JavaFX; wrapper membungkus teks biasa sebagai property baca.
            return new ReadOnlyStringWrapper(baris.getLayanan().getNama());
        });
        kolomLayanan.setPrefWidth(330);
        tabel.getColumns().add(kolomLayanan);
        TableColumn<ItemPesanan, String> kolomBeratJumlah = new TableColumn<>("Berat/jumlah");
        // JavaFX memanggil fungsi ini untuk mengambil teks setiap baris tabel.
        kolomBeratJumlah.setCellValueFactory(selTabel -> {
            ItemPesanan baris = selTabel.getValue();
            // TableView membutuhkan property JavaFX; wrapper membungkus teks biasa sebagai property baca.
            return new ReadOnlyStringWrapper(baris.getJumlah().toPlainString() + " " + baris.getLayanan().getSatuan());
        });
        kolomBeratJumlah.setPrefWidth(170);
        tabel.getColumns().add(kolomBeratJumlah);
        TableColumn<ItemPesanan, String> kolomTarif = new TableColumn<>("Tarif");
        // JavaFX memanggil fungsi ini untuk mengambil teks setiap baris tabel.
        kolomTarif.setCellValueFactory(selTabel -> {
            ItemPesanan baris = selTabel.getValue();
            // TableView membutuhkan property JavaFX; wrapper membungkus teks biasa sebagai property baca.
            return new ReadOnlyStringWrapper(TampilanUtama.rupiah(baris.getLayanan().getTarif()));
        });
        kolomTarif.setPrefWidth(150);
        tabel.getColumns().add(kolomTarif);
        TableColumn<ItemPesanan, String> kolomSubtotal = new TableColumn<>("Subtotal");
        // JavaFX memanggil fungsi ini untuk mengambil teks setiap baris tabel.
        kolomSubtotal.setCellValueFactory(selTabel -> {
            ItemPesanan baris = selTabel.getValue();
            // TableView membutuhkan property JavaFX; wrapper membungkus teks biasa sebagai property baca.
            return new ReadOnlyStringWrapper(TampilanUtama.rupiah(baris.getSubtotal()));
        });
        kolomSubtotal.setPrefWidth(170);
        tabel.getColumns().add(kolomSubtotal);
        // Lebar kolom menyesuaikan ruang tabel ketika ukuran jendela berubah.
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        // Izinkan komponen memakai sisa ruang saat jendela diperbesar.
        VBox.setVgrow(tabel, Priority.ALWAYS);
        return tabel;
    }

    // Bagian bawah berisi hapus item, total, dan tombol simpan pesanan.
    private HBox buatFooter(TableView<ItemPesanan> tabel, TampilanUtama ui) {
        Button hapus = new Button("Hapus item terpilih");
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        hapus.setId("pesanan-hapus-item");
        // Binding membuat status tombol otomatis mengikuti kondisi input atau pilihan.
        hapus.disableProperty().bind(tabel.getSelectionModel().selectedItemProperty().isNull());
        // Isi lambda dijalankan saat tombol ditekan, bukan saat layar pertama kali dibuat.
        hapus.setOnAction(event -> {
            items.remove(tabel.getSelectionModel().getSelectedItem());
            perbaruiTotal();
        });
        Button simpan = new Button("Simpan pesanan");
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        simpan.setId("pesanan-simpan");
        // Hubungkan komponen dengan aturan tampilan pada file laundry.css.
        simpan.getStyleClass().add("primary");
        // Binding membuat status tombol otomatis mengikuti kondisi input atau pilihan.
        simpan.disableProperty().bind(javafx.beans.binding.Bindings.isEmpty(items).or(pelanggan.valueProperty().isNull()));
        // Isi lambda dijalankan saat tombol ditekan, bukan saat layar pertama kali dibuat.
        simpan.setOnAction(event -> {
            // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
            try {
                String id = daftarPelanggan.get(pelanggan.getSelectionModel().getSelectedIndex()).getId();
                // Salin isi daftar dan cegah pemanggil mengubahnya tanpa melewati aturan aplikasi.
                List<ItemPesanan> rincian = List.copyOf(items);
                PesananLaundry pesananBaru = pengelola.buatPesanan(id, rincian);
                // Draft baru dibersihkan setelah penyimpanan berhasil.
                items.clear();
                perbaruiTotal();
                ui.berhasil();
                ui.bukaPesanan(pesananBaru);
            } catch (IOException | IllegalArgumentException masalah) {
                // Tangani hanya jenis kegagalan yang disebutkan; jangan menganggap operasi berhasil.
                ui.tampilkanError(masalah);
            }
        });
        Region spasi = new Region();
        // Izinkan komponen memakai sisa ruang saat jendela diperbesar.
        HBox.setHgrow(spasi, Priority.ALWAYS);
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        total.setId("pesanan-total");
        // Hubungkan komponen dengan aturan tampilan pada file laundry.css.
        total.getStyleClass().add("total");
        HBox footer = new HBox(16, hapus, spasi, new VBox(4, new Label("Total pesanan"), total), simpan);
        return footer;
    }

    private void perbaruiInfoLayanan(Label satuan, Label tarif, TextField jumlah) {
        LayananLaundry pilihan = layananTerpilih();
        satuan.setText("Berat/jumlah (" + pilihan.getSatuan() + ")");
        satuan.setLabelFor(jumlah);
        // Percabangan ini hanya untuk petunjuk input; rumus tetap ada di model layanan.
        if (pilihan.getJenis().equals("KILOAN")) {
            jumlah.setPromptText("Minimal 1 kg, contoh 1,25");
        } else {
            jumlah.setPromptText("Jumlah bulat, contoh 2");
        }
        tarif.setText(TampilanUtama.rupiah(pilihan.getTarif()) + " / " + pilihan.getSatuan());
    }

    private void perbaruiTotal() {
        long nominal = 0;
        if (!items.isEmpty()) {
            nominal = PesananLaundry.hitungTotal(items);
        }
        total.setText(TampilanUtama.rupiah(nominal));
    }

    // Indeks dimulai dari 0: pilihan pertama memakai objek pertama dalam daftar layanan.
    private LayananLaundry layananTerpilih() {
        int indeks = layanan.getSelectionModel().getSelectedIndex();
        if (indeks < 0) {
            throw new IllegalArgumentException("Layanan wajib dipilih.");
        }
        return pengelola.getLayanan().get(indeks);
    }

    public void refresh() {
        String idSebelumnya = null;
        int indeks = pelanggan.getSelectionModel().getSelectedIndex();
        if (indeks >= 0) {
            idSebelumnya = daftarPelanggan.get(indeks).getId();
        }
        daftarPelanggan = pengelola.cariPelanggan("");
        pelanggan.getItems().clear();
        for (Pelanggan orang : daftarPelanggan) {
            pelanggan.getItems().add(orang.getId() + " — " + orang.getNama() + " — " + orang.getTelepon());
        }
        pelanggan.getSelectionModel().selectFirst();
        for (int i = 0; i < daftarPelanggan.size(); i++) {
            if (daftarPelanggan.get(i).getId().equals(idSebelumnya)) {
                pelanggan.getSelectionModel().select(i);
                break;
            }
        }
    }

    public void pilihPelanggan(Pelanggan pelangganTerpilih) {
        for (int i = 0; i < daftarPelanggan.size(); i++) {
            if (daftarPelanggan.get(i).getId().equals(pelangganTerpilih.getId())) {
                pelanggan.getSelectionModel().select(i);
                break;
            }
        }
    }
}
