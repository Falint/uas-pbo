package id.ac.laundry.ui;

import id.ac.laundry.model.*;
import id.ac.laundry.service.PengelolaLaundry;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;

public final class FormPesanan extends VBox {
    private final PengelolaLaundry pengelola;
    private final ComboBox<Pelanggan> pelanggan = new ComboBox<>();
    private final ComboBox<LayananLaundry> layanan = new ComboBox<>();
    private final ObservableList<ItemPesanan> items = FXCollections.observableArrayList();
    private final Label total = new Label(TampilanUtama.rupiah(0));

    public FormPesanan(PengelolaLaundry pengelola, TampilanUtama ui) {
        super(14);
        this.pengelola = pengelola;
        setPadding(new Insets(22, 24, 16, 24));
        pelanggan.setId("pesanan-pelanggan");
        pelanggan.setMaxWidth(Double.MAX_VALUE);
        pelanggan.setPromptText("Tambahkan pelanggan di layar Pelanggan terlebih dahulu");
        layanan.setId("pesanan-layanan");
        layanan.getItems().setAll(pengelola.getLayanan());
        layanan.getSelectionModel().selectFirst();
        layanan.setMaxWidth(Double.MAX_VALUE);
        TextField jumlah = new TextField();
        jumlah.setId("pesanan-jumlah");
        Label satuan = new Label();
        Label tarif = new Label();
        Runnable info = () -> {
            LayananLaundry pilihan = layanan.getValue();
            satuan.setText("Berat/jumlah (" + pilihan.getSatuan() + ")");
            satuan.setLabelFor(jumlah);
            jumlah.setPromptText(pilihan.getJenis().equals("KILOAN") ? "Minimal 1 kg, contoh 1,25" : "Jumlah bulat, contoh 2");
            tarif.setText(TampilanUtama.rupiah(pilihan.getTarif()) + " / " + pilihan.getSatuan());
        };
        layanan.valueProperty().addListener((obs, lama, baru) -> info.run());
        info.run();
        Button tambah = new Button("Tambahkan item");
        tambah.setId("pesanan-tambah-item");
        tambah.setOnAction(event -> {
            try {
                ItemPesanan item = new ItemPesanan(layanan.getValue(), InputJumlah.baca(jumlah.getText()));
                var calon = new ArrayList<>(items);
                calon.add(item);
                PesananLaundry.hitungTotal(calon);
                items.setAll(calon);
                perbaruiTotal();
                jumlah.clear();
                jumlah.requestFocus();
            } catch (IllegalArgumentException error) {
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
        TableView<ItemPesanan> tabel = new TableView<>(items);
        tabel.setId("pesanan-items");
        tabel.setPlaceholder(new Label("Tambahkan cucian pertama ke pesanan ini."));
        tabel.getColumns().add(TampilanUtama.kolom("Layanan", i -> i.getLayanan().getNama(), 330));
        tabel.getColumns().add(TampilanUtama.kolom("Berat/jumlah", i -> i.getJumlah().toPlainString() + " " + i.getLayanan().getSatuan(), 170));
        tabel.getColumns().add(TampilanUtama.kolom("Tarif", i -> TampilanUtama.rupiah(i.getLayanan().getTarif()), 150));
        tabel.getColumns().add(TampilanUtama.kolom("Subtotal", i -> TampilanUtama.rupiah(i.getSubtotal()), 170));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(tabel, Priority.ALWAYS);
        Button hapus = new Button("Hapus item terpilih");
        hapus.setId("pesanan-hapus-item");
        hapus.disableProperty().bind(tabel.getSelectionModel().selectedItemProperty().isNull());
        hapus.setOnAction(event -> {
            items.remove(tabel.getSelectionModel().getSelectedItem());
            perbaruiTotal();
        });
        Button simpan = new Button("Simpan pesanan");
        simpan.setId("pesanan-simpan");
        simpan.getStyleClass().add("primary");
        simpan.disableProperty().bind(javafx.beans.binding.Bindings.isEmpty(items).or(pelanggan.valueProperty().isNull()));
        simpan.setOnAction(event -> {
            var id = pelanggan.getValue().getId();
            List<ItemPesanan> rincian = List.copyOf(items);
            ui.jalankan("Menyimpan pesanan", () -> pengelola.buatPesanan(id, rincian), order -> {
                items.clear();
                perbaruiTotal();
                ui.bukaPesanan(order);
            });
        });
        Region spasi = new Region();
        HBox.setHgrow(spasi, Priority.ALWAYS);
        total.setId("pesanan-total");
        total.getStyleClass().add("total");
        HBox footer = new HBox(16, hapus, spasi, new VBox(4, new Label("Total pesanan"), total), simpan);
        getChildren().addAll(TampilanUtama.heading("Pesanan baru"), TampilanUtama.field("Pelanggan", pelanggan),
                input, tabel, footer);
    }

    private void perbaruiTotal() {
        total.setText(TampilanUtama.rupiah(items.isEmpty() ? 0 : PesananLaundry.hitungTotal(items)));
    }

    public void refresh() {
        Pelanggan sebelumnya = pelanggan.getValue();
        pelanggan.getItems().setAll(pengelola.cariPelanggan(""));
        if (sebelumnya != null) {
            pelanggan.getItems().stream().filter(p -> p.getId().equals(sebelumnya.getId()))
                    .findFirst().ifPresent(pelanggan::setValue);
        }
        if (pelanggan.getValue() == null) { pelanggan.getSelectionModel().selectFirst(); }
    }

    public void pilihPelanggan(Pelanggan orang) { pelanggan.setValue(orang); }
}
