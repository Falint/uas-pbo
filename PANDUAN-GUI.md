# Panduan Membuat GUI Manajemen Laundry

Panduan ini menjelaskan cara mengembangkan GUI desktop untuk project Manajemen Laundry. Project memakai Java 21, JavaFX 21, Maven, dan package `id.ac.laundry`.

## 1. Kondisi project saat ini

- Entry point GUI: `src/main/java/id/ac/laundry/Main.java`.
- GUI awal hanya menampilkan judul dan pesan kesiapan.
- Model bisnis berada di `id.ac.laundry.model`.
- GUI tahap awal memakai model dan `ObservableList` di memori.
- Dependency `javafx-controls` sudah ada di `pom.xml`; FXML dan Scene Builder belum dipakai.
- GUI bisa ditulis langsung di Java dengan kontrol dan layout JavaFX.

Tahap ini belum memakai `PengelolaLaundry` atau penyimpanan file. GUI membuat objek model dan menyimpannya di list selama aplikasi berjalan. Data hilang saat aplikasi ditutup.

## 2. Persiapan

Gunakan JDK 21. Dari root project, periksa Java dan Maven Wrapper:

```bash
java -version
./mvnw -version
```

Di Windows PowerShell:

```powershell
java -version
.\mvnw.cmd -version
```

JavaFX SDK tidak perlu diinstal manual. Maven mengunduh JavaFX sesuai platform saat dependency dibutuhkan.

## 3. Jalankan GUI yang sudah ada

macOS/Linux:

```bash
./mvnw javafx:run
```

Windows PowerShell:

```powershell
.\mvnw.cmd javafx:run
```

Entry point `id.ac.laundry.Main` sudah diatur di `pom.xml`. Perintah tersebut menjalankan aplikasi dengan JavaFX yang benar.

## 4. Struktur package GUI

Buat package baru agar class tampilan tidak bercampur dengan model:

```text
src/main/java/id/ac/laundry/
├── Main.java
├── model/
└── ui/
    ├── FormPelanggan.java
    ├── FormPesanan.java
    └── DaftarPesanan.java
```

Buat folder `ui` di dalam `src/main/java/id/ac/laundry`, lalu gunakan deklarasi package:

```java
package id.ac.laundry.ui;
```

`Main` tetap menjadi satu-satunya entry point. Form dan daftar adalah komponen yang dipasang ke `Scene`, bukan aplikasi JavaFX baru.

## 5. Konsep JavaFX dasar

- `Stage`: jendela aplikasi.
- `Scene`: isi utama jendela.
- `Node`: elemen UI seperti tombol atau label.
- `Layout`: pengatur posisi elemen, misalnya `BorderPane`, `VBox`, `HBox`, atau `GridPane`.
- `Control`: elemen interaksi seperti `Button`, `TextField`, `ComboBox`, `TableView`, dan `Alert`.
- Event handler: kode yang jalan saat pengguna melakukan aksi.

Contoh hubungan dasarnya:

```text
Stage
└── Scene
    └── BorderPane
        ├── top: navigasi
        └── center: halaman aktif
```

Pilih layout yang sesuai. `BorderPane` cocok untuk kerangka aplikasi, `VBox` untuk susunan vertikal, `HBox` untuk baris, dan `GridPane` untuk form.

## 6. Kerangka aplikasi dan navigasi

Gunakan satu `Stage` dan ganti isi area tengah untuk berpindah halaman. Simpan pelanggan dan pesanan dalam `ObservableList`, lalu berikan list yang sama ke setiap halaman.

```java
package id.ac.laundry;

import id.ac.laundry.model.Pelanggan;
import id.ac.laundry.model.PesananLaundry;
import id.ac.laundry.ui.DaftarPesanan;
import id.ac.laundry.ui.FormPelanggan;
import id.ac.laundry.ui.FormPesanan;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class Main extends Application {
    private final ObservableList<Pelanggan> pelanggan = FXCollections.observableArrayList();
    private final ObservableList<PesananLaundry> pesanan = FXCollections.observableArrayList();
    private final BorderPane root = new BorderPane();

    @Override
    public void start(Stage stage) {
        Button pelanggan = new Button("Pelanggan");
        Button pesananBaru = new Button("Pesanan Baru");
        Button daftarPesanan = new Button("Daftar Pesanan");

        HBox navigasi = new HBox(8, pelanggan, pesananBaru, daftarPesanan);
        navigasi.setPadding(new Insets(12));
        root.setTop(navigasi);

        pelanggan.setOnAction(event -> root.setCenter(new FormPelanggan(this.pelanggan)));
        pesananBaru.setOnAction(event -> root.setCenter(new FormPesanan(this.pelanggan, pesanan)));
        daftarPesanan.setOnAction(event -> root.setCenter(new DaftarPesanan(pesanan)));
        root.setCenter(new FormPelanggan(this.pelanggan));

        stage.setTitle("Manajemen Laundry");
        stage.setScene(new Scene(root, 900, 600));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
```

Constructor form menerima list yang sama dari `Main`. Jangan buat list baru di halaman, karena setiap halaman perlu melihat data yang sama.

## 7. Membuat form dengan GridPane

`GridPane` menata label dan input dalam kolom. Contoh berikut membuat form dasar; aksi simpan perlu dihubungkan ke method pengelola yang tersedia.

```java
GridPane form = new GridPane();
form.setHgap(10);
form.setVgap(10);
form.setPadding(new Insets(20));

TextField namaInput = new TextField();
TextField teleponInput = new TextField();
Button simpan = new Button("Simpan Pelanggan");
Label pesan = new Label();

form.addRow(0, new Label("Nama"), namaInput);
form.addRow(1, new Label("No. telepon"), teleponInput);
form.add(simpan, 1, 2);
form.add(pesan, 1, 3);
```

Setiap input perlu label yang terlihat. Placeholder bukan pengganti label. Beri tombol dan field lebar yang cukup saat jendela di-resize.

Contoh awal class form menerima list dari `Main`:

```java
public class FormPelanggan extends VBox {
    private final ObservableList<Pelanggan> daftarPelanggan;

    public FormPelanggan(ObservableList<Pelanggan> daftarPelanggan) {
        this.daftarPelanggan = daftarPelanggan;
        // Buat input, tombol, lalu tambahkan ke children.
    }
}
```

## 8. Form pelanggan

Project `Pelanggan` memvalidasi data melalui constructor. Delegasikan validasi domain ke model dan tangani error di GUI agar pengguna mendapat pesan yang bisa ditindaklanjuti.

```java
Button simpan = new Button("Simpan");
simpan.setOnAction(event -> {
    try {
        String id = "PLG" + (daftarPelanggan.size() + 1);
        Pelanggan pelanggan = new Pelanggan(id,
                namaInput.getText().trim(), teleponInput.getText().trim());
        daftarPelanggan.add(pelanggan);
        pesan.setText("Pelanggan berhasil disimpan.");
        namaInput.clear();
        teleponInput.clear();
    } catch (RuntimeException e) {
        pesan.setText(e.getMessage());
    }
});
```

`daftarPelanggan` adalah `ObservableList<Pelanggan>` yang diterima constructor form. Model memvalidasi nama dan telepon. Untuk project ini, ID sederhana cukup selama aplikasi hidup.

## 9. Memilih layanan dan membuat pesanan

Model menyediakan `LayananKiloan`, `LayananSatuan`, `ItemPesanan`, dan `PesananLaundry`. Gunakan katalog yang konsisten dengan aturan aplikasi. Pilih layanan dengan `ComboBox`, lalu baca jumlah dari `TextField`.

```java
ComboBox<LayananLaundry> layananInput = new ComboBox<>();
layananInput.getItems().setAll(
        new LayananKiloan("Cuci Kering Lipat", 7_000),
        new LayananSatuan("Selimut", 20_000)
);
layananInput.setPromptText("Pilih layanan");

TextField jumlahInput = new TextField();
jumlahInput.setPromptText("Contoh: 2 atau 1,5");
```

Pastikan pelanggan dipilih, layanan dipilih, dan jumlah valid sebelum membuat pesanan. Biarkan model menghitung subtotal dan total.

```java
Button buatPesanan = new Button("Buat Pesanan");
buatPesanan.setOnAction(event -> {
    try {
        LayananLaundry layanan = layananInput.getValue();
        if (layanan == null) {
            throw new IllegalArgumentException("Pilih layanan terlebih dahulu.");
        }

        double jumlah = Double.parseDouble(jumlahInput.getText().trim().replace(',', '.'));
        ItemPesanan item = new ItemPesanan(layanan, jumlah);
        String id = "PES" + (daftarPesanan.size() + 1);
        PesananLaundry pesanan = new PesananLaundry(
                id, pelangganInput.getValue(), List.of(item), Instant.now());
        daftarPesanan.add(pesanan);
        hasil.setText("Pesanan " + pesanan.getId() + " dibuat. Total: Rp" + pesanan.getTotal());
    } catch (NumberFormatException e) {
        hasil.setText("Jumlah harus berupa angka, misalnya 2 atau 1,5.");
    } catch (RuntimeException e) {
        hasil.setText(e.getMessage());
    }
});
```

`daftarPelanggan` dan `daftarPesanan` adalah list bersama dari `Main`. Model `ItemPesanan` dan `PesananLaundry` memvalidasi input dan menghitung total.

## 10. Menampilkan daftar dengan TableView

`TableView` menampilkan data tabular dan mendukung resize. Buat kolom dengan accessor model yang ada, lalu muat item dari pengelola.

```java
TableView<PesananLaundry> tabel = new TableView<>();
TableColumn<PesananLaundry, String> kolomId = new TableColumn<>("ID");
kolomId.setCellValueFactory(cell ->
        new ReadOnlyStringWrapper(cell.getValue().getId()));

TableColumn<PesananLaundry, String> kolomPelanggan = new TableColumn<>("Pelanggan");
kolomPelanggan.setCellValueFactory(cell ->
        new ReadOnlyStringWrapper(cell.getValue().getPelanggan().getNama()));

TableColumn<PesananLaundry, String> kolomStatus = new TableColumn<>("Status");
kolomStatus.setCellValueFactory(cell ->
        new ReadOnlyStringWrapper(cell.getValue().getStatus().getLabel()));

tabel.getColumns().setAll(kolomId, kolomPelanggan, kolomStatus);
tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
tabel.setItems(daftarPesanan);
```

`TableView` memantau `ObservableList` secara langsung. Tampilkan pesan kosong jika daftar belum berisi data.

## 11. Status dan pembayaran

Perubahan status serta pembayaran harus melalui method domain yang sudah ada. Jangan mengubah field model secara langsung.

```java
try {
    int index = daftarPesanan.indexOf(pesanan);
    daftarPesanan.set(index, pesanan.proses());
} catch (RuntimeException e) {
    tampilkanError(e.getMessage());
}
```

Gunakan `pesanan.siapkan()`, `pesanan.selesaikan()`, atau `pesanan.bayar(idBayar, nominal, Instant.now())`. Karena model immutable, ganti objek lama pada list dengan hasil method. Jangan mengubah status atau lunas secara manual.

## 12. Menampilkan error dengan Alert

Untuk error yang perlu perhatian, gunakan dialog JavaFX:

```java
private void tampilkanError(String detail) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle("Input tidak valid");
    alert.setHeaderText("Periksa data yang dimasukkan");
    alert.setContentText(detail);
    alert.showAndWait();
}
```

Pesan harus jelas dan tidak menampilkan stack trace. Untuk tahap memori, tampilkan sukses setelah model berhasil dibuat dan objek masuk ke list.

## 13. Batas tahap awal

Data di `ObservableList` hanya hidup selama aplikasi terbuka. Tutup aplikasi, lalu data hilang. Tahap ini sengaja fokus pada GUI dan interaksi model. Setelah alur layar berjalan, penyimpanan bisa disambungkan melalui `PengelolaLaundry`.

## 14. Styling dengan CSS

JavaFX bisa memakai stylesheet tanpa menambahkan dependency. Buat `src/main/resources/id/ac/laundry/ui/app.css`, lalu pasang ke scene:

```java
scene.getStylesheets().add(
        getClass().getResource("/id/ac/laundry/ui/app.css").toExternalForm()
);
```

Contoh CSS sederhana:

```css
.root {
    -fx-font-family: "System";
    -fx-font-size: 14px;
    -fx-background-color: #f4f6f8;
}

.button {
    -fx-padding: 8px 14px;
    -fx-cursor: hand;
}

.title {
    -fx-font-size: 22px;
    -fx-font-weight: bold;
}
```

Pasang class CSS dari Java:

```java
judul.getStyleClass().add("title");
```

Pastikan resource ditemukan sebelum memanggil `toExternalForm()`, agar kesalahan path tidak berubah menjadi `NullPointerException`.

## 15. Aksesibilitas dan pengalaman pakai

- Pakai label yang menjelaskan fungsi input.
- Pastikan tombol dan field dapat dicapai dengan Tab.
- Urutkan fokus dari atas ke bawah sesuai alur form.
- Jangan memakai warna sebagai satu-satunya penanda status/error.
- Beri teks untuk status kosong, loading, sukses, dan error bila relevan.
- Gunakan ukuran minimum jendela atau layout responsif agar kontrol tidak tertutup saat resize.
- Cegah klik ganda saat operasi simpan sedang berjalan dengan menonaktifkan tombol sementara.

## 16. Pemeriksaan setelah perubahan

Jalankan test dan build:

```bash
./mvnw clean verify
```

Jalankan GUI:

```bash
./mvnw javafx:run
```

Uji manual alur utama:

1. Tambah pelanggan valid.
2. Tolak nama/telepon yang tidak valid, lalu koreksi input.
3. Buat pesanan kiloan dan satuan.
4. Tolak input jumlah kosong, nol/negatif, dan bukan angka.
5. Perbarui status sesuai urutan yang diizinkan model.
6. Catat pembayaran dan pastikan nominal yang salah ditolak.
7. Tutup aplikasi dan pastikan ekspektasi bahwa data sementara hilang.
8. Resize jendela dan coba navigasi keyboard.

`clean verify` memeriksa kompilasi dan test otomatis, bukan semua interaksi GUI. Uji alur visual secara manual.

## 17. Referensi kode project

- `src/main/java/id/ac/laundry/Main.java` — entry point GUI.
- `src/main/java/id/ac/laundry/model/` — aturan bisnis dan validasi.
- `src/main/java/id/ac/laundry/SimulasiTui.java` — contoh alur operasi model melalui terminal.
- `docs/tiket/005-gui-pesanan-kiloan.md` — target GUI satu alur pesanan.
- `docs/tiket/010-tiga-layar-dan-integrasi.md` — target navigasi dan integrasi tiga layar.
- [Dokumentasi JavaFX resmi](https://openjfx.io/openjfx-docs/)
- [JavaFX Controls API](https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/package-summary.html)
