package id.syirkahfund.ui;

import id.syirkahfund.domain.common.DomainException;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.ui.komponen.ValidationPanel;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

/**
 * Controller layar masuk (Login). Hanya menangani input tampilan, memanggil {@code AuthService},
 * dan menavigasi ke beranda sesuai peran.
 */
public class LoginController implements LayarController {

    /** Akun demo sesuai {@code DataDemo.AKUN} (README → "Akun demo"). */
    public record AkunDemo(String label, String username, String password) {
    }

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<AkunDemo> akunDemoCombo;
    @FXML private ValidationPanel validationPanel;

    private SceneManager sceneManager;
    private AppServices services;

    @FXML
    private void initialize() {
        akunDemoCombo.setItems(FXCollections.observableArrayList(
                new AkunDemo("Siti · Nasabah", "siti", "siti123"),
                new AkunDemo("Joko · Nasabah (usaha tidak halal)", "joko", "joko123"),
                new AkunDemo("Hendra · Nasabah (plafon Rp300 juta)", "hendra", "hendra123"),
                new AkunDemo("Ani · Nasabah (menunggak)", "ani", "ani123"),
                new AkunDemo("Rina · Account Officer", "rina", "ao123"),
                new AkunDemo("Budi · Anggota Komite", "budi", "komite123"),
                new AkunDemo("Dewi · Anggota Komite", "dewi", "komite123"),
                new AkunDemo("Kepala Cabang", "kacab", "kacab123"),
                new AkunDemo("Admin Bank", "admin", "admin123")
        ));
        akunDemoCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(AkunDemo akun) {
                return akun == null ? "" : akun.label();
            }

            @Override
            public AkunDemo fromString(String teks) {
                return null;
            }
        });
    }

    @Override
    public void aturKonteks(SceneManager sceneManager, AppServices services) {
        this.sceneManager = sceneManager;
        this.services = services;
    }

    @FXML
    private void handleLogin() {
        validationPanel.bersihkan();

        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            validationPanel.tampilkanError("INPUT-LOGIN", "Isi username dan kata sandi.");
            return;
        }

        try {
            Pengguna pengguna = services.authService().login(username, password);
            SesiSementara.setPenggunaAktif(pengguna);
            sceneManager.tampilkan("dashboard.fxml");
        } catch (DomainException domainEx) {
            validationPanel.tampilkanException(domainEx);
        }
    }

    /** Mengisi kredensial akun demo yang dipilih. */
    @FXML
    private void handlePilihAkunDemo() {
        AkunDemo akun = akunDemoCombo.getValue();
        if (akun == null) {
            return;
        }
        validationPanel.bersihkan();
        usernameField.setText(akun.username());
        passwordField.setText(akun.password());
    }

    /** Form 1 tanpa login: pendaftaran nasabah baru (demo langkah 1.1, VR-09). */
    @FXML
    private void handleDaftarNasabah() {
        services.authService().logout();
        SesiSementara.logout();
        sceneManager.tampilkan("form-nasabah-usaha.fxml");
    }
}
