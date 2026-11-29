package id.syirkahfund.ui;

import id.syirkahfund.domain.common.DomainException;
import id.syirkahfund.domain.common.Nik;
import id.syirkahfund.domain.common.NomorTelepon;
import id.syirkahfund.domain.nasabah.BentukUsaha;
import id.syirkahfund.domain.nasabah.KategoriUsaha;
import id.syirkahfund.domain.nasabah.StatusTempatUsaha;
import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.pengguna.JenisKelamin;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.pengguna.StatusPerkawinan;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.service.DataDemo;
import id.syirkahfund.ui.komponen.MoneyField;
import id.syirkahfund.ui.komponen.ValidationPanel;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Controller Form 1 (Data Nasabah) dan Form 2 (Data Usaha).
 * Controller tipis: membaca input UI, mendelegasikan validasi/penyimpanan ke {@code NasabahService},
 * dan menampilkan {@link HasilValidasi} atau {@link DomainException} di {@link ValidationPanel}.
 * <ul>
 *   <li>Tanpa login (atau login sebagai petugas): mode pendaftaran — membuat akun nasabah baru (demo VR-09).</li>
 *   <li>Login sebagai nasabah: identitas hanya ditampilkan; yang bisa diubah NPWP (demo VR-27 → lengkapi NPWP)
 *       dan Form 2 menambah usaha.</li>
 * </ul>
 */
public class FormNasabahUsahaController implements LayarController {

    @FXML private Label userNameLabel;
    @FXML private Button kembaliButton;
    @FXML private ValidationPanel validationPanel;
    @FXML private Label modeForm1Label;
    @FXML private HBox akunBaruBox;
    @FXML private TextField usernameBaruField;
    @FXML private PasswordField passwordBaruField;
    @FXML private VBox usahaCard;

    // Form 1 — Data Nasabah
    @FXML private TextField nikField;
    @FXML private TextField namaField;
    @FXML private TextField tempatLahirField;
    @FXML private DatePicker tanggalLahirPicker;
    @FXML private ComboBox<JenisKelamin> jenisKelaminCombo;
    @FXML private ComboBox<StatusPerkawinan> statusPerkawinanCombo;
    @FXML private Spinner<Integer> tanggunganSpinner;
    @FXML private TextField teleponField;
    @FXML private TextField emailField;
    @FXML private TextField npwpField;
    @FXML private TextArea alamatKtpArea;
    @FXML private CheckBox samaDenganKtpCheck;
    @FXML private TextArea alamatDomisiliArea;

    // Form 2 — Data Usaha
    @FXML private TextField namaUsahaField;
    @FXML private ComboBox<KategoriUsaha> kategoriUsahaCombo;
    @FXML private ComboBox<BentukUsaha> bentukUsahaCombo;
    @FXML private TextField nibField;
    @FXML private DatePicker tanggalMulaiPicker;
    @FXML private Spinner<Integer> karyawanSpinner;
    @FXML private ComboBox<StatusTempatUsaha> statusTempatCombo;
    @FXML private DatePicker tanggalAkhirSewaPicker;
    @FXML private MoneyField pendapatanField;
    @FXML private MoneyField hppField;
    @FXML private MoneyField biayaOperasionalField;

    private SceneManager sceneManager;
    private AppServices services;
    private Pengguna penggunaAktif;

    @FXML
    private void initialize() {
        // NIK hanya angka, maksimal 16 digit
        nikField.setTextFormatter(new TextFormatter<>(change -> {
            String baru = change.getControlNewText();
            return baru.matches("\\d{0,16}") ? change : null;
        }));

        jenisKelaminCombo.setItems(FXCollections.observableArrayList(JenisKelamin.values()));
        statusPerkawinanCombo.setItems(FXCollections.observableArrayList(StatusPerkawinan.values()));
        tanggunganSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 20, 0));

        kategoriUsahaCombo.setItems(FXCollections.observableArrayList(KategoriUsaha.values()));
        bentukUsahaCombo.setItems(FXCollections.observableArrayList(BentukUsaha.values()));
        statusTempatCombo.setItems(FXCollections.observableArrayList(StatusTempatUsaha.values()));
        karyawanSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 500, 0));

        tanggalAkhirSewaPicker.setDisable(true);
    }

    @Override
    public void aturKonteks(SceneManager sceneManager, AppServices services) {
        this.sceneManager = sceneManager;
        this.services = services;
        this.penggunaAktif = services.authService().getPenggunaAktif();

        if (penggunaAktif instanceof Nasabah n) {
            userNameLabel.setText(n.getNama());
            isiDariNasabah(n);
            kunciIdentitas();
            modeForm1Label.setText("Identitas sesuai KTP sudah terdaftar dan dikunci. Anda dapat melengkapi atau "
                    + "memperbarui NPWP (wajib untuk plafon di atas Rp50.000.000).");
            return;
        }

        // Mode pendaftaran: belum login (langkah demo 1.1) atau petugas mendaftarkan nasabah.
        boolean belumLogin = penggunaAktif == null;
        userNameLabel.setText(belumLogin ? "Pendaftaran Nasabah" : penggunaAktif.getNama());
        if (belumLogin) {
            kembaliButton.setText("Kembali ke Login");
        }
        akunBaruBox.setVisible(true);
        akunBaruBox.setManaged(true);
        usahaCard.setDisable(true);
        modeForm1Label.setText("Mode pendaftaran nasabah baru: isi identitas sesuai KTP beserta username dan kata "
                + "sandi. Data usaha (Form 2) diisi setelah login sebagai nasabah.");
    }

    private boolean modePendaftaran() {
        return !(penggunaAktif instanceof Nasabah);
    }

    private void kunciIdentitas() {
        nikField.setDisable(true);
        namaField.setDisable(true);
        tempatLahirField.setDisable(true);
        tanggalLahirPicker.setDisable(true);
        jenisKelaminCombo.setDisable(true);
        statusPerkawinanCombo.setDisable(true);
        tanggunganSpinner.setDisable(true);
        teleponField.setDisable(true);
        emailField.setDisable(true);
        alamatKtpArea.setDisable(true);
        samaDenganKtpCheck.setDisable(true);
        alamatDomisiliArea.setDisable(true);
    }

    private void isiDariNasabah(Nasabah n) {
        nikField.setText(n.getNik().getNilai());
        namaField.setText(n.getNamaSesuaiKtp());
        tempatLahirField.setText(n.getTempatLahir());
        tanggalLahirPicker.setValue(n.getTanggalLahir());
        jenisKelaminCombo.setValue(n.getJenisKelamin());
        statusPerkawinanCombo.setValue(n.getStatusPerkawinan());
        tanggunganSpinner.getValueFactory().setValue(n.getJumlahTanggungan());
        teleponField.setText(n.getTelepon().getNilai());
        emailField.setText(n.getEmail() != null ? n.getEmail() : "");
        npwpField.setText(n.getNpwp() != null ? n.getNpwp() : "");
        alamatKtpArea.setText(n.getAlamatKtp());
        alamatDomisiliArea.setText(n.getAlamatDomisili());
    }

    @FXML
    private void handleSamaDenganKtp() {
        boolean sama = samaDenganKtpCheck.isSelected();
        alamatDomisiliArea.setDisable(sama);
        if (sama) {
            alamatDomisiliArea.setText(alamatKtpArea.getText());
        }
    }

    @FXML
    private void handleUbahStatusTempat() {
        boolean sewa = statusTempatCombo.getValue() == StatusTempatUsaha.SEWA;
        tanggalAkhirSewaPicker.setDisable(!sewa);
        if (!sewa) {
            tanggalAkhirSewaPicker.setValue(null);
        }
    }

    @FXML
    private void handleMuatContohBuSiti() {
        validationPanel.bersihkan();

        if (modePendaftaran()) {
            // Langkah demo 1.1: data Bu Siti dengan salah ketik tanggal lahir 15-03-1985 → ERROR VR-09.
            isiDariNasabah(DataDemo.sitiSalahKetikTanggalLahir());
            samaDenganKtpCheck.setSelected(true);
            handleSamaDenganKtp();
            usernameBaruField.setText("sitiaminah");
            passwordBaruField.setText("siti123");
            return;
        }

        // Langkah demo 1.3: lengkapi NPWP Bu Siti.
        npwpField.setText("12.345.678.9-012.345");

        namaUsahaField.setText("Dapur Bu Siti (Warung Makan Sunda)");
        kategoriUsahaCombo.setValue(KategoriUsaha.KULINER);
        bentukUsahaCombo.setValue(BentukUsaha.PERORANGAN);
        nibField.setText("1234567890123");
        tanggalMulaiPicker.setValue(LocalDate.of(2024, 5, 1));
        karyawanSpinner.getValueFactory().setValue(4);
        statusTempatCombo.setValue(StatusTempatUsaha.SEWA);
        handleUbahStatusTempat();
        tanggalAkhirSewaPicker.setValue(LocalDate.of(2029, 12, 31));
        pendapatanField.setNilai(new BigDecimal("45000000"));
        hppField.setNilai(new BigDecimal("27000000"));
        biayaOperasionalField.setNilai(new BigDecimal("8000000"));
    }

    @FXML
    private void handleSimpanNasabah() {
        validationPanel.bersihkan();

        if (!modePendaftaran()) {
            try {
                HasilValidasi hasil = services.nasabahService().perbaruiNpwp(npwpField.getText());
                tampilkanHasilSimpan("Data Nasabah (NPWP)", hasil);
            } catch (DomainException domainEx) {
                validationPanel.tampilkanException(domainEx);
            }
            return;
        }

        if (!formNasabahTerisiDasar() || kosong(usernameBaruField.getText()) || kosong(passwordBaruField.getText())) {
            validationPanel.tampilkanError("INPUT-FORM-1",
                    "Lengkapi seluruh kolom bertanda (*) pada Form 1, termasuk username dan kata sandi akun baru.");
            return;
        }

        String alamatKtp = alamatKtpArea.getText().trim();
        String alamatDomisili = samaDenganKtpCheck.isSelected()
                ? alamatKtp
                : alamatDomisiliArea.getText().trim();

        try {
            String username = usernameBaruField.getText().trim();
            Nasabah nasabahBaru = new Nasabah(
                    username,
                    Pengguna.hashPasswordBaru(passwordBaruField.getText()),
                    new Nik(nikField.getText().trim()),
                    namaField.getText().trim(),
                    tempatLahirField.getText().trim(),
                    tanggalLahirPicker.getValue(),
                    jenisKelaminCombo.getValue(),
                    statusPerkawinanCombo.getValue(),
                    tanggunganSpinner.getValue(),
                    alamatKtp,
                    alamatDomisili,
                    new NomorTelepon(teleponField.getText().trim()),
                    kosongJadiNull(emailField.getText()),
                    kosongJadiNull(npwpField.getText())
            );

            HasilValidasi hasil = services.nasabahService().simpanNasabah(nasabahBaru);
            if (hasil.adaError()) {
                validationPanel.tampilkanHasil(hasil);
            } else {
                validationPanel.tampilkanInfo("Pendaftaran Berhasil",
                        "Akun nasabah " + nasabahBaru.getNama() + " tersimpan. Silakan login dengan username '"
                                + username + "'.");
            }
        } catch (DomainException domainEx) {
            validationPanel.tampilkanException(domainEx);
        } catch (IllegalArgumentException inputEx) {
            validationPanel.tampilkanError("INPUT-FORM-1", inputEx.getMessage());
        }
    }

    @FXML
    private void handleSimpanUsaha() {
        validationPanel.bersihkan();

        if (!formUsahaTerisiDasar()) {
            validationPanel.tampilkanError("INPUT-FORM-2",
                    "Lengkapi seluruh kolom bertanda (*) dan pastikan nominal uang pada Form 2 valid.");
            return;
        }

        try {
            Usaha usahaBaru = new Usaha(
                    namaUsahaField.getText().trim(),
                    kategoriUsahaCombo.getValue(),
                    bentukUsahaCombo.getValue(),
                    kosongJadiNull(nibField.getText()),
                    tanggalMulaiPicker.getValue(),
                    statusTempatCombo.getValue(),
                    statusTempatCombo.getValue() == StatusTempatUsaha.SEWA ? tanggalAkhirSewaPicker.getValue() : null,
                    karyawanSpinner.getValue(),
                    pendapatanField.getMoney(),
                    hppField.getMoney(),
                    biayaOperasionalField.getMoney()
            );

            HasilValidasi hasil = services.nasabahService().simpanUsaha(penggunaAktif.getId(), usahaBaru);
            tampilkanHasilSimpan("Data Usaha", hasil);
        } catch (DomainException domainEx) {
            validationPanel.tampilkanException(domainEx);
        }
    }

    private void tampilkanHasilSimpan(String labelEntitas, HasilValidasi hasil) {
        if (hasil == null || hasil.semua().isEmpty()) {
            validationPanel.tampilkanInfo("Berhasil Disimpan", labelEntitas + " lolos seluruh pemeriksaan validasi.");
        } else {
            validationPanel.tampilkanHasil(hasil);
        }
    }

    private boolean formNasabahTerisiDasar() {
        return !kosong(nikField.getText())
                && !kosong(namaField.getText())
                && !kosong(tempatLahirField.getText())
                && tanggalLahirPicker.getValue() != null
                && jenisKelaminCombo.getValue() != null
                && statusPerkawinanCombo.getValue() != null
                && !kosong(teleponField.getText())
                && !kosong(alamatKtpArea.getText())
                && (samaDenganKtpCheck.isSelected() || !kosong(alamatDomisiliArea.getText()));
    }

    private boolean formUsahaTerisiDasar() {
        boolean sewaValid = statusTempatCombo.getValue() != StatusTempatUsaha.SEWA
                || tanggalAkhirSewaPicker.getValue() != null;
        return !kosong(namaUsahaField.getText())
                && kategoriUsahaCombo.getValue() != null
                && bentukUsahaCombo.getValue() != null
                && tanggalMulaiPicker.getValue() != null
                && statusTempatCombo.getValue() != null
                && sewaValid
                && pendapatanField.isInputValid()
                && hppField.isInputValid()
                && biayaOperasionalField.isInputValid();
    }

    private static boolean kosong(String teks) {
        return teks == null || teks.trim().isEmpty();
    }

    private static String kosongJadiNull(String teks) {
        return kosong(teks) ? null : teks.trim();
    }

    @FXML
    private void handleKembali() {
        sceneManager.tampilkan(penggunaAktif == null ? "login.fxml" : "dashboard.fxml");
    }
}
