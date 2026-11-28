package id.ac.laundry.ui;

import id.ac.laundry.Main;
import id.ac.laundry.model.StatusPesanan;
import id.ac.laundry.penyimpanan.PenyimpananFile;
import id.ac.laundry.service.PengelolaLaundry;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.PixelFormat;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named = "laundry.gui.tests", matches = "true")
class LaundryGuiSmokeTest {
    @TempDir Path direktori;
    private TampilanUtama ui;
    private Stage stage;

    @BeforeAll
    static void toolkit() throws Exception {
        CountDownLatch siap = new CountDownLatch(1);
        Platform.startup(() -> {
            Platform.setImplicitExit(false);
            siap.countDown();
        });
        assertTrue(siap.await(10, TimeUnit.SECONDS), "JavaFX tidak siap.");
    }

    @AfterAll
    static void tutupToolkit() { Platform.exit(); }

    @Test
    void mainMemuatDiBackgroundDanMelepasKunci() throws Exception {
        String sebelumnya = System.getProperty("laundry.data.dir");
        System.setProperty("laundry.data.dir", direktori.toString());
        Main aplikasi = new Main();
        Stage jendela = fx(() -> {
            Stage hasil = new Stage();
            aplikasi.start(hasil);
            return hasil;
        });
        try {
            long batas = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
            while (!fx(() -> jendela.getScene().getRoot() instanceof TampilanUtama)) {
                assertTrue(System.nanoTime() < batas, "Main tidak selesai memuat data.");
                Thread.sleep(20);
            }
            assertTrue(fx(jendela::isShowing));
            assertEquals(900, fx(jendela::getMinWidth));
        } finally {
            fx(() -> { jendela.close(); aplikasi.stop(); return null; });
            if (sebelumnya == null) {
                System.clearProperty("laundry.data.dir");
            } else {
                System.setProperty("laundry.data.dir", sebelumnya);
            }
        }
        try (var file = new PenyimpananFile(direktori)) {
            assertTrue(file.muat().pelanggan().isEmpty());
        }
    }

    @Test
    void pelangganPesananCampuranPembayaranStatusDanRestart() throws Exception {
        try (var file = new PenyimpananFile(direktori); ExecutorService executor = Executors.newSingleThreadExecutor()) {
            PengelolaLaundry app = new PengelolaLaundry(file);
            buka(app, executor);
            try {
                fx(() -> {
                    teks("pelanggan-nama").setText("Ayu Demo");
                    teks("pelanggan-telepon").setText("081234567890");
                    tombol("pelanggan-tambah").fire();
                    tombol("pelanggan-tambah").fire();
                    return null;
                });
                tungguSimpan();
                assertEquals(1, fx(() -> app.cariPelanggan("").size()));
                capture("pelanggan");
                fx(() -> { tombol("nav-pesanan").fire(); return null; });
                assertTrue(fx(() -> tombol("pesanan-simpan").isDisabled()));

                fx(() -> { teks("pesanan-jumlah").setText("0.5"); return null; });
                Platform.runLater(() -> tombol("pesanan-tambah-item").fire());
                tutupDialog();
                assertEquals(0, fx(() -> ((TableView<?>) ui.lookup("#pesanan-items")).getItems().size()));
                fx(() -> {
                    teks("pesanan-jumlah").setText("1,25");
                    tombol("pesanan-tambah-item").fire();
                    ((ComboBox<?>) ui.lookup("#pesanan-layanan")).getSelectionModel().select(1);
                    teks("pesanan-jumlah").setText("2");
                    tombol("pesanan-tambah-item").fire();
                    assertEquals(TampilanUtama.rupiah(48_750), ((Label) ui.lookup("#pesanan-total")).getText());
                    return null;
                });
                capture("pesanan-baru");
                fx(() -> {
                    tombol("pesanan-simpan").fire();
                    tombol("pesanan-simpan").fire();
                    return null;
                });
                tungguSimpan();
                assertEquals(1, fx(() -> app.cariPesanan("").size()));
                assertEquals(48_750, fx(() -> app.cariPesanan("").getFirst().getTotal()));
                assertTrue(fx(() -> tombol("daftar-selesai").isDisabled()));
                fx(() -> { tombol("daftar-proses").fire(); return null; });
                tungguSimpan();
                fx(() -> { tombol("daftar-siap").fire(); return null; });
                tungguSimpan();
                assertTrue(fx(() -> tombol("daftar-selesai").isDisabled()));
                Platform.runLater(() -> tombol("daftar-bayar").fire());
                tutupDialog();
                tungguSimpan();
                assertTrue(fx(() -> tombol("daftar-bayar").isDisabled()));
                Platform.runLater(() -> tombol("daftar-selesai").fire());
                tutupDialog();
                tungguSimpan();
                assertEquals(StatusPesanan.SELESAI, fx(() -> app.cariPesanan("").getFirst().getStatus()));
                capture("daftar-pesanan");
                fx(() -> {
                    stage.setWidth(900);
                    stage.setHeight(600);
                    teks("daftar-cari").setText("tidak ada");
                    assertTrue(((TableView<?>) ui.lookup("#daftar-tabel")).getItems().isEmpty());
                    assertTrue(tombol("daftar-bayar").isDisabled());
                    teks("daftar-cari").clear();
                    return null;
                });
                capture("daftar-minimum");
                fx(() -> {
                    tombol("nav-pesanan").fire();
                    assertTrue(tombol("pesanan-simpan").isDisabled());
                    teks("pesanan-jumlah").setText("1");
                    tombol("pesanan-tambah-item").fire();
                    return null;
                });
                Path target = direktori.resolve("laundry.json");
                Path cadangan = direktori.resolve("sebelum-gagal.json");
                Files.move(target, cadangan);
                Files.createDirectory(target);
                Files.writeString(target.resolve("penanda"), "jangan hilang");
                try {
                    fx(() -> { tombol("pesanan-simpan").fire(); return null; });
                    tutupDialog();
                    assertFalse(fx(ui::isDisabled));
                    assertEquals(1, fx(() -> ((TableView<?>) ui.lookup("#pesanan-items")).getItems().size()));
                    assertEquals(1, fx(() -> app.cariPesanan("").size()));
                    assertTrue(fx(() -> ((Label) ui.lookup("#pesan-status")).getText().contains("gagal")));
                } finally {
                    Files.delete(target.resolve("penanda"));
                    Files.delete(target);
                    Files.move(cadangan, target);
                }
            } finally {
                fx(() -> { stage.close(); return null; });
            }
        }
        try (var file = new PenyimpananFile(direktori); ExecutorService executor = Executors.newSingleThreadExecutor()) {
            PengelolaLaundry pulih = new PengelolaLaundry(file);
            assertEquals(StatusPesanan.SELESAI, pulih.cariPesanan("").getFirst().getStatus());
            assertEquals(48_750, pulih.cariPesanan("").getFirst().getPembayaran().orElseThrow().getNominal());
            buka(pulih, executor);
            try {
                fx(() -> {
                    tombol("nav-daftar").fire();
                    ui.applyCss();
                    ui.layout();
                    assertTrue(((TextArea) ui.lookup("#daftar-rincian")).getText().contains("Ayu Demo"));
                    assertTrue(tombol("daftar-selesai").isDisabled());
                    return null;
                });
            } finally {
                fx(() -> { stage.close(); return null; });
            }
        }
    }

    private void buka(PengelolaLaundry app, ExecutorService executor) throws Exception {
        fx(() -> {
            ui = new TampilanUtama(app, executor);
            Scene scene = new Scene(ui, 1100, 700);
            scene.getStylesheets().add(getClass().getResource("/id/ac/laundry/laundry.css").toExternalForm());
            stage = new Stage();
            stage.setScene(scene);
            stage.show();
            return null;
        });
    }

    private TextField teks(String id) { return (TextField) ui.lookup("#" + id); }
    private ButtonBase tombol(String id) { return (ButtonBase) ui.lookup("#" + id); }

    private void tungguSimpan() throws Exception {
        long batas = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (fx(ui::isDisabled)) {
            assertTrue(System.nanoTime() < batas, "Operasi simpan tidak selesai.");
            Thread.sleep(20);
        }
        assertEquals("Perubahan tersimpan.", fx(() -> ((Label) ui.lookup("#pesan-status")).getText()));
    }

    private void tutupDialog() throws Exception {
        long batas = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (!fx(() -> {
            for (Window window : List.copyOf(Window.getWindows())) {
                if (window.isShowing() && window.getScene().getRoot() instanceof DialogPane pane) {
                    ((Button) pane.lookupButton(ButtonType.OK)).fire();
                    return true;
                }
            }
            return false;
        })) {
            assertTrue(System.nanoTime() < batas, "Dialog tidak muncul.");
            Thread.sleep(20);
        }
    }

    private void capture(String nama) throws Exception {
        fx(() -> {
            ui.applyCss();
            ui.layout();
            var gambar = ui.snapshot(null, null);
            int lebar = (int) gambar.getWidth();
            int tinggi = (int) gambar.getHeight();
            BufferedImage png = new BufferedImage(lebar, tinggi, BufferedImage.TYPE_INT_ARGB);
            gambar.getPixelReader().getPixels(0, 0, lebar, tinggi, PixelFormat.getIntArgbInstance(),
                    ((DataBufferInt) png.getRaster().getDataBuffer()).getData(), 0, lebar);
            Path tujuan = Path.of("target", "gui-smoke", nama + ".png");
            Files.createDirectories(tujuan.getParent());
            assertTrue(ImageIO.write(png, "png", tujuan.toFile()));
            return null;
        });
    }

    private static <T> T fx(Callable<T> operasi) throws Exception {
        FutureTask<T> task = new FutureTask<>(operasi);
        Platform.runLater(task);
        return task.get(15, TimeUnit.SECONDS);
    }
}
