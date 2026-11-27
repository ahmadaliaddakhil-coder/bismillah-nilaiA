package id.syirkahfund.ui;

import javafx.stage.Stage;

import java.util.Objects;

/**
 * Navigasi antar-layar: memuat FXML dari {@code /fxml/} dan menampilkannya di Stage utama.
 * Dikerjakan di TOLERAN-27.
 */
public class SceneManager {

    private final Stage stage;

    public SceneManager(Stage stage) {
        this.stage = Objects.requireNonNull(stage, "stage");
    }

    /** @param namaFxml nama file di {@code src/main/resources/fxml/}, mis. "login.fxml" */
    public void tampilkan(String namaFxml) {
        throw new UnsupportedOperationException("TODO TOLERAN-27");
    }
}
