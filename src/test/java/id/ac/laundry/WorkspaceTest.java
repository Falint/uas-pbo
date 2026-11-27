package id.ac.laundry;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class WorkspaceTest {
    @Test
    void javafxControlsTersediaTanpaMembukaGui() {
        assertDoesNotThrow(() -> Class.forName(
                "javafx.scene.control.TableView", false, getClass().getClassLoader()));
    }
}
