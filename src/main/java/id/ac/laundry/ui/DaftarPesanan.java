package id.ac.laundry.ui;

import id.ac.laundry.model.PesananLaundry;
import id.ac.laundry.model.StatusPesanan;
import id.ac.laundry.service.PengelolaLaundry;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.UUID;

public final class DaftarPesanan extends VBox {
    private final PengelolaLaundry pengelola;
    private final TextField cari = new TextField();
    private final TableView<PesananLaundry> tabel = new TableView<>();
    private final TextArea rincian = new TextArea();
    private final Button proses = new Button("Mulai proses");
    private final Button siap = new Button("Tandai siap diambil");
    private final Button bayar = new Button("Catat pembayaran lunas");
    private final Button selesai = new Button("Selesaikan / diambil");

    public DaftarPesanan(PengelolaLaundry pengelola, TampilanUtama ui) {
        super(12);
        this.pengelola = pengelola;
        setPadding(new Insets(22, 24, 16, 24));
        cari.setId("daftar-cari");
        cari.setPromptText("Cari ID pesanan, nama, atau telepon pelanggan");
        cari.textProperty().addListener((obs, lama, baru) -> refresh());
        tabel.setId("daftar-tabel");
        tabel.setPlaceholder(new Label("Belum ada pesanan yang cocok. Buat pesanan atau ubah pencarian."));
        tabel.getColumns().add(TampilanUtama.kolom("ID", p -> p.getId().toString().substring(0, 8), 100));
        tabel.getColumns().add(TampilanUtama.kolom("Pelanggan", p -> p.getPelanggan().getNama(), 190));
        tabel.getColumns().add(TampilanUtama.kolom("Diterima", p -> TampilanUtama.waktu(p.getWaktu()), 200));
        tabel.getColumns().add(TampilanUtama.kolom("Status", p -> p.getStatus().toString(), 150));
        tabel.getColumns().add(TampilanUtama.kolom("Pembayaran", p -> p.getPembayaran().isPresent() ? "Lunas" : "Belum lunas", 130));
        tabel.getColumns().add(TampilanUtama.kolom("Total", p -> TampilanUtama.rupiah(p.getTotal()), 130));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabel.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> detail());
        rincian.setId("daftar-rincian");
        rincian.setEditable(false);
        rincian.setWrapText(true);
        rincian.setPrefRowCount(7);
        SplitPane bagian = new SplitPane(tabel, rincian);
        bagian.setOrientation(javafx.geometry.Orientation.VERTICAL);
        bagian.setDividerPositions(0.58);
        VBox.setVgrow(bagian, Priority.ALWAYS);
        proses.setId("daftar-proses");
        siap.setId("daftar-siap");
        bayar.setId("daftar-bayar");
        selesai.setId("daftar-selesai");
        bayar.getStyleClass().add("primary");
        proses.setOnAction(event -> {
            var id = terpilih().getId();
            ui.jalankan("Memperbarui status", () -> pengelola.prosesPesanan(id), p -> {});
        });
        siap.setOnAction(event -> {
            var id = terpilih().getId();
            ui.jalankan("Memperbarui status", () -> pengelola.siapkanPesanan(id), p -> {});
        });
        bayar.setOnAction(event -> {
            PesananLaundry order = terpilih();
            if (ui.konfirmasi("Catat pembayaran lunas?", "Pastikan pembayaran " + TampilanUtama.rupiah(order.getTotal())
                    + " sudah diterima. Pembayaran tidak dapat dibatalkan dari aplikasi.")) {
                ui.jalankan("Menyimpan pembayaran", () -> pengelola.bayarPesanan(order.getId(), order.getTotal()), p -> {});
            }
        });
        selesai.setOnAction(event -> {
            var id = terpilih().getId();
            if (ui.konfirmasi("Serahkan cucian dan selesaikan?", "Pastikan cucian diserahkan kepada pelanggan yang sesuai.")) {
                ui.jalankan("Menyelesaikan pesanan", () -> pengelola.selesaikanPesanan(id), p -> {});
            }
        });
        FlowPane tindakan = new FlowPane(10, 10, proses, siap, bayar, selesai);
        getChildren().addAll(TampilanUtama.heading("Daftar pesanan"),
                TampilanUtama.field("Pencarian pesanan", cari), bagian, tindakan);
        detail();
    }

    private PesananLaundry terpilih() { return tabel.getSelectionModel().getSelectedItem(); }

    public void refresh() {
        UUID id = terpilih() == null ? null : terpilih().getId();
        tabel.getItems().setAll(pengelola.cariPesanan(cari.getText()).reversed());
        if (id != null) { pilihBaris(id); }
        if (terpilih() == null) { tabel.getSelectionModel().selectFirst(); }
        detail();
    }

    public void pilih(UUID id) {
        cari.clear();
        refresh();
        pilihBaris(id);
    }

    private void pilihBaris(UUID id) {
        tabel.getItems().stream().filter(p -> p.getId().equals(id)).findFirst()
                .ifPresent(p -> tabel.getSelectionModel().select(p));
    }

    private void detail() {
        PesananLaundry order = terpilih();
        proses.setDisable(order == null || order.getStatus() != StatusPesanan.DITERIMA);
        siap.setDisable(order == null || order.getStatus() != StatusPesanan.DIPROSES);
        bayar.setDisable(order == null || order.getPembayaran().isPresent());
        selesai.setDisable(order == null || order.getStatus() != StatusPesanan.SIAP_DIAMBIL
                || order.getPembayaran().isEmpty());
        if (order == null) {
            rincian.setText("Pilih pesanan untuk melihat rincian dan tindakan yang tersedia.");
            return;
        }
        StringBuilder teks = new StringBuilder("Pesanan ").append(order.getId()).append('\n')
                .append(order.getPelanggan()).append("\nDiterima: ").append(TampilanUtama.waktu(order.getWaktu()))
                .append("\nStatus: ").append(order.getStatus()).append("\n\n");
        order.getItems().forEach(item -> teks.append(item.getLayanan().getNama()).append(" · ")
                .append(item.getJumlah().toPlainString()).append(' ').append(item.getLayanan().getSatuan())
                .append(" @ ").append(TampilanUtama.rupiah(item.getLayanan().getTarif()))
                .append(" = ").append(TampilanUtama.rupiah(item.getSubtotal())).append('\n'));
        teks.append("\nTotal: ").append(TampilanUtama.rupiah(order.getTotal()));
        order.getPembayaran().ifPresentOrElse(p -> teks.append("\nLunas: ")
                .append(TampilanUtama.waktu(p.getWaktu())).append("\nID pembayaran: ").append(p.getId()),
                () -> teks.append("\nBelum lunas"));
        rincian.setText(teks.toString());
    }
}
