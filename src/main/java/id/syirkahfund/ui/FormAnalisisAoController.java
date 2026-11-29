package id.syirkahfund.ui;

import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.DomainException;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.pengajuan.HasilAnalisis;
import id.syirkahfund.domain.pengajuan.HasilVerifikasi;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.Skor5C;
import id.syirkahfund.domain.pengguna.AccountOfficer;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.pengguna.Peran;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;
import id.syirkahfund.ui.SesiSementara.BarisRingkasanPembiayaan;
import id.syirkahfund.ui.komponen.MoneyField;
import id.syirkahfund.ui.komponen.PercentField;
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
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Controller Form 5 (Verifikasi dan Analisis Account Officer dengan justifikasi WARNING).
 * Controller tipis: mendelegasikan seluruh verifikasi, pratinjau analisis, justifikasi,
 * dan pengiriman ke komite ke {@code AnalisisService}.
 */
public class FormAnalisisAoController implements LayarController {

    @FXML private Label userNameLabel;
    @FXML private ValidationPanel validationPanel;
    @FXML private ComboBox<BarisRingkasanPembiayaan> antreanCombo;
    @FXML private Label infoPengajuanLabel;

    // Verifikasi
    @FXML private DatePicker tanggalKunjunganPicker;
    @FXML private CheckBox dataLengkapCheck;
    @FXML private TextArea catatanKunjunganArea;

    // Skor 5C & Usulan
    @FXML private Spinner<Integer> characterSpinner;
    @FXML private Spinner<Integer> capacitySpinner;
    @FXML private Spinner<Integer> capitalSpinner;
    @FXML private Spinner<Integer> collateralSpinner;
    @FXML private Spinner<Integer> conditionSpinner;
    @FXML private MoneyField labaTerverifikasiField;
    @FXML private MoneyField plafonUsulanField;
    @FXML private ComboBox<JenisMetodeBagiHasil> metodeCombo;
    @FXML private PercentField nisbahBankField;
    @FXML private TextArea catatanAnalisisArea;

    private SceneManager sceneManager;
    private AppServices services;
    private Pengguna penggunaAktif;

    @FXML
    private void initialize() {
        characterSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, 4));
        capacitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, 4));
        capitalSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, 4));
        collateralSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, 3));
        conditionSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, 4));

        metodeCombo.setItems(FXCollections.observableArrayList(JenisMetodeBagiHasil.values()));
        metodeCombo.setValue(JenisMetodeBagiHasil.REVENUE_SHARING);

        antreanCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(BarisRingkasanPembiayaan item) {
                return item == null ? "" : item.kode() + " — " + item.namaNasabahUsaha() + " (" + item.plafonFormatted() + ")";
            }

            @Override
            public BarisRingkasanPembiayaan fromString(String s) {
                return null;
            }
        });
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
        tanggalKunjunganPicker.setValue(LocalDate.now(services.clock()));

        validationPanel.setOnJustifikasi(this::prosesJustifikasi);
        muatAntreanAo();
    }

    private Pengguna ambilPenggunaAktif() {
        try {
            Pengguna p = services.authService().getPenggunaAktif();
            return p != null ? p : SesiSementara.getPenggunaAktif();
        } catch (UnsupportedOperationException e) {
            return SesiSementara.getPenggunaAktif();
        }
    }

    private void muatAntreanAo() {
        List<BarisRingkasanPembiayaan> daftar;
        try {
            List<Pengajuan> antrean = services.analisisService().antreanAo();
            daftar = antrean.stream()
                    .map(p -> new BarisRingkasanPembiayaan(
                            p.getId(),
                            p.getNasabah().getNama() + " — " + p.getUsaha().getNama(),
                            p.getJenisAkad().name(),
                            p.getPlafonDiminta().format(),
                            p.getTenorBulan() + " bln",
                            p.getStatus().name(),
                            "",
                            p.getModalNasabah().format(),
                            "",
                            p.getStatus().name(),
                            "",
                            "Tujuan: " + p.getTujuan().name()
                    ))
                    .toList();
        } catch (UnsupportedOperationException stubEx) {
            daftar = SesiSementara.dataDummyUntukPeran(Peran.ACCOUNT_OFFICER);
        }

        antreanCombo.setItems(FXCollections.observableArrayList(daftar));
        if (!daftar.isEmpty()) {
            antreanCombo.getSelectionModel().selectFirst();
            handlePilihPengajuan();
        }
    }

    @FXML
    private void handlePilihPengajuan() {
        BarisRingkasanPembiayaan terpilih = antreanCombo.getValue();
        if (terpilih == null) {
            infoPengajuanLabel.setText("Belum ada pengajuan di antrean.");
            return;
        }
        infoPengajuanLabel.setText("Akad: " + terpilih.jenisAkad()
                + " • Plafon Diminta: " + terpilih.plafonFormatted()
                + " • Tenor: " + terpilih.tenor()
                + " • Status: " + terpilih.status());
    }

    @FXML
    private void handleMuatContohBuSiti() {
        validationPanel.bersihkan();
        tanggalKunjunganPicker.setValue(LocalDate.of(2026, 11, 28));
        dataLengkapCheck.setSelected(true);
        catatanKunjunganArea.setText("Lokasi warung makan ramai, pembukuan kas harian rapi, BPKB mobil sesuai asli.");

        characterSpinner.getValueFactory().setValue(4);
        capacitySpinner.getValueFactory().setValue(4);
        capitalSpinner.getValueFactory().setValue(4);
        collateralSpinner.getValueFactory().setValue(3);
        conditionSpinner.getValueFactory().setValue(4);

        labaTerverifikasiField.setNilai(new BigDecimal("9500000"));
        plafonUsulanField.setNilai(new BigDecimal("60000000"));
        metodeCombo.setValue(JenisMetodeBagiHasil.REVENUE_SHARING);
        nisbahBankField.setPersen(new BigDecimal("3"));
        catatanAnalisisArea.setText("Usaha kuliner stabil; rasio angsuran 40,5% dan coverage 90% perlu justifikasi mitigasi.");
    }

    @FXML
    private void handleSimpanVerifikasi() {
        validationPanel.bersihkan();
        BarisRingkasanPembiayaan terpilih = antreanCombo.getValue();
        if (terpilih == null || tanggalKunjunganPicker.getValue() == null) {
            validationPanel.tampilkanError("INPUT-VERIFIKASI", "Pilih pengajuan dan tanggal kunjungan terlebih dahulu.");
            return;
        }

        AccountOfficer ao = pastikanAo();
        if (ao == null) {
            validationPanel.tampilkanError("AKSES-AO", "Hanya Account Officer yang dapat menyimpan verifikasi.");
            return;
        }

        HasilVerifikasi hasilVerifikasi = new HasilVerifikasi(
                ao,
                tanggalKunjunganPicker.getValue(),
                catatanKunjunganArea.getText() == null ? "" : catatanKunjunganArea.getText().trim(),
                dataLengkapCheck.isSelected()
        );

        try {
            services.analisisService().verifikasi(terpilih.kode(), hasilVerifikasi);
            validationPanel.tampilkanInfo("Verifikasi Tersimpan",
                    "Pengajuan " + terpilih.kode() + " berhasil diverifikasi.");
        } catch (UnsupportedOperationException stubEx) {
            validationPanel.tampilkanInfo("Simulasi Verifikasi • Menunggu TOLERAN-40",
                    "HasilVerifikasi untuk " + terpilih.kode() + " siap disimpan ke AnalisisService.");
        } catch (DomainException domainEx) {
            validationPanel.tampilkanException(domainEx);
        }
    }

    @FXML
    private void handleKembalikanDraft() {
        validationPanel.bersihkan();
        BarisRingkasanPembiayaan terpilih = antreanCombo.getValue();
        String catatan = catatanKunjunganArea.getText() == null ? "" : catatanKunjunganArea.getText().trim();
        if (terpilih == null || catatan.isEmpty()) {
            validationPanel.tampilkanError("INPUT-REVISI", "Isi catatan kunjungan sebagai alasan pengembalian ke draft.");
            return;
        }
        try {
            services.analisisService().kembalikanKeDraft(terpilih.kode(), catatan);
            validationPanel.tampilkanInfo("Dikembalikan ke Draft",
                    "Pengajuan " + terpilih.kode() + " dikembalikan ke nasabah untuk dilengkapi.");
        } catch (UnsupportedOperationException stubEx) {
            validationPanel.tampilkanInfo("Simulasi Revisi • Menunggu TOLERAN-40",
                    "Permintaan revisi untuk " + terpilih.kode() + " siap dikirim ke AnalisisService.");
        } catch (DomainException domainEx) {
            validationPanel.tampilkanException(domainEx);
        }
    }

    @FXML
    private void handlePratinjauAnalisis() {
        validationPanel.bersihkan();
        BarisRingkasanPembiayaan terpilih = antreanCombo.getValue();
        if (terpilih == null || !labaTerverifikasiField.isInputValid()
                || !plafonUsulanField.isInputValid() || !nisbahBankField.isInputValid()
                || metodeCombo.getValue() == null) {
            validationPanel.tampilkanError("INPUT-ANALISIS",
                    "Pastikan pengajuan, laba terverifikasi, plafon usulan, metode, dan nisbah bank valid.");
            return;
        }

        AccountOfficer ao = pastikanAo();
        if (ao == null) {
            validationPanel.tampilkanError("AKSES-AO", "Hanya Account Officer yang dapat menjalankan analisis.");
            return;
        }

        HasilAnalisis hasilAnalisis = buatHasilAnalisis(ao);
        try {
            HasilValidasi hasil = services.analisisService().pratinjauAnalisis(terpilih.kode(), hasilAnalisis);
            if (hasil == null || hasil.semua().isEmpty()) {
                validationPanel.tampilkanInfo("Analisis Lolos", "Tidak ada temuan WARNING maupun ERROR pada analisis ini.");
            } else {
                validationPanel.tampilkanHasil(hasil);
            }
        } catch (UnsupportedOperationException stubEx) {
            validationPanel.tampilkanHasil(contohWarningAnalisisBuSiti());
        } catch (DomainException domainEx) {
            validationPanel.tampilkanException(domainEx);
        }
    }

    @FXML
    private void handleKirimKeKomite() {
        validationPanel.bersihkan();
        BarisRingkasanPembiayaan terpilih = antreanCombo.getValue();
        if (terpilih == null) {
            validationPanel.tampilkanError("INPUT-KOMITE", "Pilih pengajuan yang akan dikirim ke komite.");
            return;
        }

        try {
            HasilValidasi hasil = services.analisisService().kirimKeKomite(terpilih.kode());
            if (hasil == null || hasil.semua().isEmpty()) {
                validationPanel.tampilkanInfo("Terkirim ke Komite",
                        "Pengajuan " + terpilih.kode() + " berhasil diteruskan ke antrean Komite Pembiayaan.");
            } else {
                validationPanel.tampilkanHasil(hasil);
            }
        } catch (UnsupportedOperationException stubEx) {
            validationPanel.tampilkanInfo("Simulasi Kirim Komite • Menunggu TOLERAN-40",
                    "Pengajuan " + terpilih.kode() + " siap diteruskan ke Komite setelah validasi VR-42 di AnalisisService.");
        } catch (DomainException domainEx) {
            validationPanel.tampilkanException(domainEx);
        }
    }

    private void prosesJustifikasi(Pelanggaran pelanggaran, String teks) {
        BarisRingkasanPembiayaan terpilih = antreanCombo.getValue();
        if (terpilih == null) {
            return;
        }
        try {
            services.analisisService().beriJustifikasi(terpilih.kode(), pelanggaran.getKodeAturan(), teks);
        } catch (UnsupportedOperationException ignored) {
            // Pada mode simulasi, ValidationPanel tetap menampilkan status justifikasi tersimpan.
        } catch (DomainException domainEx) {
            validationPanel.tampilkanException(domainEx);
        }
    }

    private HasilAnalisis buatHasilAnalisis(AccountOfficer ao) {
        Skor5C skor = new Skor5C(
                characterSpinner.getValue(),
                capacitySpinner.getValue(),
                capitalSpinner.getValue(),
                collateralSpinner.getValue(),
                conditionSpinner.getValue(),
                Map.of("ringkasan", catatanAnalisisArea.getText() == null ? "" : catatanAnalisisArea.getText().trim())
        );

        BigDecimal bank = nisbahBankField.getPecahan();
        BigDecimal nasabah = BigDecimal.ONE.subtract(bank);
        Nisbah nisbah = new Nisbah(bank, nasabah);

        return new HasilAnalisis(
                ao,
                keMoneyAman(labaTerverifikasiField),
                skor,
                keMoneyAman(plafonUsulanField),
                nisbah,
                metodeCombo.getValue()
        );
    }

    private static HasilValidasi contohWarningAnalisisBuSiti() {
        return new HasilValidasi(List.of(
                new Pelanggaran(
                        "VR-24",
                        LevelValidasi.L3_KELAYAKAN,
                        TingkatKeparahan.WARNING,
                        "rasioAngsuran",
                        "Rasio angsuran 40,5% di atas batas normal 40%; wajib justifikasi AO."
                ),
                new Pelanggaran(
                        "VR-25",
                        LevelValidasi.L3_KELAYAKAN,
                        TingkatKeparahan.WARNING,
                        "coverageJaminan",
                        "Coverage jaminan 90% di bawah batas normal 100%; wajib justifikasi AO."
                )
        ));
    }

    private AccountOfficer pastikanAo() {
        return penggunaAktif instanceof AccountOfficer ao ? ao : null;
    }

    private static Money keMoneyAman(MoneyField field) {
        try {
            return field.getMoney();
        } catch (UnsupportedOperationException e) {
            return Money.NOL;
        }
    }

    @FXML
    private void handleKembali() {
        sceneManager.tampilkan("dashboard.fxml");
    }
}
