// Package mengelompokkan class; nama ini mengikuti susunan folder di dalam src/main/java.
package id.ac.laundry.ui;

import id.ac.laundry.model.Pelanggan;
import id.ac.laundry.service.PengelolaLaundry;
import javafx.geometry.Insets;
import javafx.beans.property.ReadOnlyStringWrapper;
import java.io.IOException;
import javafx.scene.control.*;
import javafx.scene.layout.*;

// Layar menerima input pelanggan dan menampilkan hasil pencarian dari pengelola.
public final class FormPelanggan extends VBox {
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final PengelolaLaundry pengelola;
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final TextField cari = new TextField();
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final TableView<Pelanggan> tabel = new TableView<>();

    public FormPelanggan(PengelolaLaundry pengelola, TampilanUtama ui) {
        super(16);
        // Simpan nilai ke field pengelola milik objek ini.
        this.pengelola = pengelola;
        setPadding(new Insets(22, 24, 16, 24));
        HBox input = buatInputPelanggan(ui);
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        cari.setId("pelanggan-cari");
        cari.setPromptText("Cari nama atau nomor telepon");
        // Listener dipanggil JavaFX ketika nilai input atau pilihan berubah.
        cari.textProperty().addListener((perubahan, nilaiLama, nilaiBaru) -> refresh());
        aturTabel();
        getChildren().addAll(TampilanUtama.heading("Pelanggan"), input,
                TampilanUtama.field("Pencarian pelanggan", cari), tabel);
    }

    // Susun input dan tindakan tambah pelanggan secara terpisah dari tabel.
    private HBox buatInputPelanggan(TampilanUtama ui) {
        TextField nama = new TextField();
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        nama.setId("pelanggan-nama");
        nama.setPromptText("Nama pelanggan");
        TextField telepon = new TextField();
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        telepon.setId("pelanggan-telepon");
        telepon.setPromptText("Contoh: 081234567890");
        Button tambah = new Button("Tambahkan pelanggan");
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        tambah.setId("pelanggan-tambah");
        // Hubungkan komponen dengan aturan tampilan pada file laundry.css.
        tambah.getStyleClass().add("primary");
        // Field kosong menonaktifkan tombol, termasuk setelah transaksi selesai.
        tambah.disableProperty().bind(nama.textProperty().isEmpty().or(telepon.textProperty().isEmpty()));
        // shortcut: akses disk berjalan di thread GUI, gunakan background task jika data mulai besar.
        tambah.setOnAction(event -> {
            // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
            try {
                Pelanggan pelangganBaru = pengelola.tambahPelanggan(nama.getText(), telepon.getText());
                nama.clear();
                telepon.clear();
                ui.berhasil();
                ui.pilihPelanggan(pelangganBaru);
            } catch (IOException | IllegalArgumentException masalah) {
                // Tangani hanya jenis kegagalan yang disebutkan; jangan menganggap operasi berhasil.
                ui.tampilkanError(masalah);
            }
        });
        VBox inputNama = TampilanUtama.field("Nama", nama);
        VBox inputTelepon = TampilanUtama.field("Telepon · 8–15 digit", telepon);
        // Izinkan komponen memakai sisa ruang saat jendela diperbesar.
        HBox.setHgrow(inputNama, Priority.ALWAYS);
        // Izinkan komponen memakai sisa ruang saat jendela diperbesar.
        HBox.setHgrow(inputTelepon, Priority.ALWAYS);
        tambah.setMinWidth(Region.USE_PREF_SIZE);
        HBox input = new HBox(16, inputNama, inputTelepon, tambah);
        input.setAlignment(javafx.geometry.Pos.BOTTOM_LEFT);
        return input;
    }

    // Setiap kolom menjelaskan sendiri data yang akan ditampilkan.
    private void aturTabel() {
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        tabel.setId("pelanggan-tabel");
        tabel.setPlaceholder(new Label("Belum ada pelanggan yang cocok. Tambahkan pelanggan atau ubah pencarian."));
        TableColumn<Pelanggan, String> kolomNama = new TableColumn<>("Nama");
        // JavaFX memanggil fungsi ini untuk mengambil teks setiap baris tabel.
        kolomNama.setCellValueFactory(selTabel -> {
            Pelanggan baris = selTabel.getValue();
            // TableView membutuhkan property JavaFX; wrapper membungkus teks biasa sebagai property baca.
            return new ReadOnlyStringWrapper(baris.getNama());
        });
        kolomNama.setPrefWidth(260);
        tabel.getColumns().add(kolomNama);
        TableColumn<Pelanggan, String> kolomTelepon = new TableColumn<>("Telepon");
        // JavaFX memanggil fungsi ini untuk mengambil teks setiap baris tabel.
        kolomTelepon.setCellValueFactory(selTabel -> {
            Pelanggan baris = selTabel.getValue();
            // TableView membutuhkan property JavaFX; wrapper membungkus teks biasa sebagai property baca.
            return new ReadOnlyStringWrapper(baris.getTelepon());
        });
        kolomTelepon.setPrefWidth(230);
        tabel.getColumns().add(kolomTelepon);
        TableColumn<Pelanggan, String> kolomIdPelanggan = new TableColumn<>("ID pelanggan");
        // JavaFX memanggil fungsi ini untuk mengambil teks setiap baris tabel.
        kolomIdPelanggan.setCellValueFactory(selTabel -> {
            Pelanggan baris = selTabel.getValue();
            // TableView membutuhkan property JavaFX; wrapper membungkus teks biasa sebagai property baca.
            return new ReadOnlyStringWrapper(baris.getId());
        });
        kolomIdPelanggan.setPrefWidth(340);
        tabel.getColumns().add(kolomIdPelanggan);
        // Lebar kolom menyesuaikan ruang tabel ketika ukuran jendela berubah.
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        // Izinkan komponen memakai sisa ruang saat jendela diperbesar.
        VBox.setVgrow(tabel, Priority.ALWAYS);
    }

    public void refresh() {
        tabel.getItems().setAll(pengelola.cariPelanggan(cari.getText()));
    }
}
