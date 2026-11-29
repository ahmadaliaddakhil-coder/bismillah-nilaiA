package id.syirkahfund.ui;

import id.syirkahfund.domain.common.DomainException;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.ui.komponen.ValidationPanel;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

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
        } catch (DomainException domainEx) {
            validationPanel.tampilkanException(domainEx);
        }
    }

    /** Form 1 tanpa login: pendaftaran nasabah baru (demo langkah 1.1, VR-09). */
    @FXML
    private void handleDaftarNasabah() {
        services.authService().logout();
        SesiSementara.logout();
        sceneManager.tampilkan("form-nasabah-usaha.fxml");
    }

    // Akun demo sesuai DataDemo.AKUN (README → "Akun demo").

    @FXML
    private void isiAkunNasabah() {
        isiKredensial("siti", "siti123");
    }

    @FXML
    private void isiAkunAo() {
        isiKredensial("rina", "ao123");
    }

    @FXML
    private void isiAkunKomite() {
        isiKredensial("budi", "komite123");
    }

    @FXML
    private void isiAkunKepalaCabang() {
        isiKredensial("kacab", "kacab123");
    }

    @FXML
    private void isiAkunAdmin() {
        isiKredensial("admin", "admin123");
    }

    private void isiKredensial(String username, String password) {
        validationPanel.bersihkan();
        usernameField.setText(username);
        passwordField.setText(password);
    }
}
