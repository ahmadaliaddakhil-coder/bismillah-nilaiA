package id.syirkahfund.ui;

import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.DomainException;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.pengajuan.HasilAnalisis;
import id.syirkahfund.domain.pengajuan.HasilKeputusan;
import id.syirkahfund.domain.pengajuan.KeputusanKomite;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.Skor5C;
import id.syirkahfund.domain.pengguna.AnggotaKomite;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.TingkatWewenang;
import id.syirkahfund.ui.komponen.AppBar;
import id.syirkahfund.ui.komponen.MoneyField;
import id.syirkahfund.ui.komponen.PercentField;
import id.syirkahfund.ui.komponen.Tampilan;
import id.syirkahfund.ui.komponen.ValidationPanel;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller Form 6 (Antrean dan Keputusan Komite Pembiayaan).
 * Controller tipis: menampilkan antrean status {@code DIANALISIS} beserta hasil analisis AO, membaca keputusan
 * komite, dan mendelegasikan validasi wewenang & maker-checker ke {@code KeputusanService}.
 */
public class FormKeputusanKomiteController implements LayarController, PilihItem {

    private static final int TINGGI_BARIS = 44;

    @FXML private AppBar appBar;
    @FXML private ValidationPanel validationPanel;
    @FXML private ValidationPanel temuanAnalisisPanel;

    @FXML private TableView<Pengajuan> antreanTable;
    @FXML private TableColumn<Pengajuan, String> colNasabah;
    @FXML private TableColumn<Pengajuan, String> colAkad;
    @FXML private TableColumn<Pengajuan, String> colPlafon;
    @FXML private TableColumn<Pengajuan, String> colTenor;

    @FXML private VBox ringkasanCard;
    @FXML private Label ringkasanJudulLabel;
    @FXML private Label wewenangBadge;
    @FXML private Label ringkasanPlafonLabel;
    @FXML private Label ringkasanLabaLabel;
    @FXML private Label ringkasanNisbahLabel;
    @FXML private Label ringkasanSkorLabel;
    @FXML private Label ringkasanCatatanLabel;

    @FXML private VBox keputusanCard;
    @FXML private RadioButton setujuRadio;
    @FXML private RadioButton revisiRadio;
    @FXML private RadioButton tolakRadio;
    @FXML private GridPane finalGrid;
    @FXML private MoneyField plafonFinalField;
    @FXML private ComboBox<JenisMetodeBagiHasil> metodeFinalCombo;
    @FXML private PercentField nisbahFinalField;
    @FXML private Label alasanLabel;
    @FXML private TextArea alasanArea;
    @FXML private Button simpanButton;

    private AppServices services;
    private Pengguna penggunaAktif;

    @FXML
    private void initialize() {
        colNasabah.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getNasabah().getNama() + " · " + c.getValue().getUsaha().getNama()));
        colAkad.setCellValueFactory(c -> new SimpleStringProperty(Tampilan.rapi(c.getValue().getJenisAkad())));
        colPlafon.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPlafonDiminta().format()));
        colTenor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTenorBulan() + " bulan"));
        colPlafon.getStyleClass().add("table-column-right");

        antreanTable.setFixedCellSize(TINGGI_BARIS);
        antreanTable.prefHeightProperty().bind(Bindings.max(2, Bindings.size(antreanTable.getItems()))
                .multiply(TINGGI_BARIS).add(52));
        antreanTable.minHeightProperty().bind(antreanTable.prefHeightProperty());
        antreanTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, lama, baru) -> renderRingkasan(baru));

        metodeFinalCombo.setItems(FXCollections.observableArrayList(JenisMetodeBagiHasil.values()));
        metodeFinalCombo.setValue(JenisMetodeBagiHasil.REVENUE_SHARING);
        Tampilan.pasangKonverter(metodeFinalCombo);
        setujuRadio.setSelected(true);
        handleUbahKeputusan();
    }

    @Override
    public void aturKonteks(SceneManager sceneManager, AppServices services) {
        this.services = services;
        this.penggunaAktif = services.authService().getPenggunaAktif();

        if (penggunaAktif == null) {
            sceneManager.tampilkan("login.fxml");
            return;
        }
        appBar.pasang(sceneManager, services);
        muatAntreanKomite();
    }

    @Override
    public void pilih(String id) {
        antreanTable.getItems().stream().filter(p -> p.getId().equals(id)).findFirst()
                .ifPresent(p -> antreanTable.getSelectionModel().select(p));
    }

    private void muatAntreanKomite() {
        List<Pengajuan> antrean = List.of();
        try {
            antrean = services.keputusanService().antreanKomite();
        } catch (DomainException domainEx) {
            validationPanel.tampilkanException(domainEx);
        }
        antreanTable.setItems(FXCollections.observableArrayList(antrean));
        if (!antrean.isEmpty()) {
            antreanTable.getSelectionModel().selectFirst();
        } else {
            renderRingkasan(null);
        }
    }

    private void renderRingkasan(Pengajuan p) {
        boolean ada = p != null;
        ringkasanCard.setVisible(ada);
        ringkasanCard.setManaged(ada);
        keputusanCard.setDisable(!ada);
        temuanAnalisisPanel.bersihkan();
        if (!ada) {
            return;
        }

        ringkasanJudulLabel.setText(p.getNasabah().getNama() + " · " + p.getUsaha().getNama());
        HasilAnalisis a = p.getAnalisis();
        if (a == null) {
            ringkasanPlafonLabel.setText(p.getPlafonDiminta().format());
            ringkasanLabaLabel.setText("-");
            ringkasanNisbahLabel.setText("-");
            ringkasanSkorLabel.setText("-");
            ringkasanCatatanLabel.setText("Belum ada hasil analisis AO.");
        } else {
            Skor5C skor = a.getSkor();
            ringkasanPlafonLabel.setText(a.getPlafonUsulan().format());
            ringkasanLabaLabel.setText(a.getLabaBersihTerverifikasi().format());
            ringkasanNisbahLabel.setText(a.getNisbahUsulan().toString());
            ringkasanSkorLabel.setText(skor.total() + " / 25");
            ringkasanCatatanLabel.setText(Tampilan.rapi(p.getJenisAkad()) + " " + p.getTenorBulan() + " bulan, "
                    + Tampilan.rapi(a.getMetodeUsulan()).toLowerCase() + ". Estimasi setoran per bulan "
                    + a.estimasiAngsuranBulanan(p).format() + " (pokok + bagi hasil bank). Jaminan bernilai likuidasi "
                    + p.totalNilaiLikuidasi().format() + ".");
            temuanAnalisisPanel.tampilkanHasil(a.getHasilValidasi());
            // Nilai awal keputusan = usulan AO; komite cukup mengubah bila berbeda.
            plafonFinalField.setMoney(a.getPlafonUsulan());
            metodeFinalCombo.setValue(a.getMetodeUsulan());
            nisbahFinalField.setPecahan(a.getNisbahUsulan().getBagianBank());
        }

        try {
            TingkatWewenang kurang = services.keputusanService().persetujuanKurang(p.getId());
            wewenangBadge.setText(kurang == null
                    ? "Persetujuan sudah cukup"
                    : "Butuh " + kurang.getJumlahAnggota() + " persetujuan"
                    + (kurang.isPerluKepalaCabang() ? " + Kepala Cabang" : ""));
        } catch (DomainException domainEx) {
            wewenangBadge.setText("-");
        }
    }

    @FXML
    private void handleUbahKeputusan() {
        boolean setuju = setujuRadio.isSelected();
        finalGrid.setVisible(setuju);
        finalGrid.setManaged(setuju);
        if (setuju) {
            alasanLabel.setText("Alasan dan syarat persetujuan");
            simpanButton.setText("Setujui pengajuan");
        } else if (revisiRadio.isSelected()) {
            alasanLabel.setText("Apa yang perlu diperbaiki nasabah");
            simpanButton.setText("Kembalikan untuk revisi");
        } else {
            alasanLabel.setText("Alasan penolakan");
            simpanButton.setText("Tolak pengajuan");
        }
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
        Pengajuan terpilih = antreanTable.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            validationPanel.tampilkanError("INPUT-KOMITE", "Pilih pengajuan pada daftar terlebih dahulu.");
            return;
        }

        if (!(penggunaAktif instanceof AnggotaKomite komite)) {
            validationPanel.tampilkanError("AKSES-KOMITE", "Hanya anggota komite yang dapat menetapkan keputusan.");
            return;
        }

        String alasan = alasanArea.getText() == null ? "" : alasanArea.getText().trim();
        if (alasan.isEmpty()) {
            validationPanel.tampilkanError("INPUT-ALASAN", "Tulis alasan keputusan.");
            return;
        }

        HasilKeputusan hasil = hasilDipilih();
        if (hasil == HasilKeputusan.SETUJU && (!plafonFinalField.isInputValid()
                || metodeFinalCombo.getValue() == null || !nisbahFinalField.isInputValid())) {
            validationPanel.tampilkanError("INPUT-FINAL",
                    "Untuk menyetujui, isi plafon, metode bagi hasil, dan nisbah bank.");
            return;
        }

        Money plafonFinal = hasil == HasilKeputusan.SETUJU ? plafonFinalField.getMoney() : null;
        Nisbah nisbahFinal = hasil == HasilKeputusan.SETUJU ? buatNisbah() : null;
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
            HasilValidasi validasi = services.keputusanService().putuskan(terpilih.getId(), keputusan);
            if (validasi == null || validasi.semua().isEmpty()) {
                validationPanel.tampilkanSukses("Keputusan tersimpan",
                        "Keputusan " + Tampilan.rapi(hasil).toLowerCase() + " untuk "
                                + terpilih.getNasabah().getNama() + " sudah dicatat. Status sekarang: "
                                + Tampilan.status(terpilih.getStatus().name()).toLowerCase() + ".");
                alasanArea.clear();
                muatAntreanKomite();
            } else {
                validationPanel.tampilkanHasil(validasi);
                muatAntreanKomite();
            }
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

    private Nisbah buatNisbah() {
        BigDecimal bank = nisbahFinalField.getPecahan();
        return new Nisbah(bank, BigDecimal.ONE.subtract(bank));
    }
}
