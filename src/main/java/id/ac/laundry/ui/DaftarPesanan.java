// Package mengelompokkan class; nama ini mengikuti susunan folder di dalam src/main/java.
package id.ac.laundry.ui;

import id.ac.laundry.model.PesananLaundry;
import id.ac.laundry.model.ItemPesanan;
import id.ac.laundry.model.Pembayaran;
import id.ac.laundry.model.StatusPesanan;
import id.ac.laundry.service.PengelolaLaundry;
import javafx.geometry.Insets;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.Collections;
import java.io.IOException;

// Layar membaca daftar pesanan serta menyediakan tombol status dan pembayaran.
public final class DaftarPesanan extends VBox {
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final PengelolaLaundry pengelola;
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final TextField cari = new TextField();
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final TableView<PesananLaundry> tabel = new TableView<>();
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final TextArea rincian = new TextArea();
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final Button proses = new Button("Mulai proses");
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final Button siap = new Button("Tandai siap diambil");
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final Button bayar = new Button("Catat pembayaran lunas");
    // private membatasi akses dari luar; final melarang penggantian nilai field setelah diinisialisasi.
    private final Button selesai = new Button("Selesaikan / diambil");

    public DaftarPesanan(PengelolaLaundry pengelola, TampilanUtama ui) {
        super(12);
        // Simpan nilai ke field pengelola milik objek ini.
        this.pengelola = pengelola;
        setPadding(new Insets(22, 24, 16, 24));
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        cari.setId("daftar-cari");
        cari.setPromptText("Cari ID pesanan, nama, atau telepon pelanggan");
        // Listener dipanggil JavaFX ketika nilai input atau pilihan berubah.
        cari.textProperty().addListener((perubahan, nilaiLama, nilaiBaru) -> refresh());
        aturTabel();
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        rincian.setId("daftar-rincian");
        rincian.setEditable(false);
        rincian.setWrapText(true);
        rincian.setPrefRowCount(7);
        SplitPane bagian = new SplitPane(tabel, rincian);
        bagian.setOrientation(javafx.geometry.Orientation.VERTICAL);
        bagian.setDividerPositions(0.58);
        // Izinkan komponen memakai sisa ruang saat jendela diperbesar.
        VBox.setVgrow(bagian, Priority.ALWAYS);
        FlowPane tindakan = buatTombolTindakan(ui);
        getChildren().addAll(TampilanUtama.heading("Daftar pesanan"),
                TampilanUtama.field("Pencarian pesanan", cari), bagian, tindakan);
        detail();
    }

    // Atur kolom dan pilihan baris tanpa mencampurnya dengan tindakan transaksi.
    private void aturTabel() {
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        tabel.setId("daftar-tabel");
        tabel.setPlaceholder(new Label("Belum ada pesanan yang cocok. Buat pesanan atau ubah pencarian."));
        TableColumn<PesananLaundry, String> kolomId = new TableColumn<>("ID");
        // JavaFX memanggil fungsi ini untuk mengambil teks setiap baris tabel.
        kolomId.setCellValueFactory(selTabel -> {
            PesananLaundry baris = selTabel.getValue();
            // TableView membutuhkan property JavaFX; wrapper membungkus teks biasa sebagai property baca.
            return new ReadOnlyStringWrapper(baris.getId());
        });
        kolomId.setPrefWidth(100);
        tabel.getColumns().add(kolomId);
        TableColumn<PesananLaundry, String> kolomPelanggan = new TableColumn<>("Pelanggan");
        // JavaFX memanggil fungsi ini untuk mengambil teks setiap baris tabel.
        kolomPelanggan.setCellValueFactory(selTabel -> {
            PesananLaundry baris = selTabel.getValue();
            // TableView membutuhkan property JavaFX; wrapper membungkus teks biasa sebagai property baca.
            return new ReadOnlyStringWrapper(baris.getPelanggan().getNama());
        });
        kolomPelanggan.setPrefWidth(190);
        tabel.getColumns().add(kolomPelanggan);
        TableColumn<PesananLaundry, String> kolomDiterima = new TableColumn<>("Diterima");
        // JavaFX memanggil fungsi ini untuk mengambil teks setiap baris tabel.
        kolomDiterima.setCellValueFactory(selTabel -> {
            PesananLaundry baris = selTabel.getValue();
            // TableView membutuhkan property JavaFX; wrapper membungkus teks biasa sebagai property baca.
            return new ReadOnlyStringWrapper(TampilanUtama.waktu(baris.getWaktu()));
        });
        kolomDiterima.setPrefWidth(200);
        tabel.getColumns().add(kolomDiterima);
        TableColumn<PesananLaundry, String> kolomStatus = new TableColumn<>("Status");
        // JavaFX memanggil fungsi ini untuk mengambil teks setiap baris tabel.
        kolomStatus.setCellValueFactory(selTabel -> {
            PesananLaundry baris = selTabel.getValue();
            // TableView membutuhkan property JavaFX; wrapper membungkus teks biasa sebagai property baca.
            return new ReadOnlyStringWrapper(baris.getStatus().getLabel());
        });
        kolomStatus.setPrefWidth(150);
        tabel.getColumns().add(kolomStatus);
        TableColumn<PesananLaundry, String> kolomPembayaran = new TableColumn<>("Pembayaran");
        // JavaFX memanggil fungsi ini untuk mengambil teks setiap baris tabel.
        kolomPembayaran.setCellValueFactory(selTabel -> {
            PesananLaundry baris = selTabel.getValue();
            String nilai = "Belum lunas";
            if (baris.isLunas()) {
                nilai = "Lunas";
            }
            // TableView membutuhkan property JavaFX; wrapper membungkus teks biasa sebagai property baca.
            return new ReadOnlyStringWrapper(nilai);
        });
        kolomPembayaran.setPrefWidth(130);
        tabel.getColumns().add(kolomPembayaran);
        TableColumn<PesananLaundry, String> kolomTotal = new TableColumn<>("Total");
        // JavaFX memanggil fungsi ini untuk mengambil teks setiap baris tabel.
        kolomTotal.setCellValueFactory(selTabel -> {
            PesananLaundry baris = selTabel.getValue();
            // TableView membutuhkan property JavaFX; wrapper membungkus teks biasa sebagai property baca.
            return new ReadOnlyStringWrapper(TampilanUtama.rupiah(baris.getTotal()));
        });
        kolomTotal.setPrefWidth(130);
        tabel.getColumns().add(kolomTotal);
        // Lebar kolom menyesuaikan ruang tabel ketika ukuran jendela berubah.
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        // Listener dipanggil JavaFX ketika nilai input atau pilihan berubah.
        tabel.getSelectionModel().selectedItemProperty().addListener((perubahan, nilaiLama, nilaiBaru) -> detail());
    }

    // Setiap handler membaca pilihan, memanggil pengelola, lalu menampilkan hasil.
    private FlowPane buatTombolTindakan(TampilanUtama ui) {
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        proses.setId("daftar-proses");
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        siap.setId("daftar-siap");
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        bayar.setId("daftar-bayar");
        // ID ini dipakai test GUI untuk menemukan kontrol yang tepat.
        selesai.setId("daftar-selesai");
        // Hubungkan komponen dengan aturan tampilan pada file laundry.css.
        bayar.getStyleClass().add("primary");
        // Isi lambda dijalankan saat tombol ditekan, bukan saat layar pertama kali dibuat.
        proses.setOnAction(event -> {
            String id = terpilih().getId();
            // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
            try {
                pengelola.prosesPesanan(id);
                ui.berhasil();
            } catch (IOException | IllegalArgumentException | IllegalStateException masalah) {
                // Tangani hanya jenis kegagalan yang disebutkan; jangan menganggap operasi berhasil.
                ui.tampilkanError(masalah);
            }
        });
        // Isi lambda dijalankan saat tombol ditekan, bukan saat layar pertama kali dibuat.
        siap.setOnAction(event -> {
            String id = terpilih().getId();
            // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
            try {
                pengelola.siapkanPesanan(id);
                ui.berhasil();
            } catch (IOException | IllegalArgumentException | IllegalStateException masalah) {
                // Tangani hanya jenis kegagalan yang disebutkan; jangan menganggap operasi berhasil.
                ui.tampilkanError(masalah);
            }
        });
        // Isi lambda dijalankan saat tombol ditekan, bukan saat layar pertama kali dibuat.
        bayar.setOnAction(event -> {
            PesananLaundry pesanan = terpilih();
            if (ui.konfirmasi("Catat pembayaran lunas?", "Pastikan pembayaran " + TampilanUtama.rupiah(pesanan.getTotal())
                    + " sudah diterima. Pembayaran tidak dapat dibatalkan dari aplikasi.")) {
                // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
                try {
                    pengelola.bayarPesanan(pesanan.getId(), pesanan.getTotal());
                    ui.berhasil();
                } catch (IOException | IllegalArgumentException | IllegalStateException masalah) {
                    // Tangani hanya jenis kegagalan yang disebutkan; jangan menganggap operasi berhasil.
                    ui.tampilkanError(masalah);
                }
            }
        });
        // Isi lambda dijalankan saat tombol ditekan, bukan saat layar pertama kali dibuat.
        selesai.setOnAction(event -> {
            String id = terpilih().getId();
            if (ui.konfirmasi("Serahkan cucian dan selesaikan?", "Pastikan cucian diserahkan kepada pelanggan yang sesuai.")) {
                // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
                try {
                    pengelola.selesaikanPesanan(id);
                    ui.berhasil();
                } catch (IOException | IllegalArgumentException | IllegalStateException masalah) {
                    // Tangani hanya jenis kegagalan yang disebutkan; jangan menganggap operasi berhasil.
                    ui.tampilkanError(masalah);
                }
            }
        });
        FlowPane tindakan = new FlowPane(10, 10, proses, siap, bayar, selesai);
        return tindakan;
    }

    private PesananLaundry terpilih() {
        return tabel.getSelectionModel().getSelectedItem();
    }

    public void refresh() {
        String id = null;
        if (terpilih() != null) {
            id = terpilih().getId();
        }
        ArrayList<PesananLaundry> hasil = new ArrayList<>(pengelola.cariPesanan(cari.getText()));
        // Balik urutan supaya pesanan terbaru berada di atas.
        Collections.reverse(hasil);
        tabel.getItems().setAll(hasil);
        if (id != null) {
            pilihBaris(id);
        }
        if (terpilih() == null) {
            tabel.getSelectionModel().selectFirst();
        }
        detail();
    }

    public void pilih(String id) {
        cari.clear();
        refresh();
        pilihBaris(id);
    }

    private void pilihBaris(String id) {
        // Periksa setiap elemen daftar satu per satu.
        for (PesananLaundry pesanan : tabel.getItems()) {
            if (pesanan.getId().equals(id)) {
                tabel.getSelectionModel().select(pesanan);
                // Keluar dari perulangan setelah data yang dicari ditemukan.
                break;
            }
        }
    }

    private void detail() {
        PesananLaundry pesanan = terpilih();
        proses.setDisable(pesanan == null || pesanan.getStatus() != StatusPesanan.DITERIMA);
        siap.setDisable(pesanan == null || pesanan.getStatus() != StatusPesanan.DIPROSES);
        bayar.setDisable(pesanan == null || pesanan.isLunas());
        selesai.setDisable(pesanan == null || pesanan.getStatus() != StatusPesanan.SIAP_DIAMBIL
                || !pesanan.isLunas());
        if (pesanan == null) {
            rincian.setText("Pilih pesanan untuk melihat rincian dan tindakan yang tersedia.");
            return;
        }
        // StringBuilder menyusun teks panjang sedikit demi sedikit.
        StringBuilder teks = new StringBuilder();
        teks.append("Pesanan ");
        teks.append(pesanan.getId());
        teks.append("\n");
        teks.append(pesanan.getPelanggan().getNama()).append(" — ").append(pesanan.getPelanggan().getTelepon());
        teks.append("\nDiterima: ");
        teks.append(TampilanUtama.waktu(pesanan.getWaktu()));
        teks.append("\nStatus: ");
        teks.append(pesanan.getStatus().getLabel());
        teks.append("\n\n");
        // Periksa setiap elemen daftar satu per satu.
        for (ItemPesanan item : pesanan.getItems()) {
            teks.append(item.getLayanan().getNama());
            teks.append(" · ");
            teks.append(item.getJumlah().toPlainString());
            teks.append(" ");
            teks.append(item.getLayanan().getSatuan());
            teks.append(" @ ");
            teks.append(TampilanUtama.rupiah(item.getLayanan().getTarif()));
            teks.append(" = ");
            teks.append(TampilanUtama.rupiah(item.getSubtotal()));
            teks.append("\n");
        }
        teks.append("\nTotal: ");
        teks.append(TampilanUtama.rupiah(pesanan.getTotal()));
        if (pesanan.isLunas()) {
            Pembayaran pembayaran = pesanan.getPembayaran();
            teks.append("\nLunas: ");
            teks.append(TampilanUtama.waktu(pembayaran.getWaktu()));
            teks.append("\nID pembayaran: ");
            teks.append(pembayaran.getId());
        } else {
            teks.append("\nBelum lunas");
        }
        rincian.setText(teks.toString());
    }
}
