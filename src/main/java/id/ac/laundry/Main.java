// Package mengelompokkan class; nama ini mengikuti susunan folder di dalam src/main/java.
package id.ac.laundry;

import id.ac.laundry.penyimpanan.PenyimpananFile;
import id.ac.laundry.service.PengelolaLaundry;
import id.ac.laundry.ui.TampilanUtama;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import java.io.IOException;
import java.nio.file.Path;

// Application adalah class induk JavaFX yang menyediakan siklus hidup aplikasi.
public class Main extends Application {
    private PenyimpananFile penyimpanan;

    // JavaFX memanggil start setelah launch menyiapkan sistem jendela.
    @Override
    public void start(Stage stage) {
        // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
        try {
            // user.home membaca folder pengguna tanpa menanam path khusus Linux atau Windows.
            String lokasiDefault = Path.of(System.getProperty("user.home"), ".manajemen-laundry").toString();
            String lokasiData = System.getProperty("laundry.data.dir", lokasiDefault);
            penyimpanan = new PenyimpananFile(Path.of(lokasiData));
            // Main memilih implementasi file, lalu memberikannya melalui constructor.
            PengelolaLaundry pengelola = new PengelolaLaundry(penyimpanan);
            TampilanUtama tampilan = new TampilanUtama(pengelola);
            // Stage adalah jendela; Scene adalah wadah isi yang ditampilkan di dalam jendela.
            Scene scene = new Scene(tampilan, 1100, 700);
            scene.getStylesheets().add(Main.class.getResource("/id/ac/laundry/laundry.css").toExternalForm());
            stage.setTitle("Manajemen Laundry");
            stage.setMinWidth(900);
            stage.setMinHeight(600);
            stage.setScene(scene);
            stage.show();
        } catch (IOException | RuntimeException masalah) {
            // Tangani hanya jenis kegagalan yang disebutkan; jangan menganggap operasi berhasil.
            // Gagal memuat tidak boleh dianggap data kosong karena bisa menimpa data lama.
            if (penyimpanan != null) {
                // Jalankan operasi yang dapat gagal; blok catch di bawah menangani kegagalannya.
                try {
                    penyimpanan.close();
                } catch (IOException gagalTutup) {
                    // Tangani hanya jenis kegagalan yang disebutkan; jangan menganggap operasi berhasil.
                    masalah.addSuppressed(gagalTutup);
                }
            }
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Data tidak dapat dibuka");
            error.setHeaderText("Aplikasi dihentikan untuk melindungi data lama.");
            error.setContentText(masalah.getMessage());
            error.showAndWait();
            Platform.exit();
        }
    }

    // JavaFX memanggil stop saat aplikasi ditutup; kunci file harus dilepas.
    @Override
    public void stop() throws IOException {
        if (penyimpanan != null) {
            penyimpanan.close();
        }
    }

    // Entry point Java. args memuat argumen terminal; launch memulai siklus hidup JavaFX.
    public static void main(String[] args) {
        launch(args);
    }
}
