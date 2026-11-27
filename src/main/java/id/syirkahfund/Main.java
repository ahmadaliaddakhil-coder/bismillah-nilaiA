package id.syirkahfund;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Titik masuk aplikasi JavaFX SyirkahFund; merakit repository dan service lalu menampilkan layar pertama.
 * Dikerjakan di TOLERAN-27.
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        // TOLERAN-27: di sinilah repository (InMemory*) dan semua service dibuat SEKALI
        // (dengan Clock.systemDefaultZone(), MatriksWewenang.standar(), dan satu KonteksFactory),
        // lalu dioper ke controller lewat SceneManager.
        // Jangan membuat service di dalam controller.
        Label label = new Label("Kerangka SyirkahFund siap — lihat Linear untuk mulai");
        stage.setTitle("SyirkahFund");
        stage.setScene(new Scene(new StackPane(label), 1024, 700));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
