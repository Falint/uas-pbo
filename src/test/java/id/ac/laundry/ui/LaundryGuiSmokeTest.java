// Package test sama dengan class aplikasi yang diperiksa.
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
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

// Test GUI hanya aktif jika laundry.gui.tests=true dan membutuhkan sesi desktop.
@EnabledIfSystemProperty(named = "laundry.gui.tests", matches = "true")
// Class ini mengumpulkan pengujian; assertion gagal jika perilaku tidak sesuai harapan.
class LaundryGuiSmokeTest {
    // JUnit menyediakan folder sementara; test tidak menyentuh data laundry pengguna.
    @TempDir Path direktori;
    private TampilanUtama ui;
    private Stage stage;

    // Persiapan ini berjalan sekali sebelum seluruh test dalam class.
    @BeforeAll
    static void toolkit() throws Exception {
        // Latch membuat thread test menunggu sampai JavaFX selesai diinisialisasi.
        CountDownLatch siap = new CountDownLatch(1);
        Platform.startup(() -> {
            Platform.setImplicitExit(false);
            siap.countDown();
        });
        // Skenario hanya lulus bila kondisi berikut bernilai true.
        assertTrue(siap.await(10, TimeUnit.SECONDS), "JavaFX tidak siap.");
    }

    // Pembersihan ini berjalan sekali setelah seluruh test dalam class selesai.
    @AfterAll
    static void tutupToolkit() {
        Platform.exit();
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void mainMemuatDataDanMelepasKunci() throws Exception {
        String sebelumnya = System.getProperty("laundry.data.dir");
        System.setProperty("laundry.data.dir", direktori.toString());
        Main aplikasi = new Main();
        Stage jendela = fx(() -> {
            Stage hasil = new Stage();
            aplikasi.start(hasil);
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return hasil;
        });
        // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
        try {
            // Startup kini sinkron: setelah start selesai, layar utama harus sudah tersedia.
            assertInstanceOf(TampilanUtama.class, fx(() -> jendela.getScene().getRoot()));
            // Skenario hanya lulus bila kondisi berikut bernilai true.
            assertTrue(fx(() -> jendela.isShowing()));
            // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
            assertEquals(900, fx(() -> jendela.getMinWidth()));
        } finally {
            fx(() -> { jendela.close(); aplikasi.stop(); return null; });
            if (sebelumnya == null) {
                System.clearProperty("laundry.data.dir");
            } else {
                System.setProperty("laundry.data.dir", sebelumnya);
            }
        }
        // Resource dalam kurung ditutup otomatis sesudah blok selesai, termasuk ketika test gagal.
        try (PenyimpananFile file = new PenyimpananFile(direktori)) {
            // Skenario hanya lulus bila kondisi berikut bernilai true.
            assertTrue(file.muat().getPelanggan().isEmpty());
        }
    }

    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void pelangganPesananCampuranPembayaranStatusDanRestart() throws Exception {
        // Resource dalam kurung ditutup otomatis sesudah blok selesai, termasuk ketika test gagal.
        try (PenyimpananFile file = new PenyimpananFile(direktori)) {
            PengelolaLaundry pengelola = new PengelolaLaundry(file);
            buka(pengelola);
            // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
            try {
                fx(() -> {
                    teks("pelanggan-nama").setText("Ayu Demo");
                    teks("pelanggan-telepon").setText("081234567890");
                    tombol("pelanggan-tambah").fire();
                    tombol("pelanggan-tambah").fire();
                    // Kembalikan nilai ini kepada kode yang memanggil method.
                    return null;
                });
                pastikanTersimpan();
                // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
                assertEquals(1, fx(() -> pengelola.cariPelanggan("").size()));
                capture("pelanggan");
                fx(() -> { tombol("nav-pesanan").fire(); return null; });
                // Skenario hanya lulus bila kondisi berikut bernilai true.
                assertTrue(fx(() -> tombol("pesanan-simpan").isDisabled()));

                fx(() -> { teks("pesanan-jumlah").setText("0.5"); return null; });
                // Jadwalkan pekerjaan di thread JavaFX; kontrol GUI tidak boleh diubah dari thread test.
                Platform.runLater(() -> tombol("pesanan-tambah-item").fire());
                tutupDialog();
                // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
                assertEquals(0, fx(() -> ((TableView<?>) ui.lookup("#pesanan-items")).getItems().size()));
                fx(() -> {
                    teks("pesanan-jumlah").setText("1,25");
                    tombol("pesanan-tambah-item").fire();
                    ((ComboBox<?>) ui.lookup("#pesanan-layanan")).getSelectionModel().select(1);
                    teks("pesanan-jumlah").setText("2");
                    tombol("pesanan-tambah-item").fire();
                    // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
                    assertEquals(TampilanUtama.rupiah(48_750), ((Label) ui.lookup("#pesanan-total")).getText());
                    // Kembalikan nilai ini kepada kode yang memanggil method.
                    return null;
                });
                capture("pesanan-baru");
                fx(() -> {
                    // Simpan referensi karena klik pertama langsung berpindah ke layar daftar.
                    ButtonBase tombolSimpan = tombol("pesanan-simpan");
                    tombolSimpan.fire();
                    // Draft sudah kosong; klik kedua pada tombol yang sama harus diabaikan.
                    tombolSimpan.fire();
                    // Kembalikan nilai ini kepada kode yang memanggil method.
                    return null;
                });
                pastikanTersimpan();
                // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
                assertEquals(1, fx(() -> pengelola.cariPesanan("").size()));
                // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
                assertEquals(48_750, fx(() -> pengelola.cariPesanan("").getFirst().getTotal()));
                // Skenario hanya lulus bila kondisi berikut bernilai true.
                assertTrue(fx(() -> tombol("daftar-selesai").isDisabled()));
                fx(() -> { tombol("daftar-proses").fire(); return null; });
                pastikanTersimpan();
                fx(() -> { tombol("daftar-siap").fire(); return null; });
                pastikanTersimpan();
                // Skenario hanya lulus bila kondisi berikut bernilai true.
                assertTrue(fx(() -> tombol("daftar-selesai").isDisabled()));
                // Jadwalkan pekerjaan di thread JavaFX; kontrol GUI tidak boleh diubah dari thread test.
                Platform.runLater(() -> tombol("daftar-bayar").fire());
                tutupDialog();
                pastikanTersimpan();
                // Skenario hanya lulus bila kondisi berikut bernilai true.
                assertTrue(fx(() -> tombol("daftar-bayar").isDisabled()));
                // Jadwalkan pekerjaan di thread JavaFX; kontrol GUI tidak boleh diubah dari thread test.
                Platform.runLater(() -> tombol("daftar-selesai").fire());
                tutupDialog();
                pastikanTersimpan();
                // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
                assertEquals(StatusPesanan.SELESAI, fx(() -> pengelola.cariPesanan("").getFirst().getStatus()));
                capture("daftar-pesanan");
                fx(() -> {
                    stage.setWidth(900);
                    stage.setHeight(600);
                    teks("daftar-cari").setText("tidak ada");
                    // Skenario hanya lulus bila kondisi berikut bernilai true.
                    assertTrue(((TableView<?>) ui.lookup("#daftar-tabel")).getItems().isEmpty());
                    // Skenario hanya lulus bila kondisi berikut bernilai true.
                    assertTrue(tombol("daftar-bayar").isDisabled());
                    teks("daftar-cari").clear();
                    // Kembalikan nilai ini kepada kode yang memanggil method.
                    return null;
                });
                capture("daftar-minimum");
                fx(() -> {
                    tombol("nav-pesanan").fire();
                    // Skenario hanya lulus bila kondisi berikut bernilai true.
                    assertTrue(tombol("pesanan-simpan").isDisabled());
                    teks("pesanan-jumlah").setText("1");
                    tombol("pesanan-tambah-item").fire();
                    // Kembalikan nilai ini kepada kode yang memanggil method.
                    return null;
                });
                Path target = direktori.resolve("laundry.json");
                Path cadangan = direktori.resolve("sebelum-gagal.json");
                Files.move(target, cadangan);
                Files.createDirectory(target);
                // Tulis data uji ke folder sementara untuk memeriksa perilaku pembacaan atau kegagalan.
                Files.writeString(target.resolve("penanda"), "jangan hilang");
                // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
                try {
                    // Dialog menunggu input; jadwalkan klik agar thread test tetap bisa menutupnya.
                    Platform.runLater(() -> tombol("pesanan-simpan").fire());
                    tutupDialog();
                    // Skenario hanya lulus bila kondisi berikut bernilai false.
                    assertFalse(fx(() -> ui.isDisabled()));
                    // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
                    assertEquals(1, fx(() -> ((TableView<?>) ui.lookup("#pesanan-items")).getItems().size()));
                    // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
                    assertEquals(1, fx(() -> pengelola.cariPesanan("").size()));
                    // Skenario hanya lulus bila kondisi berikut bernilai true.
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
        // Resource dalam kurung ditutup otomatis sesudah blok selesai, termasuk ketika test gagal.
        try (PenyimpananFile file = new PenyimpananFile(direktori)) {
            PengelolaLaundry pulih = new PengelolaLaundry(file);
            // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
            assertEquals(StatusPesanan.SELESAI, pulih.cariPesanan("").getFirst().getStatus());
            // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
            assertEquals(48_750, pulih.cariPesanan("").getFirst().getPembayaran().getNominal());
            buka(pulih);
            // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
            try {
                fx(() -> {
                    tombol("nav-daftar").fire();
                    ui.applyCss();
                    ui.layout();
                    // Skenario hanya lulus bila kondisi berikut bernilai true.
                    assertTrue(((TextArea) ui.lookup("#daftar-rincian")).getText().contains("Ayu Demo"));
                    // Skenario hanya lulus bila kondisi berikut bernilai true.
                    assertTrue(tombol("daftar-selesai").isDisabled());
                    // Kembalikan nilai ini kepada kode yang memanggil method.
                    return null;
                });
            } finally {
                fx(() -> { stage.close(); return null; });
            }
        }
    }

    private void buka(PengelolaLaundry pengelola) throws Exception {
        fx(() -> {
            ui = new TampilanUtama(pengelola);
            Scene scene = new Scene(ui, 1100, 700);
            scene.getStylesheets().add(getClass().getResource("/id/ac/laundry/laundry.css").toExternalForm());
            stage = new Stage();
            stage.setScene(scene);
            stage.show();
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return null;
        });
    }

    private TextField teks(String id) {
        return (TextField) ui.lookup("#" + id);
    }
    private ButtonBase tombol(String id) {
        return (ButtonBase) ui.lookup("#" + id);
    }

    private void pastikanTersimpan() throws Exception {
        // Operasi sinkron sudah selesai saat handler kembali; cukup periksa pesan hasilnya.
        // Argumen pertama adalah hasil yang diharapkan; argumen kedua adalah hasil yang diperiksa.
        assertEquals("Perubahan tersimpan.", fx(() -> ((Label) ui.lookup("#pesan-status")).getText()));
    }

    private void tutupDialog() throws Exception {
        long batas = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (!fx(() -> {
            // Periksa setiap elemen daftar satu per satu.
            for (Window window : List.copyOf(Window.getWindows())) {
                if (window.isShowing() && window.getScene().getRoot() instanceof DialogPane) {
                    // Cast memberi tahu Java bahwa root jendela ini adalah DialogPane.
                    DialogPane pane = (DialogPane) window.getScene().getRoot();
                    Button tombolOk = (Button) pane.lookupButton(ButtonType.OK);
                    tombolOk.fire();
                    // Kembalikan nilai ini kepada kode yang memanggil method.
                    return true;
                }
            }
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return false;
        })) {
            // Skenario hanya lulus bila kondisi berikut bernilai true.
            assertTrue(System.nanoTime() < batas, "Dialog tidak muncul.");
            // Beri waktu singkat agar thread JavaFX sempat menangani pekerjaan yang dijadwalkan.
            Thread.sleep(20);
        }
    }

    private void capture(String nama) throws Exception {
        fx(() -> {
            ui.applyCss();
            ui.layout();
            javafx.scene.image.WritableImage gambar = ui.snapshot(null, null);
            int lebar = (int) gambar.getWidth();
            int tinggi = (int) gambar.getHeight();
            BufferedImage png = new BufferedImage(lebar, tinggi, BufferedImage.TYPE_INT_ARGB);
            gambar.getPixelReader().getPixels(0, 0, lebar, tinggi, PixelFormat.getIntArgbInstance(),
                    ((DataBufferInt) png.getRaster().getDataBuffer()).getData(), 0, lebar);
            Path tujuan = Path.of("target", "gui-smoke", nama + ".png");
            Files.createDirectories(tujuan.getParent());
            // Skenario hanya lulus bila kondisi berikut bernilai true.
            assertTrue(ImageIO.write(png, "png", tujuan.toFile()));
            // Kembalikan nilai ini kepada kode yang memanggil method.
            return null;
        });
    }

    // Helper khusus test. T adalah tipe hasil, misalnya String, Boolean, atau Stage.
    // JavaFX mewajibkan akses kontrol pada thread GUI; thread test menunggu hasilnya di sini.
    private static <T> T fx(Callable<T> operasi) throws Exception {
        // Wadah pekerjaan ini memungkinkan thread test menunggu hasil dari thread JavaFX.
        FutureTask<T> task = new FutureTask<>(operasi);
        // Jadwalkan pekerjaan di thread JavaFX; kontrol GUI tidak boleh diubah dari thread test.
        Platform.runLater(task);
        return task.get(15, TimeUnit.SECONDS);
    }
}
