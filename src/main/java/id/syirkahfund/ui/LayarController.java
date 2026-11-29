package id.syirkahfund.ui;

/**
 * Kontrak untuk controller JavaFX yang membutuhkan {@link SceneManager} dan {@link AppServices}
 * setelah FXML dimuat oleh {@link SceneManager}.
 */
public interface LayarController {

    /**
     * Menyuntikkan pengelola navigasi dan service aplikasi ke controller.
     *
     * @param sceneManager pengelola perpindahan layar
     * @param services     bundel service aplikasi yang dirakit di Main
     */
    void aturKonteks(SceneManager sceneManager, AppServices services);
}
