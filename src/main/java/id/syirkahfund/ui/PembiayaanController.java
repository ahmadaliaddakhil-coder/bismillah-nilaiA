package id.syirkahfund.ui;

import id.syirkahfund.domain.common.DomainException;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pembiayaan.HasilBagi;
import id.syirkahfund.domain.pembiayaan.JadwalSetoran;
import id.syirkahfund.domain.pembiayaan.Kolektibilitas;
import id.syirkahfund.domain.pembiayaan.LaporanUsaha;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pembiayaan.Setoran;
import id.syirkahfund.domain.pengguna.Aksi;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.ui.komponen.MoneyField;
import id.syirkahfund.ui.komponen.ValidationPanel;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Form 7 (laporan usaha bulanan), Form 8 (setoran), dan tabel pemantauan kolektibilitas (naskah demo 1.11–1.12,
 * kasus 4). Controller tipis: membaca input, memanggil {@code BagiHasilService}, {@code PembayaranService},
 * {@code PemantauanService}, lalu menampilkan hasil di {@link ValidationPanel}.
 */
public class PembiayaanController implements LayarController {

    @FXML private Label userNameLabel;
    @FXML private Button peringatanButton;
    @FXML private ValidationPanel validationPanel;

    @FXML private TableView<Pembiayaan> pembiayaanTable;
    @FXML private TableColumn<Pembiayaan, String> colNomor;
    @FXML private TableColumn<Pembiayaan, String> colNasabah;
    @FXML private TableColumn<Pembiayaan, String> colAkad;
    @FXML private TableColumn<Pembiayaan, String> colSisaPokok;
    @FXML private TableColumn<Pembiayaan, String> colKol;
    @FXML private TableColumn<Pembiayaan, String> colStatus;
    @FXML private Label ringkasanLabel;

    @FXML private VBox laporanCard;
    @FXML private TextField periodeLaporanField;
    @FXML private TextField nomorBuktiField;
    @FXML private MoneyField pendapatanField;
    @FXML private MoneyField hppField;
    @FXML private MoneyField biayaField;

    @FXML private VBox setoranCard;
    @FXML private Label tagihanBadge;
    @FXML private TextField periodeSetoranField;
    @FXML private TextField referensiField;
    @FXML private MoneyField pokokField;
    @FXML private MoneyField bagiHasilField;
    @FXML private MoneyField tazirField;

    private SceneManager sceneManager;
    private AppServices services;
    private Pengguna penggunaAktif;

    @FXML
    private void initialize() {
        colNomor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAkad().getNomor()));
        colNasabah.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getAkad().getPengajuan().getNasabah().getNama() + " — "
                        + c.getValue().getAkad().getPengajuan().getUsaha().getNama()));
        colAkad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJenisAkad().name()));
        colSisaPokok.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSisaPokok().format()));
        colKol.setCellValueFactory(c -> new SimpleStringProperty(teksKolektibilitas(c.getValue())));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));
        pembiayaanTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, lama, baru) -> renderTerpilih(baru));
    }

    @Override
    public void aturKonteks(SceneManager sceneManager, AppServices services) {
        this.sceneManager = sceneManager;
        this.services = services;
        this.penggunaAktif = services.authService().getPenggunaAktif();
        if (penggunaAktif == null) {
            sceneManager.tampilkan("login.fxml");
            return;
        }
        userNameLabel.setText(penggunaAktif.getNama());

        boolean bolehLapor = penggunaAktif.bolehMelakukan(Aksi.INPUT_LAPORAN);
        boolean bolehBayar = penggunaAktif.bolehMelakukan(Aksi.BAYAR);
        laporanCard.setVisible(bolehLapor);
        laporanCard.setManaged(bolehLapor);
        setoranCard.setVisible(bolehBayar);
        setoranCard.setManaged(bolehBayar);
        boolean petugas = !(penggunaAktif instanceof Nasabah);
        peringatanButton.setVisible(petugas);
        peringatanButton.setManaged(petugas);

        periodeLaporanField.setText(YearMonth.now(services.clock()).toString());
        muatDaftar(null);
        if (petugas) {
            handlePeringatan();
        }
    }

    private void muatDaftar(String idTerpilih) {
        try {
            services.pemantauanService().perbaruiKolektibilitas();
            List<Pembiayaan> daftar = services.akadService().daftarPembiayaan();
            pembiayaanTable.setItems(FXCollections.observableArrayList(daftar));
            Pembiayaan pilih = daftar.stream().filter(p -> p.getId().equals(idTerpilih)).findFirst()
                    .orElse(daftar.isEmpty() ? null : daftar.get(0));
            if (pilih != null) {
                pembiayaanTable.getSelectionModel().select(pilih);
            }
            renderTerpilih(pilih);
        } catch (DomainException e) {
            validationPanel.tampilkanException(e);
        }
    }

    private void renderTerpilih(Pembiayaan p) {
        laporanCard.setDisable(p == null);
        setoranCard.setDisable(p == null);
        if (p == null) {
            ringkasanLabel.setText("Belum ada pembiayaan terpilih.");
            tagihanBadge.setText("Tagihan: -");
            return;
        }
        LocalDate hariIni = LocalDate.now(services.clock());
        String jadwal = p.jadwalBerikutnya()
                .map(j -> "setoran ke-" + j.getKe() + " jatuh tempo " + j.getJatuhTempo()
                        + " (pokok " + j.getPokok().format() + ")")
                .orElse("seluruh jadwal lunas");
        ringkasanLabel.setText("Nisbah bank:nasabah " + p.getNisbah() + " (" + p.getMetode().getNama() + ") • "
                + "Modal bank " + p.getModalBank().format() + " • Sisa pokok " + p.getSisaPokok().format()
                + " • Tunggakan " + p.hariTunggakan(hariIni) + " hari • Berikutnya: " + jadwal + ".");

        if (setoranCard.isVisible()) {
            isiDefaultSetoran(p);
        }
    }

    /** Mengisi Form 8 dengan tagihan berikutnya: pokok jadwal + bagian bank laporan yang belum dibayar. */
    private void isiDefaultSetoran(Pembiayaan p) {
        try {
            Money tagihan = services.pembayaranService().tagihanBerikutnya(p.getId());
            tagihanBadge.setText("Tagihan: " + tagihan.format());
        } catch (DomainException e) {
            tagihanBadge.setText("Tagihan: -");
        }
        Money pokok = p.jadwalBerikutnya().map(JadwalSetoran::getPokok).orElse(Money.NOL);
        Money bagiHasil = p.bagiHasilTerutang();
        // Periode setoran = periode laporan yang dibayar bagi hasilnya; tanpa laporan terutang, bulan jatuh tempo.
        YearMonth periode = !bagiHasil.isNol() && p.periodeLaporanTerakhir().isPresent()
                ? p.periodeLaporanTerakhir().get()
                : p.jadwalBerikutnya().map(j -> YearMonth.from(j.getJatuhTempo()))
                        .orElse(YearMonth.now(services.clock()));
        periodeSetoranField.setText(periode.toString());
        pokokField.setMoney(pokok);
        bagiHasilField.setMoney(bagiHasil);
        tazirField.setMoney(Money.NOL);
    }

    @FXML
    private void handleContohLaporan() {
        periodeLaporanField.setText(YearMonth.now(services.clock()).toString());
        nomorBuktiField.setText("BKT-" + YearMonth.now(services.clock()));
        pendapatanField.setNilai(new BigDecimal("45000000"));
        hppField.setNilai(new BigDecimal("27000000"));
        biayaField.setNilai(new BigDecimal("8000000"));
    }

    @FXML
    private void handlePratinjauLaporan() {
        Pembiayaan p = terpilih();
        LaporanUsaha laporan = bacaLaporan();
        if (p == null || laporan == null) {
            return;
        }
        HasilValidasi hasil = services.pemantauanService().periksaLaporan(p.getId(), laporan);
        if (hasil.semua().isEmpty()) {
            validationPanel.tampilkanInfo("Pratinjau Laporan", "Laporan " + laporan.getPeriode()
                    + " lolos seluruh pemeriksaan. Laba " + laporan.laba().format() + ".");
        } else {
            validationPanel.tampilkanHasil(hasil);
        }
    }

    @FXML
    private void handleKirimLaporan() {
        Pembiayaan p = terpilih();
        LaporanUsaha laporan = bacaLaporan();
        if (p == null || laporan == null) {
            return;
        }
        try {
            HasilBagi bagi = services.bagiHasilService().kirimLaporan(p.getId(), laporan);
            muatDaftar(p.getId());
            HasilValidasi peringatan = services.bagiHasilService().validasiLaporanTerakhir(p.getId())
                    .orElse(HasilValidasi.lulus());
            if (peringatan.semua().isEmpty()) {
                validationPanel.tampilkanInfo("Laporan Diterima • Bagi Hasil " + bagi.getPeriode(),
                        bagi.getMetode() + " dari dasar " + bagi.getDasar().format() + ": bank "
                                + bagi.getBagianBank().format() + ", nasabah " + bagi.getBagianNasabah().format()
                                + ". Tagihan Form 8 diperbarui.");
            } else {
                validationPanel.tampilkanHasil(peringatan);
            }
        } catch (DomainException e) {
            validationPanel.tampilkanException(e);
        }
    }

    @FXML
    private void handleBayar() {
        Pembiayaan p = terpilih();
        if (p == null) {
            return;
        }
        if (!pokokField.isInputValid() || !bagiHasilField.isInputValid() || !tazirField.isInputValid()) {
            validationPanel.tampilkanError("VR-07", "Nominal setoran harus angka rupiah utuh ≥ 0.");
            return;
        }
        YearMonth periode = bacaPeriode(periodeSetoranField, "periode setoran");
        if (periode == null) {
            return;
        }
        try {
            Setoran setoran = new Setoran(LocalDate.now(services.clock()), periode, pokokField.getMoney(),
                    bagiHasilField.getMoney(), tazirField.getMoney(), kosongJadiNull(referensiField.getText()));
            services.pembayaranService().bayar(p.getId(), setoran);
            muatDaftar(p.getId());
            validationPanel.tampilkanInfo("Setoran Diterima",
                    "Setoran " + setoran.total().format() + " untuk periode " + periode + " tercatat. Sisa pokok "
                            + p.getSisaPokok().format() + ", status " + p.getStatus().name() + ".");
        } catch (DomainException e) {
            validationPanel.tampilkanException(e);
        } catch (IllegalArgumentException e) {
            validationPanel.tampilkanError("VR-07", e.getMessage());
        }
    }

    @FXML
    private void handlePeringatan() {
        try {
            List<Pelanggaran> daftar = services.pemantauanService().daftarPeringatan();
            if (daftar.isEmpty()) {
                validationPanel.tampilkanInfo("Pemantauan", "Semua pembiayaan lancar (Kol 1).");
            } else {
                validationPanel.tampilkanDaftarPelanggaran(daftar);
            }
        } catch (DomainException e) {
            validationPanel.tampilkanException(e);
        }
    }

    private Pembiayaan terpilih() {
        validationPanel.bersihkan();
        Pembiayaan p = pembiayaanTable.getSelectionModel().getSelectedItem();
        if (p == null) {
            validationPanel.tampilkanError("INPUT", "Pilih pembiayaan pada tabel terlebih dahulu.");
        }
        return p;
    }

    private LaporanUsaha bacaLaporan() {
        YearMonth periode = bacaPeriode(periodeLaporanField, "periode laporan");
        if (periode == null) {
            return null;
        }
        if (!pendapatanField.isInputValid() || !hppField.isInputValid() || !biayaField.isInputValid()) {
            validationPanel.tampilkanError("VR-07", "Pendapatan, HPP, dan biaya harus angka rupiah utuh ≥ 0.");
            return null;
        }
        return new LaporanUsaha(periode, pendapatanField.getMoney(), hppField.getMoney(), biayaField.getMoney(),
                kosongJadiNull(nomorBuktiField.getText()), LocalDate.now(services.clock()), penggunaAktif);
    }

    private YearMonth bacaPeriode(TextField field, String nama) {
        try {
            return YearMonth.parse(field.getText() == null ? "" : field.getText().trim());
        } catch (DateTimeParseException e) {
            validationPanel.tampilkanError("VR-08", "Format " + nama + " harus yyyy-MM, misalnya 2026-11.");
            return null;
        }
    }

    private String teksKolektibilitas(Pembiayaan p) {
        LocalDate hariIni = LocalDate.now(services.clock());
        Kolektibilitas kol = p.kolektibilitas(hariIni);
        return "Kol " + kol.getKode() + " (" + kol.name().replace('_', ' ') + ")";
    }

    private static String kosongJadiNull(String teks) {
        return teks == null || teks.isBlank() ? null : teks.trim();
    }

    @FXML
    private void handleKembali() {
        sceneManager.tampilkan("dashboard.fxml");
    }
}
