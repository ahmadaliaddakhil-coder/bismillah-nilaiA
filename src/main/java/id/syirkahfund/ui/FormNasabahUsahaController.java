package id.syirkahfund.ui;

import id.syirkahfund.domain.common.DomainException;
import id.syirkahfund.domain.common.Money;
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
import id.syirkahfund.ui.komponen.MoneyField;
import id.syirkahfund.ui.komponen.ValidationPanel;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Controller Form 1 (Data Nasabah) dan Form 2 (Data Usaha).
 * Controller tipis: membaca input UI, mendelegasikan validasi/penyimpanan ke {@code NasabahService},
 * dan menampilkan {@link HasilValidasi} atau {@link DomainException} di {@link ValidationPanel}.
 */
public class FormNasabahUsahaController implements LayarController {

    @FXML private Label userNameLabel;
    @FXML private ValidationPanel validationPanel;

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
        this.penggunaAktif = ambilPenggunaAktif();

        if (penggunaAktif == null) {
            sceneManager.tampilkan("login.fxml");
            return;
        }
        userNameLabel.setText(penggunaAktif.getNama());

        if (penggunaAktif instanceof Nasabah n) {
            isiDariNasabah(n);
        }
    }

    private Pengguna ambilPenggunaAktif() {
        try {
            Pengguna p = services.authService().getPenggunaAktif();
            return p != null ? p : SesiSementara.getPenggunaAktif();
        } catch (UnsupportedOperationException e) {
            return SesiSementara.getPenggunaAktif();
        }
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

        nikField.setText("3273015403850002");
        namaField.setText("Siti Aminah");
        tempatLahirField.setText("Bandung");
        tanggalLahirPicker.setValue(LocalDate.of(1985, 3, 14));
        jenisKelaminCombo.setValue(JenisKelamin.PEREMPUAN);
        statusPerkawinanCombo.setValue(StatusPerkawinan.MENIKAH);
        tanggunganSpinner.getValueFactory().setValue(2);
        teleponField.setText("081234567890");
        emailField.setText("siti.aminah@dapurbusiti.id");
        npwpField.setText("");
        alamatKtpArea.setText("Jl. Cihampelas No. 45, Bandung");
        samaDenganKtpCheck.setSelected(true);
        handleSamaDenganKtp();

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

        if (!formNasabahTerisiDasar()) {
            validationPanel.tampilkanError("INPUT-FORM-1",
                    "Lengkapi seluruh kolom bertanda (*) pada Form 1 sebelum menyimpan.");
            return;
        }

        String alamatKtp = alamatKtpArea.getText().trim();
        String alamatDomisili = samaDenganKtpCheck.isSelected()
                ? alamatKtp
                : alamatDomisiliArea.getText().trim();

        try {
            Nasabah nasabahBaru = new Nasabah(
                    penggunaAktif.getUsername(),
                    "demo123",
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
            tampilkanHasilSimpan("Data Nasabah", hasil);
        } catch (UnsupportedOperationException stubEx) {
            validationPanel.tampilkanInfo("Simulasi Form 1 • Menunggu TOLERAN-39",
                    "Objek Nasabah (" + namaField.getText().trim() + ") berhasil dibentuk. "
                            + "Validasi VR-01..VR-09/VR-17 akan aktif penuh setelah NasabahService diimplementasi pada TOLERAN-39.");
        } catch (DomainException domainEx) {
            validationPanel.tampilkanException(domainEx);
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
                    keMoneyAman(pendapatanField),
                    keMoneyAman(hppField),
                    keMoneyAman(biayaOperasionalField)
            );

            HasilValidasi hasil = services.nasabahService().simpanUsaha(penggunaAktif.getId(), usahaBaru);
            tampilkanHasilSimpan("Data Usaha", hasil);
        } catch (UnsupportedOperationException stubEx) {
            validationPanel.tampilkanInfo("Simulasi Form 2 • Menunggu TOLERAN-39",
                    "Objek Usaha (" + namaUsahaField.getText().trim() + " • " + kategoriUsahaCombo.getValue()
                            + ") berhasil dibentuk. Screening halal VR-32 & validasi kelayakan akan aktif penuh setelah TOLERAN-39.");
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

    private static Money keMoneyAman(MoneyField field) {
        try {
            return field.getMoney();
        } catch (UnsupportedOperationException e) {
            // Fallback sementara bila Money.of(BigDecimal) (TOLERAN-18) belum di-merge ke branch ini.
            return Money.NOL;
        }
    }

    private static boolean kosong(String teks) {
        return teks == null || teks.trim().isEmpty();
    }

    private static String kosongJadiNull(String teks) {
        return kosong(teks) ? null : teks.trim();
    }

    @FXML
    private void handleKembali() {
        sceneManager.tampilkan("dashboard.fxml");
    }
}
