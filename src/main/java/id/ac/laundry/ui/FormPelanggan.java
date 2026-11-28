package id.ac.laundry.ui;

import id.ac.laundry.model.Pelanggan;
import id.ac.laundry.service.PengelolaLaundry;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public final class FormPelanggan extends VBox {
    private final PengelolaLaundry pengelola;
    private final TextField cari = new TextField();
    private final TableView<Pelanggan> tabel = new TableView<>();

    public FormPelanggan(PengelolaLaundry pengelola, TampilanUtama ui) {
        super(16);
        this.pengelola = pengelola;
        setPadding(new Insets(22, 24, 16, 24));
        TextField nama = new TextField();
        nama.setId("pelanggan-nama");
        nama.setPromptText("Nama pelanggan");
        TextField telepon = new TextField();
        telepon.setId("pelanggan-telepon");
        telepon.setPromptText("Contoh: 081234567890");
        Button tambah = new Button("Tambahkan pelanggan");
        tambah.setId("pelanggan-tambah");
        tambah.getStyleClass().add("primary");
        tambah.setOnAction(event -> {
            String namaBaru = nama.getText();
            String nomor = telepon.getText();
            ui.jalankan("Menyimpan pelanggan", () -> pengelola.tambahPelanggan(namaBaru, nomor), orang -> {
                nama.clear();
                telepon.clear();
                ui.pilihPelanggan(orang);
            });
        });
        VBox inputNama = TampilanUtama.field("Nama", nama);
        VBox inputTelepon = TampilanUtama.field("Telepon · 8–15 digit", telepon);
        HBox.setHgrow(inputNama, Priority.ALWAYS);
        HBox.setHgrow(inputTelepon, Priority.ALWAYS);
        tambah.setMinWidth(Region.USE_PREF_SIZE);
        HBox input = new HBox(16, inputNama, inputTelepon, tambah);
        input.setAlignment(javafx.geometry.Pos.BOTTOM_LEFT);
        cari.setId("pelanggan-cari");
        cari.setPromptText("Cari nama atau nomor telepon");
        cari.textProperty().addListener((obs, lama, baru) -> refresh());
        tabel.setId("pelanggan-tabel");
        tabel.setPlaceholder(new Label("Belum ada pelanggan yang cocok. Tambahkan pelanggan atau ubah pencarian."));
        tabel.getColumns().add(TampilanUtama.kolom("Nama", Pelanggan::getNama, 260));
        tabel.getColumns().add(TampilanUtama.kolom("Telepon", Pelanggan::getTelepon, 230));
        tabel.getColumns().add(TampilanUtama.kolom("ID pelanggan", p -> p.getId().toString(), 340));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(tabel, Priority.ALWAYS);
        getChildren().addAll(TampilanUtama.heading("Pelanggan"), input,
                TampilanUtama.field("Pencarian pelanggan", cari), tabel);
    }

    public void refresh() { tabel.getItems().setAll(pengelola.cariPelanggan(cari.getText())); }
}
