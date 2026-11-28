package id.ac.laundry;

import id.ac.laundry.penyimpanan.PenyimpananFile;
import id.ac.laundry.service.PengelolaLaundry;
import id.ac.laundry.ui.TampilanUtama;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main extends Application {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile PenyimpananFile penyimpanan;

    @Override
    public void start(Stage stage) {
        VBox loading = new VBox(20, new ProgressIndicator(), new Label("Memuat data laundry…"));
        loading.setAlignment(Pos.CENTER);
        Scene scene = new Scene(loading, 1100, 700);
        scene.getStylesheets().add(Main.class.getResource("/id/ac/laundry/laundry.css").toExternalForm());
        stage.setTitle("Manajemen Laundry");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();

        Task<PengelolaLaundry> muat = new Task<>() {
            @Override
            protected PengelolaLaundry call() throws IOException {
                Path direktori = Path.of(System.getProperty("laundry.data.dir",
                        Path.of(System.getProperty("user.home"), ".manajemen-laundry").toString()));
                PenyimpananFile file = new PenyimpananFile(direktori);
                try {
                    PengelolaLaundry pengelola = new PengelolaLaundry(file);
                    penyimpanan = file;
                    return pengelola;
                } catch (IOException | RuntimeException error) {
                    file.close();
                    throw error;
                }
            }
        };
        muat.setOnSucceeded(event -> scene.setRoot(new TampilanUtama(muat.getValue(), executor)));
        muat.setOnFailed(event -> {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.initOwner(stage);
            error.setTitle("Data tidak dapat dibuka");
            error.setHeaderText("Aplikasi dihentikan untuk melindungi data lama.");
            error.setContentText(muat.getException().getMessage());
            error.showAndWait();
            Platform.exit();
        });
        executor.execute(muat);
    }

    @Override
    public void stop() throws IOException {
        executor.close();
        if (penyimpanan != null) {
            penyimpanan.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
