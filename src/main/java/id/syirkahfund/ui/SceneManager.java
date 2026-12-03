package id.syirkahfund.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Navigasi antar-layar: memuat FXML dari {@code /fxml/}, menyuntikkan {@link AppServices},
 * menerapkan stylesheet terpusat {@code /css/style.css}, dan menampilkannya di Stage utama.
 */
public class SceneManager {

    private static final double LEBAR_DEFAULT = 1024;
    private static final double TINGGI_DEFAULT = 700;
    private static final String PATH_FXML = "/fxml/";
    private static final String PATH_CSS = "/css/style.css";

    private static final String[] FONT = {
            "/fonts/Nunito-Regular.ttf", "/fonts/Nunito-Bold.ttf", "/fonts/Nunito-ExtraBold.ttf"
    };

    static {
        // Font dimuat sekali sebelum stylesheet dipakai; jika gagal, JavaFX memakai font sistem.
        for (String path : FONT) {
            try (var in = SceneManager.class.getResourceAsStream(path)) {
                if (in != null) {
                    Font.loadFont(in, 13);
                }
            } catch (IOException ignored) {
                // tampilan tetap berjalan dengan font bawaan
            }
        }
    }

    private final Stage stage;
    private final AppServices services;

    public SceneManager(Stage stage) {
        this(stage, null);
    }

    public SceneManager(Stage stage, AppServices services) {
        this.stage = Objects.requireNonNull(stage, "stage");
        this.services = services;
    }

    /**
     * Memuat file FXML dari {@code src/main/resources/fxml/} dan menampilkannya di Stage utama.
     *
     * @param namaFxml nama file FXML, misalnya {@code "login.fxml"}
     */
    public void tampilkan(String namaFxml) {
        tampilkan(namaFxml, null);
    }

    /**
     * Memuat file FXML dan mengizinkan konfigurasi tambahan pada controller sebelum ditampilkan.
     *
     * @param namaFxml           nama file FXML di {@code /fxml/}
     * @param pengaturController callback opsional untuk mengoper data ke controller
     */
    public void tampilkan(String namaFxml, Consumer<Object> pengaturController) {
        Objects.requireNonNull(namaFxml, "namaFxml");
        URL lokasiFxml = getClass().getResource(PATH_FXML + namaFxml);
        if (lokasiFxml == null) {
            throw new IllegalStateException("File FXML tidak ditemukan: " + PATH_FXML + namaFxml);
        }

        try {
            FXMLLoader loader = new FXMLLoader(lokasiFxml);
            Parent root = loader.load();

            Object controller = loader.getController();
            if (controller instanceof LayarController layar && services != null) {
                layar.aturKonteks(this, services);
            }
            if (pengaturController != null && controller != null) {
                pengaturController.accept(controller);
            }

            Scene sceneSaatIni = stage.getScene();
            if (sceneSaatIni == null) {
                Scene sceneBaru = new Scene(root, LEBAR_DEFAULT, TINGGI_DEFAULT);
                terapkanStylesheet(sceneBaru);
                stage.setScene(sceneBaru);
            } else {
                sceneSaatIni.setRoot(root);
                terapkanStylesheet(sceneSaatIni);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Gagal memuat layar FXML: " + namaFxml, e);
        }
    }

    private void terapkanStylesheet(Scene scene) {
        URL lokasiCss = getClass().getResource(PATH_CSS);
        if (lokasiCss != null) {
            String cssExternal = lokasiCss.toExternalForm();
            if (!scene.getStylesheets().contains(cssExternal)) {
                scene.getStylesheets().add(cssExternal);
            }
        }
    }

    public AppServices getServices() {
        return services;
    }
}
