package id.syirkahfund.ui;

import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.DomainException;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.pengajuan.HasilKeputusan;
import id.syirkahfund.domain.pengajuan.KeputusanKomite;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengguna.AnggotaKomite;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.pengguna.Peran;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.TingkatWewenang;
import id.syirkahfund.ui.SesiSementara.BarisRingkasanPembiayaan;
import id.syirkahfund.ui.komponen.MoneyField;
import id.syirkahfund.ui.komponen.PercentField;
import id.syirkahfund.ui.komponen.ValidationPanel;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller Form 6 (Antrean dan Keputusan Komite Pembiayaan).
 * Controller tipis: menampilkan antrean status {@code DIANALISIS}, membaca keputusan komite,
 * dan mendelegasikan proses validasi wewenang & maker-checker ke {@code KeputusanService}.
 */
public class FormKeputusanKomiteController implements LayarController {

    @FXML private Label userNameLabel;
    @FXML private ValidationPanel validationPanel;
    @FXML private Label wewenangBadge;

    @FXML private TableView<BarisRingkasanPembiayaan> antreanTable;
    @FXML private TableColumn<BarisRingkasanPembiayaan, String> colKode;
    @FXML private TableColumn<BarisRingkasanPembiayaan, String> colNasabah;
    @FXML private TableColumn<BarisRingkasanPembiayaan, String> colAkad;
    @FXML private TableColumn<BarisRingkasanPembiayaan, String> colPlafon;
    @FXML private TableColumn<BarisRingkasanPembiayaan, String> colTenor;
    @FXML private TableColumn<BarisRingkasanPembiayaan, String> colStatus;

    @FXML private Label ringkasanJudulLabel;
    @FXML private Label ringkasanStatusBadge;
    @FXML private Label ringkasanNasabahLabel;
    @FXML private Label ringkasanPlafonLabel;
    @FXML private Label ringkasanNisbahLabel;
    @FXML private Label ringkasanCatatanLabel;

    @FXML private RadioButton setujuRadio;
    @FXML private RadioButton revisiRadio;
    @FXML private RadioButton tolakRadio;
    @FXML private MoneyField plafonFinalField;
    @FXML private ComboBox<JenisMetodeBagiHasil> metodeFinalCombo;
    @FXML private PercentField nisbahFinalField;
    @FXML private TextArea alasanArea;

    private SceneManager sceneManager;
    private AppServices services;
    private Pengguna penggunaAktif;

    @FXML
    private void initialize() {
        colKode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().kode()));
        colNasabah.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().namaNasabahUsaha()));
        colAkad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().jenisAkad()));
        colPlafon.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().plafonFormatted()));
        colTenor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().tenor()));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().status()));
        colPlafon.getStyleClass().add("table-column-right");

        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label badge = new Label(status);
                    badge.getStyleClass().addAll("badge", "badge-warning");
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        antreanTable.setFixedCellSize(48);
        antreanTable.prefHeightProperty().bind(
                Bindings.size(antreanTable.getItems()).multiply(48).add(42)
        );
        antreanTable.minHeightProperty().bind(antreanTable.prefHeightProperty());

        antreanTable.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            renderRingkasan(baru);
        });

        metodeFinalCombo.setItems(FXCollections.observableArrayList(JenisMetodeBagiHasil.values()));
        metodeFinalCombo.setValue(JenisMetodeBagiHasil.REVENUE_SHARING);
        setujuRadio.setSelected(true);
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
        muatAntreanKomite();
    }

    private Pengguna ambilPenggunaAktif() {
        try {
            Pengguna p = services.authService().getPenggunaAktif();
            return p != null ? p : SesiSementara.getPenggunaAktif();
        } catch (UnsupportedOperationException e) {
            return SesiSementara.getPenggunaAktif();
        }
    }

    private void muatAntreanKomite() {
        List<BarisRingkasanPembiayaan> daftar;
        try {
            List<Pengajuan> antrean = services.keputusanService().antreanKomite();
            daftar = antrean.stream()
                    .map(p -> new BarisRingkasanPembiayaan(
                            p.getId(),
                            p.getNasabah().getNama() + " — " + p.getUsaha().getNama(),
                            p.getJenisAkad().name(),
                            p.getPlafonDiminta().format(),
                            p.getTenorBulan() + " bln",
                            p.getStatus().name(),
                            "Usulan AO",
                            p.getModalNasabah().format(),
                            "",
                            "Menunggu Komite",
                            "",
                            "Tujuan: " + p.getTujuan().name()
                    ))
                    .toList();
        } catch (UnsupportedOperationException stubEx) {
            daftar = SesiSementara.dataDummyUntukPeran(Peran.KOMITE);
        }

        antreanTable.setItems(FXCollections.observableArrayList(daftar));
        if (!daftar.isEmpty()) {
            antreanTable.getSelectionModel().selectFirst();
        } else {
            renderRingkasan(null);
        }
    }

    private void renderRingkasan(BarisRingkasanPembiayaan baris) {
        if (baris == null) {
            ringkasanJudulLabel.setText("Ringkasan Analisis AO");
            ringkasanStatusBadge.setText("-");
            ringkasanNasabahLabel.setText("-");
            ringkasanPlafonLabel.setText("-");
            ringkasanNisbahLabel.setText("-");
            ringkasanCatatanLabel.setText("Belum ada pengajuan terpilih pada antrean komite.");
            wewenangBadge.setText("Matriks Wewenang: -");
            return;
        }

        ringkasanJudulLabel.setText("Ringkasan Analisis • " + baris.kode());
        ringkasanStatusBadge.setText(baris.status());
        ringkasanNasabahLabel.setText(baris.namaNasabahUsaha());
        ringkasanPlafonLabel.setText(baris.jenisAkad() + " • " + baris.plafonFormatted() + " (" + baris.tenor() + ")");
        ringkasanNisbahLabel.setText(baris.infoNisbah() + " • " + baris.infoBagiHasilAtauJatuhTempo());
        ringkasanCatatanLabel.setText(baris.catatan());

        try {
            TingkatWewenang kurang = services.keputusanService().persetujuanKurang(baris.kode());
            wewenangBadge.setText(kurang == null
                    ? "Wewenang Terpenuhi"
                    : "Kurang: " + kurang.getJumlahAnggota() + " Komite"
                    + (kurang.isPerluKepalaCabang() ? " + Kepala Cabang" : ""));
        } catch (UnsupportedOperationException stubEx) {
            wewenangBadge.setText(baris.infoBagiHasilAtauJatuhTempo());
        }
    }

    @FXML
    private void handleUbahKeputusan() {
        boolean setuju = setujuRadio.isSelected();
        plafonFinalField.setDisable(!setuju);
        metodeFinalCombo.setDisable(!setuju);
        nisbahFinalField.setDisable(!setuju);
    }

    @FXML
    private void handleMuatContohBuSiti() {
        validationPanel.bersihkan();
        setujuRadio.setSelected(true);
        handleUbahKeputusan();
        plafonFinalField.setNilai(new BigDecimal("60000000"));
        metodeFinalCombo.setValue(JenisMetodeBagiHasil.REVENUE_SHARING);
        nisbahFinalField.setPersen(new BigDecimal("3"));
        alasanArea.setText("Usaha kuliner Dapur Bu Siti memiliki arus kas positif, jaminan BPKB mobil memadai, dan justifikasi risiko AO dapat diterima.");
    }

    @FXML
    private void handleSimpanKeputusan() {
        validationPanel.bersihkan();
        BarisRingkasanPembiayaan terpilih = antreanTable.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            validationPanel.tampilkanError("INPUT-KOMITE", "Pilih pengajuan pada tabel antrean terlebih dahulu.");
            return;
        }

        if (!(penggunaAktif instanceof AnggotaKomite komite)) {
            validationPanel.tampilkanError("AKSES-KOMITE", "Hanya Anggota Komite yang berwenang menetapkan keputusan.");
            return;
        }

        String alasan = alasanArea.getText() == null ? "" : alasanArea.getText().trim();
        if (alasan.isEmpty()) {
            validationPanel.tampilkanError("INPUT-ALASAN", "Alasan atau catatan keputusan komite wajib diisi.");
            return;
        }

        HasilKeputusan hasil = hasilDipilih();
        if (hasil == HasilKeputusan.SETUJU && (!plafonFinalField.isInputValid()
                || metodeFinalCombo.getValue() == null || !nisbahFinalField.isInputValid())) {
            validationPanel.tampilkanError("INPUT-FINAL",
                    "Untuk keputusan SETUJU, plafon final, metode bagi hasil, dan nisbah bank wajib valid.");
            return;
        }

        Money plafonFinal = hasil == HasilKeputusan.SETUJU ? keMoneyAman(plafonFinalField) : null;
        Nisbah nisbahFinal = hasil == HasilKeputusan.SETUJU ? buatNisbahAman() : null;
        JenisMetodeBagiHasil metode = hasil == HasilKeputusan.SETUJU ? metodeFinalCombo.getValue() : null;

        KeputusanKomite keputusan = new KeputusanKomite(
                komite,
                LocalDateTime.now(services.clock()),
                hasil,
                plafonFinal,
                nisbahFinal,
                metode,
                alasan
        );

        try {
            HasilValidasi validasi = services.keputusanService().putuskan(terpilih.kode(), keputusan);
            if (validasi == null || validasi.semua().isEmpty()) {
                validationPanel.tampilkanInfo("Keputusan Tersimpan",
                        "Keputusan " + hasil.name() + " untuk " + terpilih.kode() + " berhasil dicatat.");
                muatAntreanKomite();
            } else {
                validationPanel.tampilkanHasil(validasi);
            }
        } catch (UnsupportedOperationException stubEx) {
            validationPanel.tampilkanInfo("Simulasi Keputusan • Menunggu TOLERAN-40",
                    "KeputusanKomite (" + hasil.name() + " oleh " + komite.getNama()
                            + ") untuk " + terpilih.kode() + " siap diproses di KeputusanService.");
        } catch (DomainException domainEx) {
            validationPanel.tampilkanException(domainEx);
        }
    }

    private HasilKeputusan hasilDipilih() {
        if (tolakRadio.isSelected()) {
            return HasilKeputusan.TOLAK;
        }
        if (revisiRadio.isSelected()) {
            return HasilKeputusan.REVISI;
        }
        return HasilKeputusan.SETUJU;
    }

    private Nisbah buatNisbahAman() {
        BigDecimal bank = nisbahFinalField.getPecahan();
        BigDecimal nasabah = BigDecimal.ONE.subtract(bank);
        return new Nisbah(bank, nasabah);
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
