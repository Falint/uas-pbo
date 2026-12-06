// Package test sama dengan class aplikasi yang diperiksa.
package id.ac.laundry;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

// Class ini mengumpulkan pengujian; assertion gagal jika perilaku tidak sesuai harapan.
class WorkspaceTest {
    // JUnit menjalankan method berikut sebagai satu skenario pengujian.
    @Test
    void javafxControlsTersediaTanpaMembukaGui() {
        // Pastikan operasi berikut dapat dijalankan tanpa exception.
        assertDoesNotThrow(() -> Class.forName(
                "javafx.scene.control.TableView", false, getClass().getClassLoader()));
    }
}
