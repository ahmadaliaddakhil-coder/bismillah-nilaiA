package id.syirkahfund.ui;

import id.syirkahfund.domain.common.DomainException;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.nasabah.HubunganPemilik;
import id.syirkahfund.domain.nasabah.Jaminan;
import id.syirkahfund.domain.nasabah.JenisJaminan;
import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.pembiayaan.JenisAkad;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.RincianPenggunaanDana;
import id.syirkahfund.domain.pengajuan.TujuanPenggunaan;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.service.dto.FormPengajuan;
import id.syirkahfund.ui.komponen.AppBar;
import id.syirkahfund.ui.komponen.MoneyField;
import id.syirkahfund.ui.komponen.Tampilan;
import id.syirkahfund.ui.komponen.ValidationPanel;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Controller Form 3 (Pengajuan Pembiayaan) dan Form 4 (Data Jaminan).
 * Controller tipis: membaca input UI, menyusun {@link FormPengajuan}, mendelegasikan ke
 * {@code PengajuanService.simpanDraft} & {@code PengajuanService.ajukan}, dan merender hasil di {@link ValidationPanel}.
 */
public class FormPengajuanJaminanController implements LayarController {

    private static final DecimalFormat FORMAT_RUPIAH;

    static {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols(Locale.forLanguageTag("id-ID"));
        simbol.setGroupingSeparator('.');
        FORMAT_RUPIAH = new DecimalFormat("'Rp'#,##0", simbol);
    }

    @FXML private AppBar appBar;
    @FXML private ValidationPanel validationPanel;

    // Form 3
    @FXML private ComboBox<Usaha> usahaCombo;
    @FXML private RadioButton mudharabahRadio;
    @FXML private RadioButton musyarakahRadio;
    @FXML private MoneyField plafonField;
    @FXML private Spinner<Integer> tenorSpinner;
    @FXML private GridPane modalSendiriGrid;
    @FXML private MoneyField modalSendiriField;
    @FXML private TextField sumberModalField;
    @FXML private ComboBox<TujuanPenggunaan> tujuanCombo;
    @FXML private MoneyField proyeksiPendapatanField;

    // Rincian penggunaan dana
    @FXML private TextField uraianDanaField;
    @FXML private MoneyField nominalDanaField;
    @FXML private Label totalRincianLabel;
    @FXML private TableView<BarisRincian> rincianTable;
    @FXML private TableColumn<BarisRincian, String> colUraianDana;
    @FXML private TableColumn<BarisRincian, String> colNominalDana;

    // Form 4
    @FXML private ComboBox<JenisJaminan> jenisJaminanCombo;
    @FXML private TextField nomorDokumenField;
    @FXML private TextField atasNamaField;
    @FXML private ComboBox<HubunganPemilik> hubunganPemilikCombo;
    @FXML private MoneyField nilaiPasarField;
    @FXML private DatePicker tanggalPenilaianPicker;
    @FXML private Label totalLikuidasiLabel;
    @FXML private TableView<BarisJaminan> jaminanTable;
    @FXML private TableColumn<BarisJaminan, String> colJenisJaminan;
    @FXML private TableColumn<BarisJaminan, String> colNomorJaminan;
    @FXML private TableColumn<BarisJaminan, String> colAtasNama;
    @FXML private TableColumn<BarisJaminan, String> colNilaiPasar;
    @FXML private TableColumn<BarisJaminan, String> colNilaiLikuidasi;

    private final ObservableList<BarisRincian> daftarRincian = FXCollections.observableArrayList();
    private final ObservableList<BarisJaminan> daftarJaminan = FXCollections.observableArrayList();

    private SceneManager sceneManager;
    private AppServices services;
    private Pengguna penggunaAktif;

    public record BarisRincian(String uraian, BigDecimal nominal) {
    }

    public record BarisJaminan(Jaminan jaminan, BigDecimal nilaiPasar, BigDecimal nilaiLikuidasi) {
    }

    @FXML
    private void initialize() {
        tujuanCombo.setItems(FXCollections.observableArrayList(TujuanPenggunaan.values()));
        jenisJaminanCombo.setItems(FXCollections.observableArrayList(JenisJaminan.values()));
        hubunganPemilikCombo.setItems(FXCollections.observableArrayList(HubunganPemilik.values()));
        Tampilan.pasangKonverter(tujuanCombo);
        Tampilan.pasangKonverter(jenisJaminanCombo);
        Tampilan.pasangKonverter(hubunganPemilikCombo);

        usahaCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(Usaha u) {
                return u == null ? "" : u.getNama() + " · " + Tampilan.rapi(u.getKategori());
            }

            @Override
            public Usaha fromString(String string) {
                return null;
            }
        });

        colUraianDana.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().uraian()));
        colNominalDana.setCellValueFactory(c -> new SimpleStringProperty(formatRupiah(c.getValue().nominal())));
        colNominalDana.getStyleClass().add("table-column-right");
        rincianTable.setItems(daftarRincian);

        colJenisJaminan.setCellValueFactory(c -> new SimpleStringProperty(Tampilan.rapi(c.getValue().jaminan().getJenis())));
        colNomorJaminan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().jaminan().getNomorDokumen()));
        colAtasNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().jaminan().getAtasNama()));
        colNilaiPasar.setCellValueFactory(c -> new SimpleStringProperty(formatRupiah(c.getValue().nilaiPasar())));
        colNilaiLikuidasi.setCellValueFactory(c -> new SimpleStringProperty(formatRupiah(c.getValue().nilaiLikuidasi())));
        colNilaiPasar.getStyleClass().add("table-column-right");
        colNilaiLikuidasi.getStyleClass().add("table-column-right");
        jaminanTable.setItems(daftarJaminan);

        musyarakahRadio.setSelected(true);
        aturModeAkad(JenisAkad.MUSYARAKAH);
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
        muatDaftarUsaha();
    }

    private Pengguna ambilPenggunaAktif() {
        return services.authService().getPenggunaAktif();
    }

    private void muatDaftarUsaha() {
        List<Usaha> daftar = penggunaAktif instanceof Nasabah nasabah ? nasabah.getDaftarUsaha() : List.of();
        usahaCombo.setItems(FXCollections.observableArrayList(daftar));
        if (daftar.isEmpty()) {
            validationPanel.tampilkanInfo("Belum ada usaha",
                    "Tambahkan usaha Anda di menu Profil & usaha sebelum mengajukan pembiayaan.");
        } else {
            usahaCombo.getSelectionModel().selectFirst();
        }
    }

    @FXML
    private void handleUbahAkad() {
        aturModeAkad(mudharabahRadio.isSelected() ? JenisAkad.MUDHARABAH : JenisAkad.MUSYARAKAH);
    }

    private void aturModeAkad(JenisAkad akad) {
        boolean mudharabah = akad == JenisAkad.MUDHARABAH;
        modalSendiriGrid.setVisible(!mudharabah);
        modalSendiriGrid.setManaged(!mudharabah);
        if (mudharabah) {
            modalSendiriField.setNilai(BigDecimal.ZERO);
            sumberModalField.clear();
            tenorSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(6, 24, 12));
        } else {
            tenorSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(6, 36, 24));
        }
    }

    @FXML
    private void handleTambahRincian() {
        validationPanel.bersihkan();
        String uraian = uraianDanaField.getText() == null ? "" : uraianDanaField.getText().trim();
        if (uraian.isEmpty() || !nominalDanaField.isInputValid()) {
            validationPanel.tampilkanError("INPUT-RINCIAN", "Isi uraian dan nominal sebelum menambah rincian.");
            return;
        }
        daftarRincian.add(new BarisRincian(uraian, nominalDanaField.getNilaiBigDecimal()));
        uraianDanaField.clear();
        nominalDanaField.setNilai(null);
        perbaruiTotalRincian();
    }

    @FXML
    private void handleHapusRincian() {
        BarisRincian terpilih = rincianTable.getSelectionModel().getSelectedItem();
        if (terpilih != null) {
            daftarRincian.remove(terpilih);
            perbaruiTotalRincian();
        }
    }

    private void perbaruiTotalRincian() {
        BigDecimal total = daftarRincian.stream()
                .map(BarisRincian::nominal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalRincianLabel.setText("Total " + formatRupiah(total));
    }

    @FXML
    private void handleTambahJaminan() {
        validationPanel.bersihkan();
        if (jenisJaminanCombo.getValue() == null
                || kosong(nomorDokumenField.getText())
                || kosong(atasNamaField.getText())
                || hubunganPemilikCombo.getValue() == null
                || !nilaiPasarField.isInputValid()
                || tanggalPenilaianPicker.getValue() == null) {
            validationPanel.tampilkanError("INPUT-JAMINAN", "Lengkapi semua kolom jaminan sebelum menambahkannya.");
            return;
        }

        JenisJaminan jenis = jenisJaminanCombo.getValue();
        BigDecimal pasar = nilaiPasarField.getNilaiBigDecimal();
        BigDecimal likuidasi = pasar.multiply(jenis.getFaktorLikuidasi()).setScale(0, RoundingMode.HALF_UP);

        Jaminan jaminan = new Jaminan(
                jenis,
                nomorDokumenField.getText().trim(),
                atasNamaField.getText().trim(),
                hubunganPemilikCombo.getValue(),
                nilaiPasarField.getMoney(),
                tanggalPenilaianPicker.getValue()
        );
        daftarJaminan.add(new BarisJaminan(jaminan, pasar, likuidasi));

        nomorDokumenField.clear();
        atasNamaField.clear();
        nilaiPasarField.setNilai(null);
        perbaruiTotalLikuidasi();
    }

    @FXML
    private void handleHapusJaminan() {
        BarisJaminan terpilih = jaminanTable.getSelectionModel().getSelectedItem();
        if (terpilih != null) {
            daftarJaminan.remove(terpilih);
            perbaruiTotalLikuidasi();
        }
    }

    private void perbaruiTotalLikuidasi() {
        BigDecimal total = daftarJaminan.stream()
                .map(BarisJaminan::nilaiLikuidasi)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalLikuidasiLabel.setText("Nilai likuidasi " + formatRupiah(total));
    }

    @FXML
    private void handleMuatContohBuSiti() {
        validationPanel.bersihkan();
        musyarakahRadio.setSelected(true);
        aturModeAkad(JenisAkad.MUSYARAKAH);

        plafonField.setNilai(new BigDecimal("60000000"));
        tenorSpinner.getValueFactory().setValue(24);
        modalSendiriField.setNilai(new BigDecimal("20000000"));
        sumberModalField.setText("Tabungan pribadi & kas usaha");
        tujuanCombo.setValue(TujuanPenggunaan.PERALATAN_USAHA);
        proyeksiPendapatanField.setNilai(new BigDecimal("45000000"));

        daftarRincian.setAll(
                new BarisRincian("Peralatan dapur & kompor komersial", new BigDecimal("35000000")),
                new BarisRincian("Renovasi area produksi", new BigDecimal("25000000"))
        );
        perbaruiTotalRincian();

        Jaminan jaminanContoh = new Jaminan(
                JenisJaminan.BPKB_MOBIL,
                "BPKB-D-2024-9981",
                "Siti Aminah",
                HubunganPemilik.SENDIRI,
                Money.of(90_000_000),
                LocalDate.of(2026, 10, 15)
        );
        BigDecimal pasar = new BigDecimal("90000000");
        BigDecimal likuidasi = pasar.multiply(JenisJaminan.BPKB_MOBIL.getFaktorLikuidasi()).setScale(0, RoundingMode.HALF_UP);
        daftarJaminan.setAll(new BarisJaminan(jaminanContoh, pasar, likuidasi));
        perbaruiTotalLikuidasi();
    }

    @FXML
    private void handleSimpanDraft() {
        kirimKeService(false);
    }

    @FXML
    private void handleKirimPengajuan() {
        kirimKeService(true);
    }

    private void kirimKeService(boolean ajukanLangsung) {
        validationPanel.bersihkan();
        if (usahaCombo.getValue() == null || tujuanCombo.getValue() == null
                || !plafonField.isInputValid() || !proyeksiPendapatanField.isInputValid()) {
            validationPanel.tampilkanError("INPUT-PENGAJUAN",
                    "Pilih usaha dan tujuan penggunaan, lalu isi plafon dan proyeksi pendapatan.");
            return;
        }

        JenisAkad akad = mudharabahRadio.isSelected() ? JenisAkad.MUDHARABAH : JenisAkad.MUSYARAKAH;
        List<RincianPenggunaanDana> rincian = daftarRincian.stream()
                .map(b -> new RincianPenggunaanDana(b.uraian(), Money.of(b.nominal())))
                .toList();
        List<Jaminan> jaminan = daftarJaminan.stream()
                .map(BarisJaminan::jaminan)
                .toList();

        FormPengajuan form = new FormPengajuan(
                usahaCombo.getValue().getId(),
                akad,
                plafonField.getMoney(),
                tenorSpinner.getValue(),
                tujuanCombo.getValue(),
                rincian,
                akad == JenisAkad.MUDHARABAH ? Money.NOL : modalSendiriField.getMoney(),
                kosong(sumberModalField.getText()) ? null : sumberModalField.getText().trim(),
                proyeksiPendapatanField.getMoney(),
                jaminan
        );

        try {
            Pengajuan draft = services.pengajuanService().simpanDraft(form);
            if (!ajukanLangsung) {
                validationPanel.tampilkanSukses("Draft tersimpan",
                        "Pengajuan " + draft.getId() + " disimpan sebagai draft.");
                return;
            }
            HasilValidasi hasil = services.pengajuanService().ajukan(draft.getId());
            if (hasil == null || hasil.semua().isEmpty()) {
                validationPanel.tampilkanSukses("Pengajuan terkirim",
                        "Pengajuan " + draft.getId() + " lolos pemeriksaan awal dan diteruskan ke Account Officer. "
                                + "Pantau statusnya di Beranda.");
            } else {
                validationPanel.tampilkanHasil(hasil);
            }
        } catch (DomainException domainEx) {
            validationPanel.tampilkanException(domainEx);
        }
    }



    private static String formatRupiah(BigDecimal nilai) {
        return FORMAT_RUPIAH.format(nilai == null ? BigDecimal.ZERO : nilai);
    }

    private static boolean kosong(String teks) {
        return teks == null || teks.trim().isEmpty();
    }
}
