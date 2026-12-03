package id.syirkahfund.ui;

import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.DomainException;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.pengajuan.HasilAnalisis;
import id.syirkahfund.domain.pengajuan.HasilVerifikasi;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.Skor5C;
import id.syirkahfund.domain.pengguna.AccountOfficer;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.ui.SesiSementara.BarisRingkasanPembiayaan;
import id.syirkahfund.ui.komponen.AppBar;
import id.syirkahfund.ui.komponen.MoneyField;
import id.syirkahfund.ui.komponen.PercentField;
import id.syirkahfund.ui.komponen.Tampilan;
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
import javafx.scene.layout.VBox;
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
public class FormAnalisisAoController implements LayarController, PilihItem {

    @FXML private AppBar appBar;
    @FXML private ValidationPanel validationPanel;
    @FXML private ComboBox<BarisRingkasanPembiayaan> antreanCombo;
    @FXML private Label infoPengajuanLabel;
    @FXML private Label statusBadge;

    // Bagian aktif mengikuti status: DIAJUKAN → verifikasi; DIVERIFIKASI → analisis.
    @FXML private VBox verifikasiCard;
    @FXML private VBox verifikasiIsi;
    @FXML private Label verifikasiNomor;
    @FXML private Label verifikasiStatusLabel;
    @FXML private VBox analisisCard;
    @FXML private VBox analisisIsi;
    @FXML private Label analisisNomor;
    @FXML private Label analisisPetunjukLabel;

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
        Tampilan.pasangKonverter(metodeCombo);

        antreanCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(BarisRingkasanPembiayaan item) {
                return item == null ? "" : item.namaNasabahUsaha() + " · " + item.plafonFormatted();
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
        appBar.pasang(sceneManager, services);
        tanggalKunjunganPicker.setValue(LocalDate.now(services.clock()));

        validationPanel.setOnJustifikasi(this::prosesJustifikasi);
        muatAntreanAo(null);
    }

    @Override
    public void pilih(String id) {
        antreanCombo.getItems().stream().filter(b -> b.kode().equals(id)).findFirst().ifPresent(b -> {
            antreanCombo.setValue(b);
            handlePilihPengajuan();
        });
    }

    private Pengguna ambilPenggunaAktif() {
        return services.authService().getPenggunaAktif();
    }

    private void muatAntreanAo(String idTerpilih) {
        List<BarisRingkasanPembiayaan> daftar = List.of();
        try {
            List<Pengajuan> antrean = services.analisisService().antreanAo();
            daftar = antrean.stream()
                    .map(p -> new BarisRingkasanPembiayaan(
                            p.getId(),
                            p.getNasabah().getNama() + " · " + p.getUsaha().getNama(),
                            Tampilan.rapi(p.getJenisAkad()),
                            p.getPlafonDiminta().format(),
                            p.getTenorBulan() + " bln",
                            p.getStatus().name(),
                            "",
                            p.getModalNasabah().format(),
                            "",
                            p.getStatus().name(),
                            "",
                            Tampilan.rapi(p.getTujuan())
                    ))
                    .toList();
        } catch (DomainException domainEx) {
            validationPanel.tampilkanException(domainEx);
        }

        antreanCombo.setItems(FXCollections.observableArrayList(daftar));
        BarisRingkasanPembiayaan pilih = daftar.stream().filter(b -> b.kode().equals(idTerpilih)).findFirst()
                .orElse(daftar.isEmpty() ? null : daftar.get(0));
        antreanCombo.setValue(pilih);
        handlePilihPengajuan();
    }

    @FXML
    private void handlePilihPengajuan() {
        BarisRingkasanPembiayaan terpilih = antreanCombo.getValue();
        String status = terpilih == null ? null : terpilih.status();
        boolean tahapVerifikasi = "DIAJUKAN".equals(status);
        boolean tahapAnalisis = "DIVERIFIKASI".equals(status);
        aturBagian(verifikasiCard, verifikasiIsi, verifikasiNomor, tahapVerifikasi);
        aturBagian(analisisCard, analisisIsi, analisisNomor, tahapAnalisis);
        verifikasiStatusLabel.setText(tahapAnalisis ? "Sudah diverifikasi" : "");
        analisisPetunjukLabel.setText(tahapAnalisis ? "Nilai kelayakan, periksa, lalu kirim ke komite."
                : "Aktif setelah verifikasi disimpan.");

        if (terpilih == null) {
            infoPengajuanLabel.setText("Tidak ada pengajuan yang menunggu verifikasi atau analisis.");
            Tampilan.aturBadge(statusBadge, null);
            statusBadge.setText("Antrean kosong");
            return;
        }
        Tampilan.aturBadge(statusBadge, status);
        infoPengajuanLabel.setText(terpilih.jenisAkad() + " · " + terpilih.plafonFormatted()
                + " · " + terpilih.tenor() + " · tujuan " + terpilih.catatan().toLowerCase());
    }

    /** Bagian yang bukan tahapnya diringkas: isinya disembunyikan dan nomornya diredupkan. */
    private static void aturBagian(VBox kartu, VBox isi, Label nomor, boolean aktif) {
        isi.setVisible(aktif);
        isi.setManaged(aktif);
        kartu.setOpacity(aktif ? 1 : 0.7);
        nomor.getStyleClass().remove("step-number-off");
        if (!aktif) {
            nomor.getStyleClass().add("step-number-off");
        }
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
            muatAntreanAo(terpilih.kode());
            BarisRingkasanPembiayaan baru = antreanCombo.getValue();
            if (baru != null && baru.kode().equals(terpilih.kode()) && "DIVERIFIKASI".equals(baru.status())) {
                validationPanel.tampilkanSukses("Verifikasi tersimpan",
                        "Lanjutkan ke analisis kelayakan di bawah.");
            } else {
                validationPanel.tampilkanInfo("Dikembalikan ke nasabah",
                        "Data belum lengkap, jadi pengajuan " + terpilih.kode() + " kembali menjadi draft.");
            }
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
            validationPanel.tampilkanError("INPUT-REVISI", "Tulis di catatan kunjungan apa yang perlu dilengkapi nasabah.");
            return;
        }
        try {
            services.analisisService().kembalikanKeDraft(terpilih.kode(), catatan);
            muatAntreanAo(null);
            validationPanel.tampilkanSukses("Dikembalikan ke nasabah",
                    "Pengajuan " + terpilih.kode() + " kembali menjadi draft untuk dilengkapi nasabah.");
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
                    "Isi laba terverifikasi, plafon usulan, metode, dan nisbah bank.");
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
                validationPanel.tampilkanSukses("Analisis lolos", "Tidak ada temuan. Pengajuan siap dikirim ke komite.");
            } else {
                validationPanel.tampilkanHasil(hasil);
            }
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
                muatAntreanAo(null);
                validationPanel.tampilkanSukses("Terkirim ke komite",
                        "Pengajuan " + terpilih.kode() + " masuk antrean keputusan komite.");
            } else {
                validationPanel.tampilkanHasil(hasil);
            }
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
                labaTerverifikasiField.getMoney(),
                skor,
                plafonUsulanField.getMoney(),
                nisbah,
                metodeCombo.getValue()
        );
    }

    private AccountOfficer pastikanAo() {
        return penggunaAktif instanceof AccountOfficer ao ? ao : null;
    }

}
