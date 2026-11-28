package id.syirkahfund.ui;

import id.syirkahfund.domain.common.DomainException;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.ui.komponen.ValidationPanel;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.Optional;

/**
 * Controller layar masuk (Login). Hanya menangani input tampilan, memanggil {@code AuthService},
 * dan menavigasi ke dashboard sesuai peran.
 */
public class LoginController implements LayarController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private ValidationPanel validationPanel;

    private SceneManager sceneManager;
    private AppServices services;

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
            validationPanel.tampilkanError("INPUT-LOGIN", "Username dan kata sandi wajib diisi.");
            return;
        }

        try {
            Pengguna pengguna = services.authService().login(username, password);
            SesiSementara.setPenggunaAktif(pengguna);
            sceneManager.tampilkan("dashboard.fxml");
        } catch (UnsupportedOperationException stubEx) {
            // Fallback sementara hingga AuthService (TOLERAN-39) selesai diimplementasi.
            Optional<Pengguna> demo = SesiSementara.loginDemo(username, password);
            if (demo.isPresent()) {
                sceneManager.tampilkan("dashboard.fxml");
            } else {
                validationPanel.tampilkanError("AUTH-DEMO",
                        "Username atau kata sandi tidak cocok. Gunakan akun demo di bawah (sandi: demo123).");
            }
        } catch (DomainException domainEx) {
            validationPanel.tampilkanException(domainEx);
        }
    }

    @FXML
    private void isiAkunNasabah() {
        isiKredensial("siti", "demo123");
    }

    @FXML
    private void isiAkunAo() {
        isiKredensial("ao", "demo123");
    }

    @FXML
    private void isiAkunKomite() {
        isiKredensial("komite", "demo123");
    }

    @FXML
    private void isiAkunAdmin() {
        isiKredensial("admin", "demo123");
    }

    private void isiKredensial(String username, String password) {
        validationPanel.bersihkan();
        usernameField.setText(username);
        passwordField.setText(password);
    }
}
